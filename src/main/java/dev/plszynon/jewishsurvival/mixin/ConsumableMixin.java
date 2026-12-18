package dev.plszynon.jewishsurvival.mixin;

import dev.plszynon.jewishsurvival.Food;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Consumable.class)
public class ConsumableMixin {
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void jewishsurvival$eaten(Level level, LivingEntity entity, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        // Potions are medicine or drinks and are not tracked.
        if (entity instanceof ServerPlayer p && (stack.has(DataComponents.FOOD) || stack.is(Items.MILK_BUCKET))) {
            Food.eaten(p, stack);
        }
    }
}
