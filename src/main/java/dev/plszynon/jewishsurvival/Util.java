package dev.plszynon.jewishsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public final class Util {
    public static void tell(ServerPlayer p, String msg) {
        p.sendSystemMessage(Component.literal("[Jewish Survival] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(msg).withStyle(ChatFormatting.WHITE)));
    }

    public static void hint(ServerPlayer p, String msg) {
        p.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.YELLOW), true);
    }

    public static void chime(ServerPlayer p) {
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 0.8f);
    }

    public static void award(ServerPlayer p, String name) {
        AdvancementHolder a = p.level().getServer().getAdvancements().get(JewishSurvival.id(name));
        if (a != null) p.getAdvancements().award(a, "done");
    }

    public static void give(ServerPlayer p, ItemStack stack) {
        p.getInventory().placeItemBackInInventory(stack);
    }
}
