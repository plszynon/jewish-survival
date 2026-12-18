package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ShofarItem extends Item {
    public ShofarItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        PlayerData d = PlayerData.of(p);
        if (t.shabbat() && !d.restrictions().isEmpty()) {
            Util.hint(p, "The shofar is not sounded on Shabbat.");
            return InteractionResult.FAIL;
        }
        level.playSound(null, p.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.5f, 1.0f);
        HebrewCalendar.Date date = HebrewCalendar.of(t.today());
        if (t.holiday() == HebrewCalendar.Holiday.ROSH_HASHANAH) {
            Holidays.reward(p, "rosh_hashanah", "shofar:" + date.year(), 6, "Heard the shofar");
        } else if (date.month() == HebrewCalendar.Month.ELUL && d.once("elul:" + t.today())) {
            d.add(p, 1, "Shofar in the month of Elul");
        }
        return InteractionResult.SUCCESS;
    }
}
