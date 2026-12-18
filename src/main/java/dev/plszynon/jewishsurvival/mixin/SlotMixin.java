package dev.plszynon.jewishsurvival.mixin;

import dev.plszynon.jewishsurvival.Restriction;
import dev.plszynon.jewishsurvival.Rules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public class SlotMixin {
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void jewishsurvival$restDay(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!(player instanceof ServerPlayer p)) return;
        Object self = this;
        if (self instanceof ResultSlot && Rules.blocks(p, Restriction.CRAFTING)
                || self instanceof FurnaceResultSlot && Rules.blocks(p, Restriction.SMELTING)) {
            cir.setReturnValue(false);
        }
    }
}
