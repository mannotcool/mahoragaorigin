package nick.mahoragaorigin.net;

import nick.mahoragaorigin.Mahoragaorigin;
import nick.mahoragaorigin.adapt.AdaptationService;
import nick.mahoragaorigin.adapt.PlayerAdaptationState;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

public class Packets {
    public static final Identifier KEY_ADAPT = id("key_adapt");
    public static final Identifier CLIENT_ANIM_NEW = id("client_anim_new");
    public static final Identifier CLIENT_ANIM_UPGRADE = id("client_anim_upgrade");
    public static final Identifier CLIENT_WHEEL_TICK = id("client_wheel_tick");
    public static final Identifier CLIENT_WHEEL_GLOW = id("client_wheel_glow");

    private static Identifier id(String path) {
        return new Identifier(Mahoragaorigin.MOD_ID, path);
    }

    // Register server-side listeners
    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(KEY_ADAPT, (server, player, handler, buf, responseSender) ->
                server.execute(() -> {
                    if (player instanceof ServerPlayerEntity) {
                        ServerPlayerEntity sp = (ServerPlayerEntity) player;
                        PlayerAdaptationState st = AdaptationService.get(sp);
                        if (st != null) {
                            PlayerAdaptationState.Result r = st.tryAdaptNow();
                            if (r.rotations() > 0) {
                                // rotate wheel
                                ServerPlayNetworking.send(sp, CLIENT_WHEEL_TICK, new PacketByteBuf(Unpooled.buffer()));
                                PacketByteBuf b = new PacketByteBuf(Unpooled.buffer());
                                b.writeItemStack(r.categoryIcon());
                                ServerPlayNetworking.send(sp, CLIENT_ANIM_NEW, b);
                            }
                            if (r.enchantUpgraded()) {
                                ServerPlayNetworking.send(sp, CLIENT_WHEEL_GLOW, new PacketByteBuf(Unpooled.buffer()));
                                PacketByteBuf b2 = new PacketByteBuf(Unpooled.buffer());
                                b2.writeItemStack(new ItemStack(Items.ENCHANTED_BOOK));
                                ServerPlayNetworking.send(sp, CLIENT_ANIM_UPGRADE, b2);
                            }
                        }
                    }
                })
        );
    }

    public static void sendWheelTick(ServerPlayerEntity sp) {
        ServerPlayNetworking.send(sp, CLIENT_WHEEL_TICK, PacketByteBufs.empty());
    }

    public static void sendWheelGlow(ServerPlayerEntity sp) {
        ServerPlayNetworking.send(sp, CLIENT_WHEEL_GLOW, PacketByteBufs.empty());
    }

    public static void sendNewAdaptationIcon(ServerPlayerEntity sp, ItemStack icon) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeItemStack(icon);
        ServerPlayNetworking.send(sp, CLIENT_ANIM_NEW, buf);
    }

    public static void sendEnchantUpgradeIcon(ServerPlayerEntity sp) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeItemStack(new ItemStack(Items.ENCHANTED_BOOK));
        ServerPlayNetworking.send(sp, CLIENT_ANIM_UPGRADE, buf);
    }
}
