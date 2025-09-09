package nick.mahoragaorigin.mixin;

import nick.mahoragaorigin.adapt.AdaptationService;
import nick.mahoragaorigin.adapt.PlayerAdaptationState;
import nick.mahoragaorigin.adapt.WeaponCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {

    // Scale damage if adapted (apply 75% reduction)
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
    private float mahoraga$scaleDamage(float amount, DamageSource source) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (self instanceof PlayerEntity player && !player.getWorld().isClient) {
            PlayerAdaptationState st = AdaptationService.get((ServerPlayerEntity) player);
            if (st != null) {
                WeaponCategory cat = detectCategoryFromSource(source);
                if (cat != null) {
                    amount = st.applyDamageReductionIfAdapted(cat, amount);
                }
            }
        }
        return amount;
    }

    // Record last weapon category + stack when taking damage
    @Inject(method = "damage", at = @At("HEAD"))
    private void mahoraga$recordLast(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (self instanceof PlayerEntity player && !player.getWorld().isClient) {
            PlayerAdaptationState st = AdaptationService.get((ServerPlayerEntity) player);
            if (st != null) {
                WeaponCategory cat = detectCategoryFromSource(source);
                st.lastWeaponCategory = cat;
                st.lastWeaponStack = getAttackerWeapon(source);
            }
        }
    }

    private WeaponCategory detectCategoryFromSource(DamageSource src) {
        Entity attacker = src.getAttacker();
        if (attacker instanceof PlayerEntity p) {
            ItemStack w = p.getMainHandStack();
            return WeaponCategory.fromWeapon(w);
        }
        String key = src.getType().msgId(); // Yarn name of damage type
        if (key.contains("arrow") || key.contains("projectile")) return WeaponCategory.ARROW;
        if (key.contains("explosion")) return WeaponCategory.EXPLOSION;
        if (key.contains("lava")) return WeaponCategory.LAVA;
        if (key.contains("in_fire") || key.contains("on_fire") || key.contains("hot_floor")) return WeaponCategory.FIRE;
        if (key.contains("drown")) return WeaponCategory.DROWNING;
        if (key.contains("suffocate")) return WeaponCategory.SUFFOCATION;
        if (key.contains("fall")) return WeaponCategory.FALL;
        if (key.contains("cactus") || key.contains("sweet_berry_bush")) return WeaponCategory.CACTUS;
        if (key.contains("wither")) return WeaponCategory.WITHER;
        return WeaponCategory.OTHER;
    }

    private ItemStack getAttackerWeapon(DamageSource src) {
        Entity attacker = src.getAttacker();
        if (attacker instanceof PlayerEntity p) return p.getMainHandStack().copy();
        return ItemStack.EMPTY;
    }
}
