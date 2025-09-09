package nick.mahoragaorigin.adapt;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AdaptationService {
    private static final Map<UUID, PlayerAdaptationState> STATES = new ConcurrentHashMap<>();

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> STATES.clear());
    }

    public static PlayerAdaptationState get(ServerPlayerEntity sp) {
        return STATES.computeIfAbsent(sp.getUuid(), k -> new PlayerAdaptationState(sp));
    }

    public static void onDeath(ServerPlayerEntity sp) {
        PlayerAdaptationState st = STATES.get(sp.getUuid());
        if (st != null) st.onDeath();
    }
}
