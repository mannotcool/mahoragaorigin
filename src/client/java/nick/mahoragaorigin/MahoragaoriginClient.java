package nick.mahoragaorigin;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;

import nick.mahoragaorigin.client.DivineWheelRenderer;
import nick.mahoragaorigin.client.MahoragaClientData;
import nick.mahoragaorigin.net.ClientPackets;

@SuppressWarnings({"rawtypes", "unchecked"})
public class MahoragaoriginClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPackets.registerClient();

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, factoryCtx) -> {
            registrationHelper.register(new DivineWheelRenderer((FeatureRendererContext) entityRenderer));
        });

        ClientPackets.DivineWheelHooks.setHooks(
                MahoragaClientData::rotateOnce,
                MahoragaClientData::triggerGlow
        );
    }
}
