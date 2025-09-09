package nick.mahoragaorigin.keybind;

import nick.mahoragaorigin.net.Packets;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.PacketByteBuf;
import org.lwjgl.glfw.GLFW;

public class AdaptKeybind {
    private static KeyBinding ADAPT;

    public static void register() {
        ADAPT = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.mahoraga.adapt", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.gameplay")
        );
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (ADAPT.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(Packets.KEY_ADAPT, new PacketByteBuf(Unpooled.buffer()));
                }
            }
        });
    }
}
