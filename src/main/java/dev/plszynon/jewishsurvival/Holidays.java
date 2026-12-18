package dev.plszynon.jewishsurvival;

import dev.plszynon.jewishsurvival.HebrewCalendar.Holiday;
import dev.plszynon.jewishsurvival.item.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

public final class Holidays {
    public static String about(Holiday h) {
        return switch (h) {
            case ROSH_HASHANAH -> "New year. Sound the shofar and eat apple with honey.";
            case YOM_KIPPUR -> "Day of atonement. Fast until nightfall if your health allows. Give tzedakah.";
            case SUKKOT -> "Eat in a sukkah (schach roof, three walls) and take up the lulav and etrog.";
            case HANUKKAH -> "Light the menorah each night, spin the dreidel, enjoy sufganiyot.";
            case PURIM -> "Hear the Megillah and give hamantaschen to a villager (mishloach manot).";
            case PASSOVER -> "Avoid chametz. Eat matzah on the first night at the seder.";
            case SHAVUOT -> "Study Torah at night and enjoy dairy foods such as cheesecake.";
        };
    }

    public static void ate(ServerPlayer p, ItemStack s, Time time) {
        PlayerData d = PlayerData.of(p);
        Holiday h = time.holiday();
        if (s.is(ModContent.APPLE_AND_HONEY) && h == Holiday.ROSH_HASHANAH) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            reward(p, "rosh_hashanah", "apple:" + time.today().getYear(), 5, "A sweet new year");
        }
        if (s.is(ModContent.CHALLAH) && time.shabbat()) {
            p.addEffect(new MobEffectInstance(MobEffects.SATURATION, 20, 0));
            if (d.once("challah:" + time.today())) d.add(p, 2, "Shabbat meal with challah");
        }
        if (s.is(ModContent.MATZAH) && h == Holiday.PASSOVER && time.isNight()
                && HebrewCalendar.of(time.today()).day() == 15) {
            reward(p, "passover", "seder:" + time.today().getYear(), 15, "Matzah at the seder");
        }
        if (s.is(ModContent.CHEESECAKE) && h == Holiday.SHAVUOT && d.once("cheesecake:" + time.today().getYear())) {
            d.add(p, 3, "Shavuot dairy meal");
        }
        if (h == Holiday.SUKKOT && inSukkah(p)) {
            reward(p, "sukkot", "sukkah:" + time.today(), 4, "Ate in a sukkah");
        }
    }

    public static void reward(ServerPlayer p, String advancement, String key, int points, String why) {
        PlayerData d = PlayerData.of(p);
        if (!d.once(key)) return;
        d.add(p, points, why);
        Util.award(p, advancement);
        Util.chime(p);
    }

    /** Schach within 4 blocks overhead and walls within 3 blocks on at least three sides. */
    public static boolean inSukkah(ServerPlayer p) {
        BlockPos head = p.blockPosition().above();
        boolean roof = false;
        for (int i = 1; i <= 4; i++) {
            if (p.level().getBlockState(head.above(i)).is(ModContent.SCHACH)) roof = true;
        }
        if (!roof) return false;
        int walls = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            for (int i = 1; i <= 3; i++) {
                if (p.level().getBlockState(p.blockPosition().relative(dir, i)).blocksMotion()) { walls++; break; }
            }
        }
        return walls >= 3;
    }
}
