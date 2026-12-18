package dev.plszynon.jewishsurvival;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class JewishCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> build(dispatcher));
    }

    private static void build(CommandDispatcher<CommandSourceStack> d) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("jewish")
                .executes(ctx -> { Net.openJournal(ctx.getSource().getPlayerOrException()); return 1; });

        root.then(Commands.literal("status").executes(ctx -> {
            ServerPlayer p = ctx.getSource().getPlayerOrException();
            Time t = Time.now(p.level().getServer());
            say(ctx.getSource(), HebrewCalendar.of(t.today()).pretty() + " | "
                    + (t.shabbat() ? "Shabbat" : t.festival() ? "Festival" : "Weekday") + " | next: " + Journal.upcoming(t));
            return 1;
        }));

        LiteralArgumentBuilder<CommandSourceStack> level = Commands.literal("level");
        for (Difficulty df : Difficulty.values()) {
            level.then(Commands.literal(df.name().toLowerCase()).executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                if (!Config.get().allowPlayerSettings) { say(ctx.getSource(), "Settings are fixed by the server."); return 0; }
                PlayerData.of(p).difficulty = df;
                say(ctx.getSource(), "Observance difficulty: " + df);
                return 1;
            }));
        }
        root.then(level);

        LiteralArgumentBuilder<CommandSourceStack> kosher = Commands.literal("kosher");
        for (KosherMode km : KosherMode.values()) {
            kosher.then(Commands.literal(km.name().toLowerCase()).executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                if (!Config.get().allowPlayerSettings) { say(ctx.getSource(), "Settings are fixed by the server."); return 0; }
                PlayerData.of(p).kosher = km;
                say(ctx.getSource(), "Kosher mode: " + km);
                return 1;
            }));
        }
        root.then(kosher);

        // Operator tool: move the calendar so the next occurrence of an event starts tomorrow.
        LiteralArgumentBuilder<CommandSourceStack> jump = Commands.literal("jump")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        jump.then(Commands.literal("shabbat").executes(ctx -> jumpTo(ctx.getSource(), null)));
        for (HebrewCalendar.Holiday h : HebrewCalendar.Holiday.values()) {
            jump.then(Commands.literal(h.name().toLowerCase()).executes(ctx -> jumpTo(ctx.getSource(), h)));
        }
        root.then(jump);
        d.register(root);
    }

    private static int jumpTo(CommandSourceStack src, HebrewCalendar.Holiday h) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Time t = Time.now(p.level().getServer());
        boolean dia = Config.get().diaspora;
        for (int i = 2; i < 800; i++) {
            LocalDate day = t.civil().plusDays(i);
            boolean match = h == null ? HebrewCalendar.isShabbat(day)
                    : HebrewCalendar.holiday(day, dia) == h && HebrewCalendar.holiday(day.minusDays(1), dia) != h;
            if (match) {
                // civil date of the eve: the day before. Rest days start at sunset of that day.
                long shift = ChronoUnit.DAYS.between(t.civil(), day.minusDays(1));
                Config.get().dayOffset += (int) shift;
                Config.save();
                say(src, "Calendar moved. It is now the day before " + (h == null ? "Shabbat" : h.title)
                        + ". Use /time set 6000 if you like.");
                return 1;
            }
        }
        say(src, "No match found.");
        return 0;
    }

    private static void say(CommandSourceStack src, String msg) {
        src.sendSuccess(() -> Component.literal(msg), false);
    }
}
