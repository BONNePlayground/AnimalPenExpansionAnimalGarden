package lv.id.bonne.animalpen.expansion.animalgarden.provider.fabric;


import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;


/**
 * Data generation entry point. Generated files go to {@code common/src/main/generated}, which both loaders use.
 */
public class AnimalGardenFabricDataGen implements DataGeneratorEntrypoint
{
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator)
    {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

        pack.addProvider(ModAnimalInteractionProvider::new);
        pack.addProvider(ModLootTableProvider::new);
        pack.addProvider(ModEntityTypeTagsProvider::new);
    }
}
