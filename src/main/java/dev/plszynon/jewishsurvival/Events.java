package dev.plszynon.jewishsurvival;

import dev.plszynon.jewishsurvival.item.ModContent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;

public final class Events {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Ticker::tick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer p = handler.getPlayer();
            PlayerData d = PlayerData.of(p);
            if (Config.get().giveJournalOnFirstJoin && !d.receivedJournal) {
                d.receivedJournal = true;
                Util.give(p, new ItemStack(ModContent.JOURNAL));
                Util.tell(p, "Right-click the journal or type /jewish to choose your level of observance.");
            }
            Util.award(p, "root");
        });

        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
                !(player instanceof ServerPlayer p && Rules.blocks(p, Restriction.MINING)));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                player instanceof ServerPlayer p && entity instanceof Animal && Rules.blocks(p, Restriction.HUNTING)
                        ? InteractionResult.FAIL : InteractionResult.PASS);

        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (!(player instanceof ServerPlayer p) || !(entity instanceof AbstractVillager)) return InteractionResult.PASS;
            ItemStack held = p.getItemInHand(hand);
            if (held.is(ModContent.HAMANTASCHEN)) {
                Time time = Time.now(p.level().getServer());
                if (time.holiday() == HebrewCalendar.Holiday.PURIM) {
                    held.consume(1, p);
                    PlayerData d = PlayerData.of(p);
                    d.done.add("gift:" + time.today());
                    if (d.once("giftpoints:" + time.today())) d.add(p, 5, "Gave mishloach manot");
                    if (d.done.contains("megillah:" + time.today())) {
                        Holidays.reward(p, "purim", "purim:" + time.today().getYear(), 10, "Celebrated Purim");
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return Rules.blocks(p, Restriction.TRADING) ? InteractionResult.FAIL : InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!(player instanceof ServerPlayer p) || p.isSpectator()) return InteractionResult.PASS;
            Block b = level.getBlockState(hit.getBlockPos()).getBlock();
            Restriction r = null;
            if (b instanceof CraftingTableBlock || b instanceof AnvilBlock || b == Blocks.SMITHING_TABLE
                    || b == Blocks.STONECUTTER || b == Blocks.LOOM) r = Restriction.CRAFTING;
            else if (b instanceof AbstractFurnaceBlock || b instanceof CampfireBlock) r = Restriction.SMELTING;
            else if (b instanceof LeverBlock || b instanceof ButtonBlock || b instanceof DiodeBlock) r = Restriction.REDSTONE;
            if (r != null && Rules.blocks(p, r)) return InteractionResult.FAIL;
            if (b instanceof CakeBlock && p.getItemInHand(hand).isEmpty() && p.canEat(false)) {
                ItemStack cake = new ItemStack(Items.CAKE);
                if (Food.refuse(p, cake)) return InteractionResult.FAIL;
                Food.eaten(p, cake);
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!(player instanceof ServerPlayer p) || p.isSpectator()) return InteractionResult.PASS;
            ItemStack s = p.getItemInHand(hand);
            if (s.has(DataComponents.CONSUMABLE)) {
                return Food.refuse(p, s) ? InteractionResult.FAIL : InteractionResult.PASS;
            }
            return restrictedUse(p, s) ? InteractionResult.FAIL : InteractionResult.PASS;
        });
    }

    /** Items whose use counts as work. Also checked when used on a block (see ItemStackMixin). */
    public static boolean restrictedUse(ServerPlayer p, ItemStack s) {
        Restriction r = null;
        if (s.getItem() instanceof HoeItem || s.is(Items.BONE_MEAL)) r = Restriction.FARMING;
        else if (s.is(Items.FLINT_AND_STEEL) || s.is(Items.FIRE_CHARGE)) r = Restriction.FIRE;
        else if (s.getItem() instanceof FishingRodItem) r = Restriction.FISHING;
        else if (s.is(Items.BUCKET) || s.is(Items.WATER_BUCKET) || s.is(Items.LAVA_BUCKET)) r = Restriction.BUILDING;
        boolean blocked = r != null && Rules.blocks(p, r);
        if (blocked) p.containerMenu.sendAllDataToRemote();
        return blocked;
    }
}
