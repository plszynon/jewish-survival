import dev.plszynon.jewishsurvival.HebrewCalendar;
import java.time.LocalDate;

public class CalTest {
    static void check(String g, String want) {
        String got = HebrewCalendar.of(LocalDate.parse(g)).pretty();
        if (!got.equals(want)) throw new AssertionError(g + " got " + got + " want " + want);
    }
    public static void main(String[] a) {
        check("2024-10-03", "1 Tishrei 5785");
        check("2025-09-23", "1 Tishrei 5786");
        check("2026-04-02", "15 Nisan 5786");
        check("2026-05-22", "6 Sivan 5786");
        check("2026-09-21", "10 Tishrei 5787");
        check("2026-12-05", "25 Kislev 5787");
        check("2024-03-24", "14 Adar II 5784");
        for (LocalDate d = LocalDate.of(2000, 1, 1); d.getYear() < 2200; d = d.plusDays(1)) HebrewCalendar.of(d);
        System.out.println("calendar OK");
    }
}
