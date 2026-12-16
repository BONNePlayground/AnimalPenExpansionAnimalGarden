//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden.provider.fabric;


import java.util.List;

import lv.id.bonne.animalpen.AnimalPen;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Animal;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalPenExpansionAnimalGarden;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootTable;


/**
 * Loot tables used by the generated interactions.
 */
public final class ModLootTables
{
    private ModLootTables()
    {
    }


    private static ResourceKey<LootTable> of(String path)
    {
        return ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(AnimalPenExpansionAnimalGarden.MOD_ID, "animal_interactions/" + path));
    }


    private static TagKey<Item> itemTag(Animal animal, String path)
    {
        return TagKey.create(Registries.ITEM, animal.resource(path));
    }


    /**
     * An animal that searches items from an item tag of its mod. In a pen it drops one of them.
     *
     * @param animal The animal.
     * @param items Item tag of the animal's mod with the items it finds.
     */
    public record Foraging(Animal animal, TagKey<Item> items)
    {
        public ResourceKey<LootTable> lootTable()
        {
            return of("forage/" + this.animal.name());
        }
    }


    /**
     * Animal Pen milk bucket loot table, used by cows.
     */
    public static final ResourceKey<LootTable> MILK_BUCKET =
        ResourceKey.create(Registries.LOOT_TABLE, AnimalPen.resourceOf("animal_interactions/bucket/milk_bucket"));

    public static final ResourceKey<LootTable> VICUNA_WOOL = of("shear/vicuna_wool");

    /**
     * Red river hog sneeze: 0 or 1 slime ball.
     */
    public static final ResourceKey<LootTable> HOG_SLIME_BALL = of("sneeze/slime_ball");

    /**
     * Animals that dig or search for items in the world, each with the item tag its mod drops from. The hog
     * drops from its digger tag after eating.
     */
    public static final List<Foraging> FORAGING = List.of(
        new Foraging(AnimalGardenAnimals.COMMON_RACCOON, itemTag(AnimalGardenAnimals.COMMON_RACCOON, "random_item")),
        new Foraging(AnimalGardenAnimals.PRAIRIE_DOG, itemTag(AnimalGardenAnimals.PRAIRIE_DOG, "random_item")),
        new Foraging(AnimalGardenAnimals.RED_RIVER_HOG, itemTag(AnimalGardenAnimals.RED_RIVER_HOG, "digger")),
        new Foraging(AnimalGardenAnimals.SPRINGHARE, itemTag(AnimalGardenAnimals.SPRINGHARE, "random_item")),
        new Foraging(AnimalGardenAnimals.YELLOW_MONGOOSE, itemTag(AnimalGardenAnimals.YELLOW_MONGOOSE, "random_item")));
}
