package lv.id.bonne.animalpen.expansion.animalgarden.debug.forge;


import lv.id.bonne.animalpen.expansion.animalgarden.AnimalPenExpansionAnimalGarden;
import lv.id.bonne.animalpen.expansion.animalgarden.debug.DebugPenCommand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


/**
 * Registers the dev-only {@code /animalgarden_debug} command. Dev runs add the debug source set to the mod,
 * so Forge finds this class by its {@link Mod.EventBusSubscriber} annotation.
 */
@Mod.EventBusSubscriber(modid = AnimalPenExpansionAnimalGarden.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DebugPenCommandForge
{
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event)
    {
        DebugPenCommand.register(event.getDispatcher());
    }
}
