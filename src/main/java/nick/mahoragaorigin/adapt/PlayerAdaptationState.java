package nick.mahoragaorigin.adapt;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;

import java.util.*;

public class PlayerAdaptationState {

    public static final int MAX_SLOTS = 8;

    private final PlayerEntity player;

    // slots (weapon types and environmental categories)
    private final LinkedHashSet<WeaponCategory> adapted = new LinkedHashSet<>();

    // enchantments tied to a weapon category (id -> level)
    private final Map<WeaponCategory, Map<String,Integer>> enchantsPerCategory = new EnumMap<>(WeaponCategory.class);

    // last seen weapon/damage, recorded by mixins
    public WeaponCategory lastWeaponCategory = null;
    public ItemStack lastWeaponStack = ItemStack.EMPTY;
    public final Set<DamageType> lastBadEffects = new HashSet<>();

    public PlayerAdaptationState(PlayerEntity p) { this.player = p; }

    public void onDeath() {
        adapted.clear();
        enchantsPerCategory.clear();
        resetGrowth();
    }

    public boolean isAdapted(WeaponCategory cat) {
        return adapted.contains(cat);
    }

    public float applyDamageReductionIfAdapted(WeaponCategory cat, float amount) {
        if (adapted.contains(cat)) return amount * 0.25f; // 75% reduction
        return amount;
    }

    public Result tryAdaptNow() {
        int rotations = 0;
        boolean upgraded = false;
        ItemStack categoryIcon = ItemStack.EMPTY;

        // adapt weapon category if new and slots available
        if (lastWeaponCategory != null && !adapted.contains(lastWeaponCategory) && adapted.size() < MAX_SLOTS) {
            adapted.add(lastWeaponCategory);
            rotations++;
            categoryIcon = iconForCategory(lastWeaponCategory);
            mergeDamagingEnchantments(lastWeaponCategory, lastWeaponStack);
            onNewSlot();
        } else if (lastWeaponCategory != null && adapted.contains(lastWeaponCategory)) {
            // already adapted, check for enchant upgrades
            boolean changed = mergeDamagingEnchantments(lastWeaponCategory, lastWeaponStack);
            upgraded |= changed;
        }

        return new Result(rotations, upgraded, categoryIcon);
    }

    private void onNewSlot() {
        // growth via Pehkui (optional, safe to ignore if not present)
        if (FabricLoader.getInstance().isModLoaded("pehkui")) {
            try {
                var ScaleTypes = Class.forName("virtuoel.pehkui.api.ScaleTypes");
                var heightField = ScaleTypes.getField("HEIGHT");
                var widthField = ScaleTypes.getField("WIDTH");
                Object HEIGHT = heightField.get(null);
                Object WIDTH  = widthField.get(null);
                var getScaleData = HEIGHT.getClass().getMethod("getScaleData", LivingEntity.class);
                Object hData = getScaleData.invoke(HEIGHT, player);
                Object wData = getScaleData.invoke(WIDTH , player);
                float scale = 1.0f + adapted.size() * 0.25f; // grows +0.5 block per slot approx
                hData.getClass().getMethod("setScale", float.class).invoke(hData, scale);
                wData.getClass().getMethod("setScale", float.class).invoke(wData, scale);
            } catch (Throwable ignore) {}
        }
    }

    private void resetGrowth() {
        if (FabricLoader.getInstance().isModLoaded("pehkui")) {
            try {
                var ScaleTypes = Class.forName("virtuoel.pehkui.api.ScaleTypes");
                var heightField = ScaleTypes.getField("HEIGHT");
                var widthField = ScaleTypes.getField("WIDTH");
                Object HEIGHT = heightField.get(null);
                Object WIDTH  = widthField.get(null);
                var getScaleData = HEIGHT.getClass().getMethod("getScaleData", LivingEntity.class);
                Object hData = getScaleData.invoke(HEIGHT, player);
                Object wData = getScaleData.invoke(WIDTH , player);
                hData.getClass().getMethod("setScale", float.class).invoke(hData, 1.0f);
                wData.getClass().getMethod("setScale", float.class).invoke(wData, 1.0f);
            } catch (Throwable ignore) {}
        }
    }

    // merges damaging enchantments for the weapon type
    private boolean mergeDamagingEnchantments(WeaponCategory cat, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        Map<Enchantment, Integer> map = EnchantmentHelper.get(stack);
        if (map.isEmpty()) return false;
        Map<String, Integer> dest = enchantsPerCategory.computeIfAbsent(cat, k -> new HashMap<>());
        boolean changed = false;
        for (var e : map.entrySet()) {
            String id = EnchantmentHelper.getEnchantmentId(e.getKey()).toString();
            if (isDamagingEnchant(id)) {
                int level = e.getValue();
                int prev = dest.getOrDefault(id, 0);
                if (level > prev) {
                    dest.put(id, level);
                    changed = true;
                }
            }
        }
        return changed;
    }

    private boolean isDamagingEnchant(String id) {
        return id.contains("sharpness") || id.contains("smite") || id.contains("bane_of_arthropods")
                || id.contains("fire_aspect") || id.contains("knockback")
                || id.contains("power") || id.contains("punch") || id.contains("flame")
                || id.contains("impaling");
    }

    private ItemStack iconForCategory(WeaponCategory cat) {
        return switch (cat) {
            case SWORD -> new ItemStack(Items.IRON_SWORD);
            case AXE -> new ItemStack(Items.IRON_AXE);
            case BOW -> new ItemStack(Items.BOW);
            case CROSSBOW -> new ItemStack(Items.CROSSBOW);
            case TRIDENT -> new ItemStack(Items.TRIDENT);
            case FIST -> new ItemStack(Items.LEATHER_HELMET);
            case ARROW -> new ItemStack(Items.ARROW);
            case FIRE, LAVA -> new ItemStack(Items.FIRE_CHARGE);
            case EXPLOSION -> new ItemStack(Items.TNT);
            case DROWNING -> new ItemStack(Items.WATER_BUCKET);
            case SUFFOCATION -> new ItemStack(Items.SAND);
            case FALL -> new ItemStack(Items.FEATHER);
            case CACTUS -> new ItemStack(Items.CACTUS);
            case WITHER -> new ItemStack(Items.WITHER_ROSE);
            case POISON -> new ItemStack(Items.SPIDER_EYE);
            default -> new ItemStack(Items.BELL);
        };
    }

    public record Result(int rotations, boolean enchantUpgraded, ItemStack categoryIcon) {}

    public NbtCompound toNbt() { return new NbtCompound(); }
    public void fromNbt(NbtCompound nbt) {}
}
