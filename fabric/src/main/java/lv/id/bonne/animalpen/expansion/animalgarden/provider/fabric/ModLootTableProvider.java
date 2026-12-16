//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden.provider.fabric;


import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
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
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;


/**
 * Loot tables of the Animal Pen interactions. Item tags of Animal Garden mods are referenced by id: a tag of a
 * mod that is not installed is empty, and such interaction is not loaded anyway.
 */
public class ModLootTableProvider extends LootTableProvider
{
    public ModLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output,
            Set.of(),
            List.of(new LootTableProvider.SubProviderEntry(provider -> new InteractionLootTables(), LootContextParamSets.GIFT)),
            registries);
    }


    private static class InteractionLootTables implements LootTableSubProvider
    {
        @Override
        public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer)
        {
            // Vicuna shearing drops brown wool, and orange, yellow and white wool each with 50% chance.
            consumer.accept(ModLootTables.VICUNA_WOOL, LootTable.lootTable().
                withPool(LootPool.lootPool().
                    setRolls(ConstantValue.exactly(1)).
                    add(LootItem.lootTableItem(Items.WOOL.brown()))).
                withPool(chance(Items.WOOL.orange())).
                withPool(chance(Items.WOOL.yellow())).
                withPool(chance(Items.WOOL.white())));

            // Red river hog sneeze: 0 or 1 slime ball.
            consumer.accept(ModLootTables.HOG_SLIME_BALL, LootTable.lootTable().
                withPool(LootPool.lootPool().
                    setRolls(ConstantValue.exactly(1)).
                    add(LootItem.lootTableItem(Items.SLIME_BALL).
                        apply(SetItemCountFunction.setCount(UniformGenerator.between(0, 1))))));

            // Foraging animals drop one item from the tag they search items from.
            ModLootTables.FORAGING.forEach(foraging ->
                consumer.accept(foraging.lootTable(), LootTable.lootTable().
                    withPool(LootPool.lootPool().
                        setRolls(ConstantValue.exactly(1)).
                        add(TagEntry.expandTag(foraging.items())))));
        }


        /**
         * Pool that drops the item with 50% chance.
         */
        private static LootPool.Builder chance(Item item)
        {
            return LootPool.lootPool().
                setRolls(ConstantValue.exactly(1)).
                add(LootItem.lootTableItem(item)).
                when(LootItemRandomChanceCondition.randomChance(0.5f));
        }
    }
}
