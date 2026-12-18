package dev.plszynon.jewishsurvival;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Server-wide settings, stored in config/jewishsurvival.json. */
public final class Config {
    public String startDate = "2026-08-31";
    public int dayOffset = 0;
    public boolean diaspora = true;
    public int nightfallDelayTicks = 1000;
    public boolean reminders = true;
    public boolean allowPlayerSettings = true;
    public boolean lockSettingsOnRestDays = false;
    public boolean giveJournalOnFirstJoin = true;
    public Difficulty defaultDifficulty = Difficulty.TRADITIONAL;
    public KosherMode defaultKosherMode = KosherMode.SICKNESS;
    public int meatToDairyTicks = 7200;
    public int dairyToMeatTicks = 1200;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public static Config get() { return instance; }

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("jewishsurvival.json"); }

    public static void load() {
        try {
            if (Files.exists(path())) {
                Config c = GSON.fromJson(Files.readString(path()), Config.class);
                if (c != null) instance = c;
                if (instance.defaultDifficulty == null) instance.defaultDifficulty = Difficulty.TRADITIONAL;
                if (instance.defaultKosherMode == null) instance.defaultKosherMode = KosherMode.SICKNESS;
                java.time.LocalDate.parse(instance.startDate);
            }
        } catch (IOException | RuntimeException e) {
            JewishSurvival.LOGGER.warn("Bad config, using defaults", e);
            instance = new Config();
            return;
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(instance));
        } catch (IOException e) {
            JewishSurvival.LOGGER.warn("Could not save config", e);
        }
    }
}
