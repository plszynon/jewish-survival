package dev.plszynon.jewishsurvival;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;

public final class Rules {
    /** Protecting life overrides every restriction (pikuach nefesh). */
    public static boolean inDanger(ServerPlayer p) {
        return p.getHealth() <= 8 || p.isOnFire() || p.isUnderWater()
                || !p.level().getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(8)).isEmpty();
    }

    /** Returns true if the action must be cancelled. */
    public static boolean blocks(ServerPlayer p, Restriction r) {
        if (p.isCreative() || p.isSpectator()) return false;
        Time time = Time.now(p.level().getServer());
        if (!time.resting()) return false;
        PlayerData data = PlayerData.of(p);
        if (!data.restrictions().contains(r)) return false;
        // On festivals (not Shabbat or Yom Kippur) cooking food is permitted.
        if (r == Restriction.SMELTING && !time.shabbat() && !time.yomKippur()) return false;
        if (inDanger(p)) {
            Util.hint(p, "Protecting life comes first - this is allowed.");
            return false;
        }
        data.restViolated = true;
        Util.hint(p, r.title + " is set aside until " + (time.shabbat() ? "Shabbat" : "the festival") + " ends.");
        return true;
    }
}
