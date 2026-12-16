//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden.provider.fabric;


import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import lv.id.bonne.animalpen.data.listener.AnimalInteractionEntry;
import lv.id.bonne.animalpen.data.provider.AnimalInteractionProvider;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalPenExpansionAnimalGarden;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Animal;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Container;
import lv.id.bonne.animalpen.interaction.cooldown.CooldownEntry;
import lv.id.bonne.animalpen.interaction.ingredient.ConsumerEntry;
import lv.id.bonne.animalpen.interaction.ingredient.CustomIngredient;
import lv.id.bonne.animalpen.interaction.loot.LootEntry;
import lv.id.bonne.animalpen.interaction.model.AnimalInteraction;
import lv.id.bonne.animalpen.interaction.model.AnimalInteractionBuilder;
import lv.id.bonne.animalpen.interaction.textentry.TextEntry;
import lv.id.bonne.animalpen.registries.AnimalPenTags;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;


/**
 * Animal interactions of every Animal Garden animal. Each interaction is written into its own
 * {@code data/<animal mod>/animal_interactions/<entity>/<interaction>.json} file, so datapacks can override a
 * single interaction. Every file requires the animal's mod, so Animal Pen loads only files of installed mods.
 * <p>
 * Animals are written by entity id: an Animal Garden mod without a Fabric build for this Minecraft version
 * (Red Panda, Sea Otter) is still generated. Animals of loaded mods are checked: data generation fails if their
 * entity, sound or item does not exist, so a renamed id is noticed.
 * <p>
 * Animal Pen attack drops come only from the entity loot table. Most Animal Garden mobs drop their loot from
 * code, so in a pen they give only experience. The attack line shows what a pen drops.
 */
public class ModAnimalInteractionProvider extends AnimalInteractionProvider
{
    public ModAnimalInteractionProvider(PackOutput generator,
        CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(generator, lookupProvider);
    }


    @Override
    public CompletableFuture<?> generateData(CachedOutput cache)
    {
        return this.registries.thenCompose(provider ->
        {
            List<CompletableFuture<?>> futureList = new ArrayList<>();

            this.generateAnimalGarden((animal, interactionName, interactions) ->
                futureList.add(this.write(cache, animal, interactionName, interactions)));

            if (!this.problems.isEmpty())
            {
                throw new IllegalStateException("Unknown Animal Garden ids: " + String.join(", ", this.problems));
            }

            return CompletableFuture.allOf(futureList.toArray(CompletableFuture[]::new));
        });
    }


    @Override
    public String getName()
    {
        return "Animal Garden Animal Interactions";
    }


// ---------------------------------------------------------------------
// Section: Animals
// ---------------------------------------------------------------------


    /**
     * Generates interactions for all Animal Garden animals.
     */
    private void generateAnimalGarden(InteractionWriter writer)
    {
        // Animals that eat any food item get a diet that fits them.
        CustomIngredient meat = CustomIngredient.of(Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.MUTTON, Items.RABBIT);
        CustomIngredient meatAndBerries = CustomIngredient.merge(meat, CustomIngredient.of(Items.SWEET_BERRIES));
        CustomIngredient insects = CustomIngredient.of(Items.SPIDER_EYE, Items.CHICKEN, Items.RABBIT);
        CustomIngredient plants = CustomIngredient.of(Items.APPLE,
            Items.CARROT,
            Items.POTATO,
            Items.BEETROOT,
            Items.SWEET_BERRIES,
            Items.MELON_SLICE,
            Items.BREAD);
        CustomIngredient fruits = CustomIngredient.of(Items.APPLE, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.MELON_SLICE);
        CustomIngredient omnivore = CustomIngredient.of(Items.APPLE,
            Items.SWEET_BERRIES,
            Items.MELON_SLICE,
            Items.CARROT,
            Items.CHICKEN,
            Items.COD,
            Items.SALMON);
        CustomIngredient seeds = CustomIngredient.of(Items.WHEAT_SEEDS,
            Items.MELON_SEEDS,
            Items.PUMPKIN_SEEDS,
            Items.BEETROOT_SEEDS);

        Animal animal;

        // Land animals

        animal = AnimalGardenAnimals.BISON;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.milk(writer, animal);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.BONGO;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.milk(writer, animal);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // The Fabric capybara food tag lists `minecraft:short_grass`, which does not exist in 1.20.1, so the tag
        // does not load there. Its items are listed here instead (without grass).
        animal = AnimalGardenAnimals.CAPYBARA;
        this.feeding(writer, animal, CustomIngredient.of(Items.FERN,
            Items.APPLE,
            Items.MELON_SLICE,
            Items.SWEET_BERRIES,
            Items.PUMPKIN,
            Items.CARROT,
            Items.POTATO,
            Items.BAKED_POTATO,
            Items.BEETROOT,
            Items.WHEAT,
            Items.SUGAR_CANE,
            Items.SEAGRASS));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.COMMON_RACCOON;
        this.feeding(writer, animal, omnivore);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.CULPEO_FOX;
        this.feeding(writer, animal, meatAndBerries);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.FENNEC_FOX;
        this.feeding(writer, animal, meatAndBerries);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.HIPPOPOTAMUS;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.LION;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.MEERKAT;
        this.feeding(writer, animal, insects);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.MOUSE;
        this.feeding(writer, animal, plants);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.OLIVE_BABOON;
        this.feeding(writer, animal, omnivore);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "male_idle");

        animal = AnimalGardenAnimals.PINK_FAIRY_ARMADILLO;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.PLATYPUS;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // The Fabric porcupine registers its sounds by owl names (entity.animalgarden_owl.*), which have no sound
        // files, so it is silent there. The id used by Forge and by its sounds.json is written.
        animal = AnimalGardenAnimals.PORCUPINE;
        this.feeding(writer, animal, CustomIngredient.of(Items.SWEET_BERRIES));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle", false);

        animal = AnimalGardenAnimals.PRAIRIE_DOG;
        this.feeding(writer, animal, plants);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // Both red pandas are in the same mod and use the same sound.
        for (Animal redPanda : List.of(AnimalGardenAnimals.RED_PANDA, AnimalGardenAnimals.HIMALAYAN_RED_PANDA))
        {
            this.feeding(writer, redPanda, CustomIngredient.of(Items.BAMBOO));
            this.attack(writer, redPanda, CustomIngredient.EMPTY);
            this.ambient(writer, redPanda, "idle");
        }

        animal = AnimalGardenAnimals.RED_RIVER_HOG;
        this.feeding(writer, animal, plants);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.SNOW_LEOPARD;
        this.feeding(writer, animal, meat);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.SPECTACLED_BEAR;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.SPOTTED_HYENA;
        this.feeding(writer, animal, tag(animal, "hyena_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.SPRINGHARE;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.SUGAR_GLIDER;
        this.feeding(writer, animal, fruits);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.VICUNA;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.vicunaShearing(writer, animal);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // Gorillas eat the items they search for.
        animal = AnimalGardenAnimals.WESTERN_GORILLA;
        this.feeding(writer, animal, tag(animal, "random_item"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.WHITE_RHINOCEROS;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, drops("minecraft:leather", "minecraft:bone"));
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.YELLOW_MONGOOSE;
        this.feeding(writer, animal, insects);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // Semi-aquatic animals

        animal = AnimalGardenAnimals.CROCODILE;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.HARP_SEAL;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.SEA_OTTER;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // Water animals

        animal = AnimalGardenAnimals.ALLIGATOR_GAR;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal,
            drops("animalgarden_alligatorgar:alligatorgar_scale", "minecraft:bone_meal", "minecraft:bone"));
        this.ambient(writer, animal, "idle");

        // Bull sharks make no sound.
        animal = AnimalGardenAnimals.BULL_SHARK;
        this.feeding(writer, animal, tag(animal, "shark_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);

        animal = AnimalGardenAnimals.MANATEE;
        this.feeding(writer, animal, tag(animal, "manatee_food_items"));
        this.manateeCleaning(writer, animal);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        animal = AnimalGardenAnimals.NARWHAL;
        this.feeding(writer, animal, tag(animal, "food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // Flying animals

        // Butterflies make no sound.
        animal = AnimalGardenAnimals.BUTTERFLY;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);

        animal = AnimalGardenAnimals.COMMON_RAVEN;
        this.feeding(writer, animal, seeds);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle1");

        animal = AnimalGardenAnimals.NORTHERN_CARDINAL;
        this.feeding(writer, animal, tag(animal, "tame_food_items"));
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle1");

        animal = AnimalGardenAnimals.OWL;
        this.feeding(writer, animal, meat);
        this.attack(writer, animal, CustomIngredient.EMPTY);
        this.ambient(writer, animal, "idle");

        // Animals that dig or search items in the world.

        ModLootTables.FORAGING.forEach(foraging -> this.foraging(writer, foraging));
    }


// ---------------------------------------------------------------------
// Section: Interactions
// ---------------------------------------------------------------------


    private void feeding(InteractionWriter writer, Animal animal, CustomIngredient food)
    {
        writer.write(animal, "feeding", this.generateFood(food));
    }


    /**
     * Milking with a bucket, like cows.
     */
    private void milk(InteractionWriter writer, Animal animal)
    {
        writer.write(animal, "milk", List.of(AnimalInteractionBuilder.create("milk").
            ingredient(CustomIngredient.of(Items.BUCKET)).
            lootEntry(LootEntry.of(ModLootTables.MILK_BUCKET)).
            consume(new ConsumerEntry.Replace()).
            sound(SoundEvents.COW_MILK.getLocation()).
            redstoneBit(2).
            ordering(ORDER_PRODUCE).
            textLines(TextEntry.ready("display.animal_pen.full_ready", CustomIngredient.of(Items.MILK_BUCKET))).
            textLines(TextEntry.cooldown("display.animal_pen.milk_cooldown", CustomIngredient.of(Items.MILK_BUCKET))).
            build()));
    }


    /**
     * Shearing with shears, like sheep. Vicuna wool does not depend on its variant.
     */
    private void vicunaShearing(InteractionWriter writer, Animal animal)
    {
        CustomIngredient wool = CustomIngredient.of(Items.BROWN_WOOL, Items.ORANGE_WOOL, Items.YELLOW_WOOL, Items.WHITE_WOOL);

        writer.write(animal, "shearing", List.of(AnimalInteractionBuilder.create("shearing").
            ingredient(CustomIngredient.merge(CustomIngredient.of(Items.SHEARS),
                CustomIngredient.of(AnimalPenTags.FORGE_SHEARS),
                CustomIngredient.of(AnimalPenTags.COMMON_SHEARS))).
            lootEntry(LootEntry.of(ModLootTables.VICUNA_WOOL, 320, true)).
            consume(new ConsumerEntry.Damage(1)).
            cooldown(new CooldownEntry.Static(1200)).
            sound(SoundEvents.SHEEP_SHEAR.getLocation()).
            redstoneBit(2).
            ordering(ORDER_PRODUCE).
            textLines(TextEntry.ready("display.animal_pen.full_ready", wool)).
            textLines(TextEntry.cooldown("display.animal_pen.wool_cooldown", wool)).
            build()));
    }


    /**
     * Cleaning the algae from a manatee with a brush or a sponge drops one of the manatee item drops.
     */
    private void manateeCleaning(InteractionWriter writer, Animal animal)
    {
        CustomIngredient tools = CustomIngredient.of(ModLootTables.MANATEE_CLEANING_ITEMS);
        CustomIngredient loot = CustomIngredient.merge(CustomIngredient.of(ModLootTables.MANATEE_COMMON_DROPS),
            CustomIngredient.of(ModLootTables.MANATEE_UNCOMMON_DROPS),
            CustomIngredient.of(ModLootTables.MANATEE_RARE_DROPS));

        writer.write(animal, "cleaning", List.of(AnimalInteractionBuilder.create("cleaning").
            ingredient(tools).
            lootEntry(LootEntry.of(ModLootTables.MANATEE_CLEANING, 320, true)).
            consume(new ConsumerEntry.Damage(1)).
            cooldown(new CooldownEntry.Linear(6000, -20, 200)).
            sound(SoundEvents.BRUSH_GENERIC.getLocation()).
            redstoneBit(2).
            ordering(ORDER_PRODUCE).
            textLines(TextEntry.ready("display.animal_pen.full_ready", loot)).
            textLines(TextEntry.cooldown("display.animal_pen.cooldown", tools, loot)).
            build()));
    }


    /**
     * Using a bowl on animals that dig or search for items drops what they found, like sniffers.
     */
    private void foraging(InteractionWriter writer, ModLootTables.Foraging foraging)
    {
        CustomIngredient loot = CustomIngredient.of(foraging.items());

        writer.write(foraging.animal(), "foraging", List.of(AnimalInteractionBuilder.create("foraging").
            ingredient(CustomIngredient.of(Items.BOWL)).
            lootEntry(LootEntry.of(foraging.lootTable(), 320, true)).
            cooldown(new CooldownEntry.Linear(6000, -20, 200)).
            consume(new ConsumerEntry.Interact()).
            sound(SoundEvents.SNIFFER_DIGGING.getLocation()).
            redstoneBit(3).
            ordering(ORDER_PRODUCE).
            textLines(TextEntry.ready("display.animal_pen.full_ready", loot)).
            textLines(TextEntry.cooldown("display.animal_pen.cooldown", CustomIngredient.of(Items.BOWL), loot)).
            build()));
    }


    /**
     * Attack line with the attack tools of every container the animal fits in.
     */
    private void attack(InteractionWriter writer, Animal animal, CustomIngredient drops)
    {
        List<CustomIngredient> tools = new ArrayList<>(3);

        if (animal.fits(Container.PEN))
        {
            tools.add(PEN_ATTACK_TOOLS);
        }

        if (animal.fits(Container.AQUARIUM))
        {
            tools.add(AQUARIUM_ATTACK_TOOLS);
        }

        if (animal.fits(Container.AVIARY))
        {
            tools.add(AVIARY_ATTACK_TOOLS);
        }

        CustomIngredient attackTools = tools.size() == 1 ?
            tools.get(0) :
            CustomIngredient.merge(tools.toArray(CustomIngredient[]::new));

        writer.write(animal, "attack", List.of(this.generateAttackTextDisplays(attackTools, drops)));
    }


    /**
     * Ambient sound {@code <animal mod>:entity.<animal mod>.<name>}, the naming every Animal Garden mod uses.
     */
    private void ambient(InteractionWriter writer, Animal animal, String name)
    {
        this.ambient(writer, animal, name, true);
    }


    /**
     * Ambient sound, optionally without checking that the loaded mod registers it.
     */
    private void ambient(InteractionWriter writer, Animal animal, String name, boolean check)
    {
        ResourceLocation sound = animal.resource("entity." + animal.modId() + "." + name);

        if (check && isLoaded(animal) && !BuiltInRegistries.SOUND_EVENT.containsKey(sound))
        {
            this.problems.add("sound " + sound + " of " + animal.id());
        }

        writer.write(animal, "ambient", List.of(AnimalInteractionBuilder.create("ambient").
            sound(sound).
            cooldown(new CooldownEntry.Randomized(1200, 6000)).
            ordering(ORDER_AMBIENT).
            build()));
    }


// ---------------------------------------------------------------------
// Section: Helpers
// ---------------------------------------------------------------------


    /**
     * Writes interactions into {@code data/<animal mod>/animal_interactions/<entity>/<interactionName>.json}.
     * Animal Pen loads the file only while the animal's mod is loaded.
     */
    private CompletableFuture<?> write(CachedOutput cache,
        Animal animal,
        String interactionName,
        List<AnimalInteraction> interactions)
    {
        if (isLoaded(animal) && !BuiltInRegistries.ENTITY_TYPE.containsKey(animal.id()))
        {
            this.problems.add("entity " + animal.id());
        }

        JsonElement json = AnimalInteractionEntry.CODEC.
            encodeStart(JsonOps.INSTANCE, new AnimalInteractionEntry(
                Optional.of(ResourceKey.create(Registries.ENTITY_TYPE, animal.id())),
                List.of(animal.modId()),
                interactions)).
            getOrThrow(false, IllegalStateException::new);

        // All files are in this mod's namespace: Animal Pen reads the entity from the file, not from its path.
        Path file = this.pathProvider.json(new ResourceLocation(AnimalPenExpansionAnimalGarden.MOD_ID,
            animal.name() + "/" + interactionName));

        return DataProvider.saveStable(cache, json, file);
    }


    /**
     * Whether the animal's mod is loaded in data generation, so its entity, sounds and items can be checked.
     */
    private static boolean isLoaded(Animal animal)
    {
        return FabricLoader.getInstance().isModLoaded(animal.modId());
    }


    /**
     * Item tag of the animal's mod.
     */
    private static CustomIngredient tag(Animal animal, String path)
    {
        return CustomIngredient.of(TagKey.create(Registries.ITEM, animal.resource(path)));
    }


    /**
     * Items from the animal's entity loot table, by the ids the loot table uses. Fails data generation if an item
     * does not exist, so a renamed item is noticed.
     */
    private static CustomIngredient drops(String... ids)
    {
        return CustomIngredient.of(Arrays.stream(ids).
            map(ModAnimalInteractionProvider::item).
            toArray(ItemLike[]::new));
    }


    private static Item item(String id)
    {
        ResourceLocation location = new ResourceLocation(id);

        if (!BuiltInRegistries.ITEM.containsKey(location))
        {
            throw new IllegalStateException("Unknown loot item " + id);
        }

        return BuiltInRegistries.ITEM.get(location);
    }


    private interface InteractionWriter
    {
        void write(Animal animal, String interactionName, List<AnimalInteraction> interactions);
    }


    /**
     * Ids of loaded Animal Garden mods that do not exist. Data generation fails with all of them.
     */
    private final Set<String> problems = new TreeSet<>();
}
