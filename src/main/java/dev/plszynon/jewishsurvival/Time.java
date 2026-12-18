package dev.plszynon.jewishsurvival;

import net.minecraft.server.MinecraftServer;
import java.time.LocalDate;

/**
 * Maps world time to dates. A Jewish day begins at sunset (tick 12000), so after sunset
 * the date is already "tomorrow". Rest days end only at nightfall.
 */
public record Time(long dayTime, LocalDate civil, LocalDate today, LocalDate lingering) {
    public static Time now(MinecraftServer server) {
        long t = server.overworld().getDayTime();
        Config c = Config.get();
        LocalDate start = LocalDate.parse(c.startDate).plusDays(c.dayOffset);
        return new Time(t,
                start.plusDays(Math.floorDiv(t, 24000L)),
                start.plusDays(Math.floorDiv(t + 12000, 24000L)),
                start.plusDays(Math.floorDiv(t + 12000 - c.nightfallDelayTicks, 24000L)));
    }

    public int timeOfDay() { return (int) Math.floorMod(dayTime, 24000L); }
    public boolean isNight() { int t = timeOfDay(); return t >= 13000 && t < 23000; }

    public boolean shabbat() {
        return HebrewCalendar.isShabbat(today) || HebrewCalendar.isShabbat(lingering);
    }

    public boolean festival() {
        boolean d = Config.get().diaspora;
        return HebrewCalendar.isFestivalRestDay(today, d) || HebrewCalendar.isFestivalRestDay(lingering, d);
    }

    public boolean resting() { return shabbat() || festival(); }

    public boolean yomKippur() {
        boolean d = Config.get().diaspora;
        return HebrewCalendar.holiday(today, d) == HebrewCalendar.Holiday.YOM_KIPPUR
                || HebrewCalendar.holiday(lingering, d) == HebrewCalendar.Holiday.YOM_KIPPUR;
    }

    public HebrewCalendar.Holiday holiday() { return HebrewCalendar.holiday(today, Config.get().diaspora); }
}
