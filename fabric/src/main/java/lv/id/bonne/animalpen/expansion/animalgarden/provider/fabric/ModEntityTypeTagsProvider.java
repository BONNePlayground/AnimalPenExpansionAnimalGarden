//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden.provider.fabric;


import java.util.concurrent.CompletableFuture;

import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Container;
import lv.id.bonne.animalpen.registries.AnimalPenTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;


/**
 * Adds Animal Garden animals to the Animal Pen pickable tags. Entries are optional, so the tags load
 * when only some Animal Garden mods are installed.
 */
public class ModEntityTypeTagsProvider extends FabricTagsProvider.EntityTypeTagsProvider
{
    public ModEntityTypeTagsProvider(FabricPackOutput output,
        CompletableFuture<HolderLookup.Provider> completableFuture)
    {
        super(output, completableFuture);
    }


    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        this.addAnimals(AnimalPenTags.ANIMAL_CAGE_PICKABLE, Container.PEN);
        this.addAnimals(AnimalPenTags.WATER_MOB_CONTAINER_PICKABLE, Container.AQUARIUM);
        this.addAnimals(AnimalPenTags.BIRD_CATCHER_PICKABLE, Container.AVIARY);
    }


    private void addAnimals(TagKey<EntityType<?>> tag, Container container)
    {
        TagAppender<ResourceKey<EntityType<?>>, EntityType<?>> builder = this.builder(tag);

        AnimalGardenAnimals.ALL.stream().
            filter(animal -> animal.fits(container)).
            map(animal -> ResourceKey.create(Registries.ENTITY_TYPE, animal.id())).
            forEach(builder::addOptional);
    }
}
