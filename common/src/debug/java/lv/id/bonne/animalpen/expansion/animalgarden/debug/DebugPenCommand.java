package lv.id.bonne.animalpen.expansion.animalgarden.debug;


import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import lv.id.bonne.animalpen.blocks.entities.AbstractAnimalPenBlockEntity;
import lv.id.bonne.animalpen.data.saveddata.IndividualPenStorage;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals;
import lv.id.bonne.animalpen.interaction.model.AnimalInteraction;
import lv.id.bonne.animalpen.items.component.StoredMob;
import lv.id.bonne.animalpen.items.component.StoredMobData;
import lv.id.bonne.animalpen.items.component.StoredMobVariantKey;
import lv.id.bonne.animalpen.registries.AnimalPenDataComponentRegistry;
import lv.id.bonne.animalpen.registries.AnimalPenBlockRegistry;
import lv.id.bonne.animalpen.registries.AnimalPenInteractionRegistry;
import lv.id.bonne.animalpen.registries.AnimalPenTags;
import lv.id.bonne.animalpen.registries.AnimalPensItemRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.storage.TagValueOutput;


/**
 * Development-only command. Lives in the {@code debug} source sets, so it is never packed into the published jar.
 * The Fabric and Forge debug source sets compile this class and register it from their own dev-only entry points.
 * <p>
 * {@code /animalgarden_debug build} places, next to the player, one container per Animal Garden animal that
 * Animal Pen can store (pen, aquarium or aviary, chosen by the pickable tags), filled with animals. Each container
 * kind is its own row, and animals that fit into more than one container get one of each. Only animals of
 * installed Animal Garden mods are placed. Each container gets a chest with its storage item, a sword and every item
 * its interactions accept, and a sign with the animal name.
 * {@code /animalgarden_debug clear} removes what the last build placed.
 */
public final class DebugPenCommand
{
    private DebugPenCommand()
    {
    }


    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal("animalgarden_debug").
            requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER))).
            then(Commands.literal("build").executes(DebugPenCommand::build)).
            then(Commands.literal("clear").executes(DebugPenCommand::clear)));
    }


// ---------------------------------------------------------------------
// Section: Commands
// ---------------------------------------------------------------------


    private static int build(CommandContext<CommandSourceStack> context)
    {
        CommandSourceStack source = context.getSource();
        ServerLevel world = source.getLevel();

        clearPlaced(world);

        // Start two blocks south of the player, so nothing is placed on top of them.
        BlockPos origin = BlockPos.containing(source.getPosition()).south(2);
        List<String> problems = new ArrayList<>();
        int placed = 0;
        int row = 0;

        for (Kind kind : Kind.values())
        {
            List<EntityType<?>> animals = animalsOf(kind);

            if (animals.isEmpty())
            {
                continue;
            }

            int cell = 0;

            for (EntityType<?> type : animals)
            {
                BlockPos pos = origin.offset(cell++ * CELL_WIDTH, 0, row * ROW_DEPTH);

                try
                {
                    buildCell(world, pos, kind, type);
                    placed++;
                }
                catch (RuntimeException exception)
                {
                    problems.add(BuiltInRegistries.ENTITY_TYPE.getKey(type) + ": " + exception);
                }
            }

            row++;
        }

        Component placedMessage = Component.literal("Placed " + placed + " Animal Garden animal containers.");
        source.sendSuccess(() -> placedMessage, false);
        problems.forEach(problem -> source.sendFailure(Component.literal(problem)));

        return placed;
    }


    private static int clear(CommandContext<CommandSourceStack> context)
    {
        int removed = clearPlaced(context.getSource().getLevel());
        context.getSource().sendSuccess(() -> Component.literal("Removed " + removed + " debug blocks."), false);
        return removed;
    }


// ---------------------------------------------------------------------
// Section: Building
// ---------------------------------------------------------------------


    /**
     * One cell: container at pos, supply chest east of it, sign in front of the container, stone floor below.
     */
    private static void buildCell(ServerLevel world, BlockPos pos, Kind kind, EntityType<?> type)
    {
        for (int x = 0; x < CELL_WIDTH - 1; x++)
        {
            for (int z = 0; z < 2; z++)
            {
                BlockPos column = pos.offset(x, 0, z);
                world.setBlock(column.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);

                for (int y = 0; y < 3; y++)
                {
                    world.setBlock(column.above(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }

        AbstractAnimalPenBlockEntity pen = placeContainer(world, pos, kind.block().defaultBlockState());
        ItemStack storage = createStorage(world, kind, type, ANIMAL_AMOUNT);

        if (storage.isEmpty())
        {
            throw new IllegalStateException("does not create a mob");
        }

        pen.getInventory().setItem(0, ItemStack.EMPTY);
        // Drops cached animal of the previous storage item.
        pen.getStoredAnimal();
        pen.getInventory().setItem(0, storage);
        pen.triggerUpdate();

        supplyChest(world, pos.east(), type, kind);
        sign(world, pos.south(), type.getDescription(), Component.literal(kind.id));
    }


    private static AbstractAnimalPenBlockEntity placeContainer(ServerLevel world, BlockPos pos, BlockState state)
    {
        world.setBlock(pos, state, Block.UPDATE_ALL);
        PLACED.add(pos);

        if (!(world.getBlockEntity(pos) instanceof AbstractAnimalPenBlockEntity pen))
        {
            throw new IllegalStateException(state.getBlock() + " has no animal pen block entity");
        }

        return pen;
    }


    /**
     * Storage item (cage, container or catcher) holding given amount of given animal.
     */
    private static ItemStack createStorage(ServerLevel world, Kind kind, EntityType<?> type, long amount)
    {
        Entity entity = type.create(world, EntitySpawnReason.COMMAND);

        if (!(entity instanceof Mob mob))
        {
            if (entity != null)
            {
                entity.discard();
            }

            return ItemStack.EMPTY;
        }

        CompoundTag animalTag;

        try (ProblemReporter.ScopedCollector reporter =
                 new ProblemReporter.ScopedCollector(mob.problemPath(), LogUtils.getLogger()))
        {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, mob.registryAccess());
            mob.saveWithoutId(output);
            animalTag = output.buildResult();
        }

        animalTag.remove("UUID");
        animalTag.remove("Pos");
        mob.discard();

        ItemStack storage = new ItemStack(kind.storageItem());
        storage.set(AnimalPenDataComponentRegistry.MOB_COMPONENT.get(), StoredMob.of(type, animalTag));
        storage.set(AnimalPenDataComponentRegistry.MOB_DATA_COMPONENT.get(), StoredMobData.of(amount, Map.of(), Map.of()));

        return storage;
    }


    /**
     * Chest with the empty storage item, a sword and every item the animal's interactions accept.
     */
    private static void supplyChest(ServerLevel world, BlockPos pos, EntityType<?> type, Kind kind)
    {
        List<ItemStack> items = new ArrayList<>();
        items.add(new ItemStack(kind.storageItem()));
        items.add(new ItemStack(Items.IRON_SWORD));

        List<AnimalInteraction> interactions = AnimalPenInteractionRegistry.get(type.builtInRegistryHolder().key());

        if (interactions != null)
        {
            for (AnimalInteraction interaction : interactions)
            {
                for (ItemStackTemplate template : interaction.ingredient().getItems())
                {
                    ItemStack candidate = template.create();

                    if (items.stream().noneMatch(stack -> ItemStack.isSameItemSameComponents(stack, candidate)))
                    {
                        ItemStack stack = candidate.copy();
                        stack.setCount(stack.getMaxStackSize());
                        items.add(stack);
                    }
                }
            }
        }

        world.setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
        PLACED.add(pos);

        if (world.getBlockEntity(pos) instanceof Container chest)
        {
            for (int i = 0; i < items.size() && i < chest.getContainerSize(); i++)
            {
                chest.setItem(i, items.get(i));
            }
        }
    }


    private static void sign(ServerLevel world, BlockPos pos, Component firstLine, Component secondLine)
    {
        // Rotation 0 faces south, towards the player standing in front of the row.
        world.setBlock(pos, Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 0), Block.UPDATE_ALL);
        PLACED.add(pos);

        if (world.getBlockEntity(pos) instanceof SignBlockEntity sign)
        {
            sign.setText(sign.getText(SignTextSlot.FRONT).asMutable().setLine(0, firstLine).setLine(1, secondLine).asImmutable(),
                SignTextSlot.FRONT);
            sign.setChanged();
            world.sendBlockUpdated(pos, sign.getBlockState(), sign.getBlockState(), Block.UPDATE_ALL);
        }
    }


    /**
     * Removes every block the last build placed. Pen variant storage files are deleted too.
     */
    private static int clearPlaced(ServerLevel world)
    {
        int removed = 0;

        // Signs and chests first, so nothing pops off as an item when its support goes away.
        for (int i = PLACED.size() - 1; i >= 0; i--)
        {
            BlockPos pos = PLACED.get(i);
            BlockEntity blockEntity = world.getBlockEntity(pos);

            if (blockEntity instanceof AbstractAnimalPenBlockEntity pen)
            {
                StoredMobVariantKey variantKey = pen.getInventory().getItem(0).
                    get(AnimalPenDataComponentRegistry.MOB_VARIANT_KEY.get());

                if (variantKey != null)
                {
                    IndividualPenStorage.delete(world, variantKey);
                }

                pen.getInventory().clearContent();
            }
            else if (blockEntity instanceof Clearable clearable)
            {
                clearable.clearContent();
            }

            if (!world.getBlockState(pos).isAir())
            {
                world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                removed++;
            }
        }

        PLACED.clear();
        return removed;
    }


// ---------------------------------------------------------------------
// Section: Lookups
// ---------------------------------------------------------------------


    /**
     * Animal Garden entity types (of the installed Animal Garden mods) this container kind can store, sorted by id.
     */
    private static List<EntityType<?>> animalsOf(Kind kind)
    {
        return StreamSupport.stream(BuiltInRegistries.ENTITY_TYPE.spliterator(), false).
            filter(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().startsWith(AnimalGardenAnimals.MOD_PREFIX)).
            filter(type -> type.builtInRegistryHolder().is(kind.pickableTag)).
            sorted(Comparator.comparing(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())).
            toList();
    }


    private enum Kind
    {
        PEN("pen", AnimalPenTags.ANIMAL_CAGE_PICKABLE),
        AQUARIUM("aquarium", AnimalPenTags.WATER_MOB_CONTAINER_PICKABLE),
        AVIARY("aviary", AnimalPenTags.BIRD_CATCHER_PICKABLE);


        Kind(String id, TagKey<EntityType<?>> pickableTag)
        {
            this.id = id;
            this.pickableTag = pickableTag;
        }


        Block block()
        {
            return switch (this)
            {
                case PEN -> AnimalPenBlockRegistry.ANIMAL_PENS.get(WoodType.OAK).get();
                case AQUARIUM -> AnimalPenBlockRegistry.AQUARIUM.get();
                case AVIARY -> AnimalPenBlockRegistry.AVIARY.get();
            };
        }


        Item storageItem()
        {
            return switch (this)
            {
                case PEN -> AnimalPensItemRegistry.ANIMAL_CAGE.get();
                case AQUARIUM -> AnimalPensItemRegistry.ANIMAL_CONTAINER.get();
                case AVIARY -> AnimalPensItemRegistry.BIRD_CATCHER.get();
            };
        }


        private final String id;

        private final TagKey<EntityType<?>> pickableTag;
    }


// ---------------------------------------------------------------------
// Section: Variables
// ---------------------------------------------------------------------


    private static final long ANIMAL_AMOUNT = 4;

    /**
     * Container, chest and one block gap.
     */
    private static final int CELL_WIDTH = 3;

    /**
     * Container row, sign row and two block path.
     */
    private static final int ROW_DEPTH = 4;

    /**
     * Blocks placed by the last build, so clear removes only those.
     */
    private static final List<BlockPos> PLACED = new ArrayList<>();
}
