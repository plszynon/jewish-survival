package dev.plszynon.jewishsurvival;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Food {
    public static final TagKey<Item> MEAT = tag("meat");
    public static final TagKey<Item> DAIRY = tag("dairy");
    public static final TagKey<Item> NOT_KOSHER = tag("not_kosher");
    public static final TagKey<Item> CHAMETZ = tag("chametz");

    private static TagKey<Item> tag(String name) { return TagKey.create(Registries.ITEM, JewishSurvival.id(name)); }

    public static String describe(ItemStack s) {
        String base = s.is(NOT_KOSHER) ? "Not kosher" : s.is(MEAT) ? "Kosher - meat" : s.is(DAIRY) ? "Kosher - dairy" : "Kosher - pareve";
        return s.is(CHAMETZ) ? base + " (chametz)" : base;
    }

    /** Why this food breaks a rule for this player right now, or null. */
    public static String problem(ServerPlayer p, ItemStack s) {
        PlayerData d = PlayerData.of(p);
        if (d.kosher == KosherMode.OFF) return null;
        Config c = Config.get();
        long now = p.level().getGameTime();
        if (s.is(NOT_KOSHER)) return "That food is not kosher.";
        if (s.is(DAIRY) && now - d.meatAt < c.meatToDairyTicks)
            return "Wait " + (c.meatToDairyTicks - (now - d.meatAt)) / 20 + "s after meat before dairy.";
        if (s.is(MEAT) && now - d.dairyAt < c.dairyToMeatTicks)
            return "Wait " + (c.dairyToMeatTicks - (now - d.dairyAt)) / 20 + "s after dairy before meat.";
        if (s.is(CHAMETZ) && Time.now(p.level().getServer()).holiday() == HebrewCalendar.Holiday.PASSOVER)
            return "Chametz is not eaten during Passover.";
        return null;
    }

    /** True if eating must be stopped before it starts. */
    public static boolean refuse(ServerPlayer p, ItemStack s) {
        if (p.isCreative() || PlayerData.of(p).kosher != KosherMode.PREVENT) return false;
        String problem = problem(p, s);
        if (problem != null) Util.hint(p, problem);
        return problem != null;
    }

    public static void eaten(ServerPlayer p, ItemStack s) {
        PlayerData d = PlayerData.of(p);
        Time time = Time.now(p.level().getServer());
        String problem = problem(p, s);
        if (time.yomKippur() && !s.is(Items.MILK_BUCKET)) breakFast(p, d);
        if (problem != null) {
            Util.hint(p, problem);
            d.add(p, -3, problem);
            if (d.kosher == KosherMode.SICKNESS) {
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
            }
        } else if (d.kosher != KosherMode.OFF) {
            Util.award(p, "kosher_meal");
            if (d.once("meal:" + time.today())) d.add(p, 1, "Kept kosher today");
        }
        if (s.is(MEAT)) d.meatAt = p.level().getGameTime();
        if (s.is(DAIRY)) d.dairyAt = p.level().getGameTime();
        Holidays.ate(p, s, time);
    }

    public static void breakFast(ServerPlayer p, PlayerData d) {
        if (p.getFoodData().getFoodLevel() <= 6 || p.getHealth() <= 8) {
            Util.hint(p, "Eating to protect your health is the right thing to do. No penalty.");
        } else {
            d.fastBroken = true;
        }
    }
}
