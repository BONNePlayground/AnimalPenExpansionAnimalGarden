//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden.provider.fabric;


import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;


/**
 * Loot tables of the Animal Pen interactions. Item tags of Animal Garden mods are referenced by id: a tag of a
 * mod that is not installed is empty, and such interaction is not loaded anyway.
 */
public class ModLootTableProvider extends SimpleFabricLootTableSubProvider
{
    public ModLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, LootContextParamSets.GIFT);
        this.registries = registries;
    }


    @Override
    public void run()
    {
        // Tables are written through generate(...).
    }


    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer)
    {
        InteractionLootTables.generate(consumer, this.registries.join().lookupOrThrow(Registries.ITEM));
    }


    private final CompletableFuture<HolderLookup.Provider> registries;


    private static class InteractionLootTables
    {
        static void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer,
            HolderLookup.RegistryLookup<Item> items)
        {
            // Vicuna shearing drops brown wool, and orange, yellow and white wool each with 50% chance.
            consumer.accept(ModLootTables.VICUNA_WOOL, LootTable.lootTable().
                withPool(LootPool.lootPool().
                    setRolls(ContextIntProviders.exactly(1)).
                    add(LootItem.lootTableItem(Items.WOOL.brown()))).
                withPool(chance(Items.WOOL.orange())).
                withPool(chance(Items.WOOL.yellow())).
                withPool(chance(Items.WOOL.white())));

            // Red river hog sneeze: 0 or 1 slime ball.
            consumer.accept(ModLootTables.HOG_SLIME_BALL, LootTable.lootTable().
                withPool(LootPool.lootPool().
                    setRolls(ContextIntProviders.exactly(1)).
                    add(LootItem.lootTableItem(Items.SLIME_BALL).
                        apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 1))))));

            // Foraging animals drop one item from the tag they search items from.
            ModLootTables.FORAGING.forEach(foraging ->
                consumer.accept(foraging.lootTable(), LootTable.lootTable().
                    withPool(LootPool.lootPool().
                        setRolls(ContextIntProviders.exactly(1)).
                        add(TagEntry.expandTag(items.getOrThrow(foraging.items()))))));
        }


        /**
         * Pool that drops the item with 50% chance.
         */
        private static LootPool.Builder chance(Item item)
        {
            return LootPool.lootPool().
                setRolls(ContextIntProviders.exactly(1)).
                add(LootItem.lootTableItem(item)).
                when(LootItemRandomChanceCondition.randomChance(0.5f));
        }
    }
}
