package lv.id.bonne.animalpen.expansion.animalgarden.debug.neoforge;


import lv.id.bonne.animalpen.expansion.animalgarden.AnimalPenExpansionAnimalGarden;
import lv.id.bonne.animalpen.expansion.animalgarden.debug.DebugPenCommand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;


/**
 * Registers the dev-only {@code /animalgarden_debug} command. Dev runs add the debug source set to the mod,
 * so NeoForge finds this class by its {@link EventBusSubscriber} annotation.
 */
@EventBusSubscriber(modid = AnimalPenExpansionAnimalGarden.MOD_ID)
public class DebugPenCommandNeoForge
{
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event)
    {
        DebugPenCommand.register(event.getDispatcher());
    }
}
