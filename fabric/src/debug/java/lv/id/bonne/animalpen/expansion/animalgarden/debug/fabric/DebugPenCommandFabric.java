package lv.id.bonne.animalpen.expansion.animalgarden.debug.fabric;


import lv.id.bonne.animalpen.expansion.animalgarden.debug.DebugPenCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;


/**
 * Registers the dev-only {@code /animalgarden_debug} command. Loaded only by dev runs through the debug mod
 * in {@code src/debug/resources/fabric.mod.json}.
 */
public class DebugPenCommandFabric implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) ->
            DebugPenCommand.register(dispatcher));
    }
}
