package nick.mahoragaorigin.adapt;

import net.minecraft.item.*;

public enum WeaponCategory {
    SWORD, AXE, BOW, CROSSBOW, TRIDENT, FIST, OTHER, ARROW,
    FIRE, LAVA, EXPLOSION, DROWNING, SUFFOCATION, FALL, CACTUS, WITHER, POISON;

    public static WeaponCategory fromWeapon(ItemStack stack) {
        Item i = stack.getItem();
        if (i instanceof SwordItem) return SWORD;
        if (i instanceof AxeItem) return AXE;
        if (i instanceof BowItem) return BOW;
        if (i instanceof CrossbowItem) return CROSSBOW;
        if (i instanceof TridentItem) return TRIDENT;
        if (stack.isEmpty()) return FIST;
        return OTHER;
    }
}
