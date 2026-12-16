package lv.id.bonne.animalpen.expansion.animalgarden.forge;


import lv.id.bonne.animalpen.expansion.animalgarden.AnimalPenExpansionAnimalGarden;
import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;


@Mod(AnimalPenExpansionAnimalGarden.MOD_ID)
public final class AnimalPenExpansionAnimalGardenForge
{
    public AnimalPenExpansionAnimalGardenForge()
    {
        // Submit our event bus to let Architectury API register our content on the right time.
        EventBuses.registerModEventBus(AnimalPenExpansionAnimalGarden.MOD_ID,
            FMLJavaModLoadingContext.get().getModEventBus());

        // Run our common setup.
        AnimalPenExpansionAnimalGarden.init();
    }
}
