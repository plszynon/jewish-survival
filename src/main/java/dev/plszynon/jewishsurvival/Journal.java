package dev.plszynon.jewishsurvival;

import com.google.gson.Gson;
import dev.plszynon.jewishsurvival.HebrewCalendar.Holiday;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Builds the journal contents and applies settings changes requested from the client. */
public final class Journal {
    public static final String[][] ACHIEVEMENTS = {
            {"first_shabbat", "Day of Rest"}, {"shabbat_candles", "Light of Shabbat"}, {"kosher_meal", "Kosher Table"},
            {"rosh_hashanah", "A Sweet Year"}, {"yom_kippur", "Day of Atonement"}, {"sukkot", "Booth of Joy"},
            {"hanukkah", "Eight Nights"}, {"purim", "Purim Joy"}, {"passover", "Seder Night"},
            {"shavuot", "Night of Learning"}, {"tzedakah", "Giving Hand"}, {"devoted", "Devoted"}};

    public static class Snapshot {
        public String hebrewDate, status, upcoming, difficulty, kosher, rank;
        public int points, nextRankAt;
        public boolean allowSettings;
        public List<String> restrictions = new ArrayList<>();
        public List<Boolean> restrictionOn = new ArrayList<>();
        public List<String> log = new ArrayList<>();
        public List<String> achievements = new ArrayList<>();
        public List<Boolean> achievementDone = new ArrayList<>();
    }

    private static final Gson GSON = new Gson();

    public static String snapshotJson(ServerPlayer p) {
        PlayerData d = PlayerData.of(p);
        Time t = Time.now(p.level().getServer());
        Snapshot s = new Snapshot();
        s.hebrewDate = HebrewCalendar.of(t.today()).pretty() + (t.timeOfDay() >= 12000 ? " (after sunset)" : "");
        Holiday h = t.holiday();
        s.status = t.yomKippur() ? "Yom Kippur - fast day" : t.shabbat() ? "Shabbat" : t.festival() ? "Festival day"
                : h != null ? h.title : "Weekday";
        s.upcoming = upcoming(t);
        s.difficulty = d.difficulty.name();
        s.kosher = d.kosher.name();
        s.points = d.points;
        s.rank = d.rank();
        s.nextRankAt = d.points < 20 ? 20 : d.points < 60 ? 60 : d.points < 150 ? 150 : d.points < 300 ? 300 : -1;
        s.allowSettings = Config.get().allowPlayerSettings;
        for (Restriction r : Restriction.values()) {
            s.restrictions.add(r.title);
            s.restrictionOn.add(d.restrictions().contains(r));
        }
        s.log = d.log;
        for (String[] a : ACHIEVEMENTS) {
            AdvancementHolder holder = p.level().getServer().getAdvancements().get(JewishSurvival.id(a[0]));
            s.achievements.add(a[1]);
            s.achievementDone.add(holder != null && p.getAdvancements().getOrStartProgress(holder).isDone());
        }
        return GSON.toJson(s);
    }

    public static String upcoming(Time t) {
        boolean dia = Config.get().diaspora;
        LocalDate day = t.today();
        for (int i = 1; i < 400; i++) {
            LocalDate d = day.plusDays(i);
            Holiday h = HebrewCalendar.holiday(d, dia);
            if (h != null && HebrewCalendar.holiday(d.minusDays(1), dia) != h) {
                return h.title + " in " + i + (i == 1 ? " day" : " days");
            }
        }
        return "-";
    }

    public static void apply(ServerPlayer p, String action) {
        Config c = Config.get();
        if (!c.allowPlayerSettings) { Util.tell(p, "Settings are fixed by the server."); return; }
        Time t = Time.now(p.level().getServer());
        if (c.lockSettingsOnRestDays && t.resting() && !action.equals("refresh")) {
            Util.tell(p, "Settings cannot be changed during a day of rest.");
            return;
        }
        PlayerData d = PlayerData.of(p);
        try {
            if (action.equals("difficulty:next")) {
                Difficulty[] v = Difficulty.values();
                d.difficulty = v[(d.difficulty.ordinal() + 1) % v.length];
            } else if (action.equals("kosher:next")) {
                KosherMode[] v = KosherMode.values();
                d.kosher = v[(d.kosher.ordinal() + 1) % v.length];
            } else if (action.startsWith("toggle:")) {
                Restriction r = Restriction.valueOf(action.substring(7));
                if (d.difficulty != Difficulty.CUSTOM) {
                    d.custom = java.util.EnumSet.noneOf(Restriction.class);
                    d.custom.addAll(d.difficulty.preset());
                    d.difficulty = Difficulty.CUSTOM;
                }
                if (!d.custom.remove(r)) d.custom.add(r);
            }
        } catch (IllegalArgumentException ignored) {
            // unknown action: ignore
        }
    }
}
