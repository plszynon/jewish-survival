package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class LulavItem extends Item {
    public LulavItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        if (t.holiday() != HebrewCalendar.Holiday.SUKKOT) {
            Util.hint(p, "The lulav and etrog are taken up during Sukkot.");
        } else if (t.shabbat()) {
            Util.hint(p, "The lulav is not shaken on Shabbat.");
        } else {
            Holidays.reward(p, "sukkot", "lulav:" + t.today(), 4, "Shook the lulav and etrog");
        }
        return InteractionResult.SUCCESS;
    }
}
