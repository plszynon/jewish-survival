package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.Food;
import dev.plszynon.jewishsurvival.Util;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Hold the lens in one hand and a food in the other, then use it. */
public class InspectionLensItem extends Item {
    public InspectionLensItem(Properties p) { super(p); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) {
            ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (other.isEmpty()) {
                Util.hint(sp, "Hold a food in your other hand to inspect it.");
            } else {
                String problem = Food.problem(sp, other);
                Util.hint(sp, other.getHoverName().getString() + ": " + Food.describe(other)
                        + (problem == null ? "" : " - " + problem));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
