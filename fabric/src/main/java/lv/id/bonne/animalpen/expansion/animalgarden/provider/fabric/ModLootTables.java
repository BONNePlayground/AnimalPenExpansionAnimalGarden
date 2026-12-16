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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;


/**
 * Loot tables used by the generated interactions.
 */
public final class ModLootTables
{
    private ModLootTables()
    {
    }


    private static ResourceLocation of(String path)
    {
        return new ResourceLocation(AnimalPenExpansionAnimalGarden.MOD_ID, "animal_interactions/" + path);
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
        public ResourceLocation lootTable()
        {
            return of("forage/" + this.animal.name());
        }
    }


    /**
     * Animal Pen milk bucket loot table, used by cows.
     */
    public static final ResourceLocation MILK_BUCKET = AnimalPen.resourceOf("animal_interactions/bucket/milk_bucket");

    public static final ResourceLocation VICUNA_WOOL = of("shear/vicuna_wool");

    public static final ResourceLocation MANATEE_CLEANING = of("clean/manatee");

    /**
     * Items that clean a manatee (brush and sponge).
     */
    public static final TagKey<Item> MANATEE_CLEANING_ITEMS = itemTag(AnimalGardenAnimals.MANATEE, "cleaning_items");

    public static final TagKey<Item> MANATEE_COMMON_DROPS = itemTag(AnimalGardenAnimals.MANATEE, "common_item_drops");

    public static final TagKey<Item> MANATEE_UNCOMMON_DROPS = itemTag(AnimalGardenAnimals.MANATEE, "uncommon_item_drops");

    public static final TagKey<Item> MANATEE_RARE_DROPS = itemTag(AnimalGardenAnimals.MANATEE, "rare_item_drops");

    /**
     * Animals that dig or search for items in the world.
     */
    public static final List<Foraging> FORAGING = List.of(
        new Foraging(AnimalGardenAnimals.COMMON_RACCOON, itemTag(AnimalGardenAnimals.COMMON_RACCOON, "random_item")),
        new Foraging(AnimalGardenAnimals.CULPEO_FOX, itemTag(AnimalGardenAnimals.CULPEO_FOX, "random_item")),
        new Foraging(AnimalGardenAnimals.PRAIRIE_DOG, itemTag(AnimalGardenAnimals.PRAIRIE_DOG, "random_item")),
        new Foraging(AnimalGardenAnimals.RED_RIVER_HOG, itemTag(AnimalGardenAnimals.RED_RIVER_HOG, "digger")),
        new Foraging(AnimalGardenAnimals.SPRINGHARE, itemTag(AnimalGardenAnimals.SPRINGHARE, "random_item")),
        new Foraging(AnimalGardenAnimals.YELLOW_MONGOOSE, itemTag(AnimalGardenAnimals.YELLOW_MONGOOSE, "random_item")));
}
