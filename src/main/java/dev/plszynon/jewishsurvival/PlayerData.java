package dev.plszynon.jewishsurvival;

import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PlayerData {
    public Difficulty difficulty = Config.get().defaultDifficulty;
    public KosherMode kosher = Config.get().defaultKosherMode;
    public EnumSet<Restriction> custom = EnumSet.noneOf(Restriction.class);
    public int points = 0;
    public long meatAt = -1_000_000, dairyAt = -1_000_000;
    public boolean receivedJournal = false;
    public boolean wasResting = false;
    public int restSeconds = 0;
    public boolean restViolated = false;
    public boolean wasFasting = false;
    public int fastSeconds = 0;
    public boolean fastBroken = false;
    public int hanukkahNights = 0;
    public Set<String> done = new HashSet<>();
    public List<String> log = new ArrayList<>();

    private static final Gson GSON = new Gson();
    private static final Codec<PlayerData> CODEC = Codec.STRING.xmap(s -> GSON.fromJson(s, PlayerData.class), GSON::toJson);
    public static final AttachmentType<PlayerData> TYPE = AttachmentRegistry.<PlayerData>builder()
            .persistent(CODEC).copyOnDeath().initializer(PlayerData::new)
            .buildAndRegister(JewishSurvival.id("player_data"));

    public static void register() {}

    public static PlayerData of(Player p) { return p.getAttachedOrCreate(TYPE); }

    public EnumSet<Restriction> restrictions() {
        return difficulty == Difficulty.CUSTOM ? custom : difficulty.preset();
    }

    public void add(ServerPlayer p, int amount, String why) {
        String before = rank();
        points = Math.max(0, points + amount);
        log.add(0, (amount >= 0 ? "+" : "") + amount + "  " + why);
        while (log.size() > 8) log.remove(log.size() - 1);
        if (!rank().equals(before)) Util.tell(p, "Observance level: " + rank());
        if (points >= 300) Util.award(p, "devoted");
    }

    /** True only the first time a given key is claimed. */
    public boolean once(String key) {
        if (done.size() > 400) done.clear();
        return done.add(key);
    }

    public String rank() {
        return points >= 300 ? "Devoted" : points >= 150 ? "Steadfast" : points >= 60 ? "Practitioner"
                : points >= 20 ? "Learner" : "Curious";
    }
}
