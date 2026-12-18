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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Light before sunset on Friday (or a festival eve); relight after Shabbat for Havdalah. */
public class ShabbatCandlesBlock extends Block {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 10, 11);

    public ShabbatCandlesBlock(BlockBehaviour.Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LIT); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos pos, CollisionContext c) { return SHAPE; }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.FLINT_AND_STEEL)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        if (state.getValue(LIT)) return InteractionResult.SUCCESS;
        if (Rules.blocks(p, Restriction.FIRE)) return InteractionResult.FAIL;
        level.setBlock(pos, state.setValue(LIT, true), 3);
        stack.hurtAndBreak(1, p, hand);
        Time t = Time.now(p.level().getServer());
        PlayerData d = PlayerData.of(p);
        boolean eve = !t.resting() && (HebrewCalendar.isShabbat(t.civil().plusDays(1))
                || HebrewCalendar.isFestivalRestDay(t.civil().plusDays(1), Config.get().diaspora));
        if (eve && t.timeOfDay() >= 6000 && t.timeOfDay() < 12000) {
            if (d.once("candles:" + t.civil())) d.add(p, 4, "Lit candles before the day of rest");
            Util.award(p, "shabbat_candles");
            Util.hint(p, "Shabbat shalom!");
        } else if (!t.resting() && HebrewCalendar.isShabbat(t.civil()) && t.isNight()) {
            if (d.once("havdalah:" + t.civil())) d.add(p, 3, "Marked Havdalah");
            Util.hint(p, "Shavua tov - a good week!");
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(LIT) && !level.isClientSide()) {
            level.setBlock(pos, state.setValue(LIT, false), 3);
        }
        return state.getValue(LIT) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
