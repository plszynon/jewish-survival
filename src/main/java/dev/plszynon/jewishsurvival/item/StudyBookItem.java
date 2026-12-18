package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Study is always welcome, including on Shabbat. */
public class StudyBookItem extends Item {
    public StudyBookItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        PlayerData d = PlayerData.of(p);
        if (d.once("study:" + t.today())) d.add(p, 1, "Learned today");
        Util.hint(p, "You study quietly.");
        if (t.holiday() == HebrewCalendar.Holiday.SHAVUOT) {
            Holidays.reward(p, "shavuot", "torah:" + t.today(), 8, "Studied on Shavuot");
        }
        return InteractionResult.SUCCESS;
    }
}
