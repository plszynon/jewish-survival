package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A friendly game of dreidel. Gimel wins a little gelt (gold nugget). */
public class DreidelItem extends Item {
    public DreidelItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        int roll = p.getRandom().nextInt(4);
        String[] names = {"Nun - nothing happens", "Gimel - you win gelt!", "Hey - half is yours", "Shin - put one in"};
        Util.hint(p, "The dreidel lands: " + names[roll]);
        if (roll == 1) Util.give(p, new ItemStack(Items.GOLD_NUGGET));
        Time t = Time.now(p.level().getServer());
        if (t.holiday() == HebrewCalendar.Holiday.HANUKKAH) {
            PlayerData d = PlayerData.of(p);
            if (d.once("dreidel:" + t.today())) d.add(p, 2, "Played dreidel on Hanukkah");
        }
        return InteractionResult.SUCCESS;
    }
}
