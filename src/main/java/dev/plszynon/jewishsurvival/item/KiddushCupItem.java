package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class KiddushCupItem extends Item {
    public KiddushCupItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        if (!t.resting()) {
            Util.hint(p, "Kiddush is recited at the start of Shabbat and festivals.");
        } else {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
            PlayerData d = PlayerData.of(p);
            if (d.once("kiddush:" + t.today())) d.add(p, 3, "Made Kiddush");
        }
        return InteractionResult.SUCCESS;
    }
}
