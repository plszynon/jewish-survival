package dev.plszynon.jewishsurvival;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Fixed (arithmetic) Hebrew calendar. Pure Java, no Minecraft classes. */
public final class HebrewCalendar {
    public enum Month { TISHREI, CHESHVAN, KISLEV, TEVET, SHEVAT, ADAR_I, ADAR, NISAN, IYAR, SIVAN, TAMUZ, AV, ELUL }

    public enum Holiday {
        ROSH_HASHANAH("Rosh Hashanah"), YOM_KIPPUR("Yom Kippur"), SUKKOT("Sukkot"), HANUKKAH("Hanukkah"),
        PURIM("Purim"), PASSOVER("Passover"), SHAVUOT("Shavuot");
        public final String title;
        Holiday(String title) { this.title = title; }
    }

    public record Date(int year, Month month, int day) {
        public String pretty() {
            String m = month == Month.ADAR && isLeap(year) ? "Adar II"
                    : month == Month.ADAR_I ? "Adar I"
                    : month.name().charAt(0) + month.name().substring(1).toLowerCase(java.util.Locale.ROOT);
            return day + " " + m + " " + year;
        }
    }

    private static final long OFFSET = LocalDate.of(2026, 9, 12).toEpochDay() - newYear(5787);

    public static boolean isLeap(int year) { return Math.floorMod(7 * year + 1, 19) < 7; }

    private static long molad(int year) {
        long months = Math.floorDiv(235L * year - 234, 19);
        long parts = 12084 + 13753 * months;
        long day = months * 29 + Math.floorDiv(parts, 25920);
        return Math.floorMod(3 * (day + 1), 7) < 3 ? day + 1 : day;
    }

    private static long newYear(int year) {
        long prev = molad(year - 1), now = molad(year), next = molad(year + 1);
        return now + (next - now == 356 ? 2 : now - prev == 382 ? 1 : 0);
    }

    private static int monthLength(int year, Month m) {
        long len = newYear(year + 1) - newYear(year);
        return switch (m) {
            case TISHREI, SHEVAT, NISAN, SIVAN, AV -> 30;
            case CHESHVAN -> len % 10 == 5 ? 30 : 29;
            case KISLEV -> len % 10 == 3 ? 29 : 30;
            case ADAR_I -> isLeap(year) ? 30 : 0;
            default -> 29;
        };
    }

    public static Date of(LocalDate date) {
        long d = date.toEpochDay() - OFFSET;
        int year = date.getYear() + 3760;
        while (newYear(year + 1) <= d) year++;
        while (newYear(year) > d) year--;
        int rest = (int) (d - newYear(year));
        for (Month m : Month.values()) {
            int len = monthLength(year, m);
            if (rest < len) return new Date(year, m, rest + 1);
            rest -= len;
        }
        throw new IllegalStateException("bad date " + date);
    }

    public static boolean isShabbat(LocalDate d) { return d.getDayOfWeek() == DayOfWeek.SATURDAY; }

    /** 1..8 during Hanukkah, otherwise 0. */
    public static int hanukkahNight(LocalDate d) {
        for (int back = 0; back < 8; back++) {
            Date h = of(d.minusDays(back));
            if (h.month() == Month.KISLEV && h.day() == 25) return back + 1;
        }
        return 0;
    }

    public static Holiday holiday(LocalDate d, boolean diaspora) {
        if (hanukkahNight(d) > 0) return Holiday.HANUKKAH;
        Date h = of(d);
        int day = h.day();
        return switch (h.month()) {
            case TISHREI -> day <= 2 ? Holiday.ROSH_HASHANAH : day == 10 ? Holiday.YOM_KIPPUR
                    : day >= 15 && day <= 21 ? Holiday.SUKKOT : null;
            case ADAR -> day == 14 ? Holiday.PURIM : null;
            case NISAN -> day >= 15 && day <= (diaspora ? 22 : 21) ? Holiday.PASSOVER : null;
            case SIVAN -> day == 6 || (diaspora && day == 7) ? Holiday.SHAVUOT : null;
            default -> null;
        };
    }

    /** Festival days with work restrictions (Yom Tov and Yom Kippur). */
    public static boolean isFestivalRestDay(LocalDate d, boolean diaspora) {
        Date h = of(d);
        int day = h.day();
        return switch (h.month()) {
            case TISHREI -> day <= 2 || day == 10 || day == 15 || (diaspora && day == 16);
            case NISAN -> day == 15 || day == 21 || (diaspora && (day == 16 || day == 22));
            case SIVAN -> day == 6 || (diaspora && day == 7);
            default -> false;
        };
    }
}
