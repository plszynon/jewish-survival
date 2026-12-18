package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.Net;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class JournalItem extends Item {
    public JournalItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) Net.openJournal(sp);
        return InteractionResult.SUCCESS;
    }
}
