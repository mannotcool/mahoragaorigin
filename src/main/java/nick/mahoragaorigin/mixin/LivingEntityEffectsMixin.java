package nick.mahoragaorigin.mixin;

import nick.mahoragaorigin.adapt.AdaptationService;
import nick.mahoragaorigin.adapt.PlayerAdaptationState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityEffectsMixin {

    @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;)Z",
            at = @At("HEAD"))
    private void mahoraga$recordEffect(StatusEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (self instanceof ServerPlayerEntity) {
            ServerPlayerEntity sp = (ServerPlayerEntity) self;
            PlayerAdaptationState st = AdaptationService.get(sp);
            if (st != null && !effect.getEffectType().isBeneficial()) {
                // record harmful effect (for future expansion, e.g. poison, wither)
                st.lastBadEffects.add(sp.getWorld().getDamageSources().magic().getType());
            }
        }
    }
}
