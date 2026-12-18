package dev.plszynon.jewishsurvival;

import java.util.EnumSet;

public enum Difficulty {
    OFF, GENTLE, TRADITIONAL, STRICT, CUSTOM;

    public EnumSet<Restriction> preset() {
        return switch (this) {
            case GENTLE -> EnumSet.of(Restriction.CRAFTING, Restriction.SMELTING);
            case TRADITIONAL -> EnumSet.of(Restriction.CRAFTING, Restriction.SMELTING, Restriction.MINING,
                    Restriction.BUILDING, Restriction.FIRE, Restriction.FARMING);
            case STRICT -> EnumSet.allOf(Restriction.class);
            default -> EnumSet.noneOf(Restriction.class);
        };
    }
}
