package nick.mahoragaorigin.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import nick.mahoragaorigin.adapt.AdaptationService;
import nick.mahoragaorigin.adapt.PlayerAdaptationState;
import nick.mahoragaorigin.net.Packets;

public final class AdaptCommand {

    private AdaptCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            register(dispatcher);
        });
    }

    private static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("mahoragaorigin_adapt")
                        .executes(AdaptCommand::runAdapt)
        );
    }

    private static int runAdapt(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        ServerPlayerEntity sp;
        try {
            sp = src.getPlayer();
        } catch (Exception e) {
            return 0; // not a player
        }

        PlayerAdaptationState state = AdaptationService.get(sp);
        if (state == null) return 0;

        PlayerAdaptationState.Result r = state.tryAdaptNow();
        // Mirror what you do when handling the key packet:
        if (r.rotations() > 0) {
            Packets.sendWheelTick(sp); // rotate wheel + icon
            Packets.sendNewAdaptationIcon(sp, r.categoryIcon());
        }
        if (r.enchantUpgraded()) {
            Packets.sendWheelGlow(sp);
            Packets.sendEnchantUpgradeIcon(sp);
        }
        return 1;
    }
}
