package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class MegillahItem extends Item {
    public MegillahItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        PlayerData d = PlayerData.of(p);
        if (t.holiday() != HebrewCalendar.Holiday.PURIM) {
            Util.hint(p, "The Megillah is read on Purim.");
        } else {
            if (d.once("megillahpoints:" + t.today())) d.add(p, 4, "Heard the Megillah");
            d.done.add("megillah:" + t.today());
            Util.hint(p, "You read the Megillah. Now share hamantaschen with a villager.");
            if (d.done.contains("gift:" + t.today())) {
                Holidays.reward(p, "purim", "purim:" + t.today().getYear(), 10, "Celebrated Purim");
            }
        }
        return InteractionResult.SUCCESS;
    }
}
