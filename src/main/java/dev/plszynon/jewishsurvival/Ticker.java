package dev.plszynon.jewishsurvival;

import dev.plszynon.jewishsurvival.HebrewCalendar.Holiday;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Runs once a second: announcements, reminders, rest-day and fast tracking. */
public final class Ticker {
    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        Time time = Time.now(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) update(p, time);
    }

    private static void update(ServerPlayer p, Time time) {
        PlayerData d = PlayerData.of(p);
        boolean resting = time.resting();
        if (resting && !d.wasResting) {
            d.restSeconds = 0;
            d.restViolated = false;
            Util.tell(p, time.shabbat() ? "Shabbat has begun. Shabbat shalom!" : "A festival has begun. Chag sameach!");
            Util.chime(p);
        } else if (!resting && d.wasResting) {
            Util.tell(p, "The day of rest has ended. Have a good week!");
            Util.chime(p);
            if (!d.restViolated && d.restSeconds >= 30 && !d.restrictions().isEmpty()) {
                d.add(p, 10, "Observed a day of rest");
                Util.award(p, "first_shabbat");
            }
        }
        d.wasResting = resting;
        if (resting) d.restSeconds++;

        boolean fastDay = time.yomKippur();
        if (fastDay && !d.wasFasting) {
            d.fastSeconds = 0;
            d.fastBroken = false;
        } else if (!fastDay && d.wasFasting && !d.fastBroken && d.fastSeconds >= 30) {
            Holidays.reward(p, "yom_kippur", "fast:" + time.today().getYear(), 20, "Completed the Yom Kippur fast");
        }
        d.wasFasting = fastDay;
        if (fastDay) d.fastSeconds++;

        Holiday h = time.holiday();
        if (h != null && d.once("announce:" + h + ":" + time.today().getYear())) {
            Util.tell(p, h.title + ": " + Holidays.about(h));
        }
        if (Config.get().reminders) {
            int t = time.timeOfDay();
            boolean eve = !resting && (HebrewCalendar.isShabbat(time.civil().plusDays(1))
                    || HebrewCalendar.isFestivalRestDay(time.civil().plusDays(1), Config.get().diaspora));
            if (eve && t >= 6000 && t < 9000 && d.once("eve1:" + time.civil())) {
                Util.tell(p, "A day of rest begins at sunset. Finish your work and prepare candles.");
            }
            if (eve && t >= 10500 && t < 12000 && d.once("eve2:" + time.civil())) {
                Util.tell(p, "Sunset is near. Light candles now.");
            }
            if (time.holiday() == Holiday.HANUKKAH && time.isNight() && d.once("menorah:" + time.today())) {
                Util.tell(p, "Remember to light the menorah.");
            }
        }
    }
}
