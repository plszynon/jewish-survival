package dev.plszynon.jewishsurvival.client;

import dev.plszynon.jewishsurvival.Food;
import dev.plszynon.jewishsurvival.Net;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

public class JewishSurvivalClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Net.JournalPayload.TYPE, (payload, context) -> {
            Minecraft mc = context.client();
            if (mc.screen instanceof JournalScreen screen) screen.update(payload.json());
            else mc.setScreen(new JournalScreen(payload.json()));
        });

        ItemTooltipCallback.EVENT.register((stack, ctx, type, lines) -> {
            if (stack.has(DataComponents.FOOD) || stack.is(Food.MEAT) || stack.is(Food.DAIRY)) {
                boolean bad = stack.is(Food.NOT_KOSHER);
                lines.add(Component.literal(Food.describe(stack)).withStyle(bad ? ChatFormatting.RED : ChatFormatting.GRAY));
            }
        });
    }
}
