package nick.mahoragaorigin;

import net.fabricmc.api.ModInitializer;
import nick.mahoragaorigin.adapt.AdaptationService;
import nick.mahoragaorigin.net.Packets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Mahoragaorigin implements ModInitializer {
	public static final String MOD_ID = "mahoragaorigin";

    @Override
    public void onInitialize() {
        Packets.registerServer();
        nick.mahoragaorigin.command.AdaptCommand.register();
        AdaptationService.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // Any periodic server tick logic if needed
        });
    }
}