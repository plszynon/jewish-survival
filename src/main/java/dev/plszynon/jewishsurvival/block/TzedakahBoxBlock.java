package dev.plszynon.jewishsurvival.block;

import dev.plszynon.jewishsurvival.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Charity box. Money is not handled on Shabbat, so giving waits until it ends. */
public class TzedakahBoxBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 12, 13);

    public TzedakahBoxBlock(BlockBehaviour.Properties p) { super(p); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos pos, CollisionContext c) { return SHAPE; }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        int value = stack.is(Items.EMERALD) ? 3 : stack.is(Items.GOLD_INGOT) ? 2 : stack.is(Items.IRON_INGOT) ? 1 : 0;
        if (value == 0) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        PlayerData d = PlayerData.of(p);
        if (t.shabbat() && !d.restrictions().isEmpty()) {
            Util.hint(p, "Money is not handled on Shabbat. Come back after it ends.");
            return InteractionResult.FAIL;
        }
        stack.shrink(1);
        int points = t.yomKippur() ? value * 2 : value;
        d.add(p, points, "Gave tzedakah");
        Util.award(p, "tzedakah");
        Util.chime(p);
        return InteractionResult.SUCCESS;
    }
}
