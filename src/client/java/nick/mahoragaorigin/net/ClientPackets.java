package nick.mahoragaorigin.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;

/** Client-only packet handlers + animation hooks. */
public class ClientPackets {

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(Packets.CLIENT_WHEEL_TICK, (client, handler, buf, responseSender) ->
                client.execute(() -> DivineWheelHooks.rotateWheelOnce())
        );

        ClientPlayNetworking.registerGlobalReceiver(Packets.CLIENT_WHEEL_GLOW, (client, handler, buf, responseSender) ->
                client.execute(() -> DivineWheelHooks.glowWheel())
        );

        ClientPlayNetworking.registerGlobalReceiver(Packets.CLIENT_ANIM_NEW, (client, handler, buf, responseSender) -> {
            ItemStack icon = buf.readItemStack();
            client.execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.playSound(SoundEvents.BLOCK_BELL_USE, 1.0f, 1.0f);
                    mc.gameRenderer.showFloatingItem(icon);
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(Packets.CLIENT_ANIM_UPGRADE, (client, handler, buf, responseSender) -> {
            ItemStack icon = buf.readItemStack();
            client.execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.playSound(SoundEvents.BLOCK_BELL_USE, 1.0f, 1.5f);
                    mc.gameRenderer.showFloatingItem(icon);
                }
            });
        });
    }

    /** Hooks set by client init/renderer so packets can trigger animations. */
    public static class DivineWheelHooks {
        public static Runnable rotateWheelOnce = () -> {};
        public static Runnable glowWheel = () -> {};

        public static void setHooks(Runnable rot, Runnable glow) {
            rotateWheelOnce = (rot != null) ? rot : () -> {};
            glowWheel       = (glow != null) ? glow : () -> {};
        }

        public static void rotateWheelOnce() { rotateWheelOnce.run(); }
        public static void glowWheel()       { glowWheel.run(); }
    }
}
