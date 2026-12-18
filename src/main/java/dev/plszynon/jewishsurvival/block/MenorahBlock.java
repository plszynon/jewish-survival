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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hanukkah menorah. Light with flint and steel; the number of lights equals the night. */
public class MenorahBlock extends Block {
    public static final IntegerProperty NIGHTS = IntegerProperty.create("nights", 0, 8);
    private static final VoxelShape SHAPE = Block.box(1, 0, 5, 15, 12, 11);

    public MenorahBlock(BlockBehaviour.Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(NIGHTS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(NIGHTS); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos pos, CollisionContext c) { return SHAPE; }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.FLINT_AND_STEEL)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Time t = Time.now(p.level().getServer());
        int night;
        if (t.timeOfDay() >= 12000) night = HebrewCalendar.hanukkahNight(t.today());
        else if (HebrewCalendar.isShabbat(t.civil().plusDays(1)) && t.timeOfDay() >= 6000)
            night = HebrewCalendar.hanukkahNight(t.civil().plusDays(1)); // Friday before sunset
        else night = 0;
        if (night == 0) {
            Util.hint(p, t.holiday() == HebrewCalendar.Holiday.HANUKKAH
                    ? "Light the menorah after sunset." : "It is not Hanukkah.");
            return InteractionResult.FAIL;
        }
        if (Rules.blocks(p, Restriction.FIRE)) return InteractionResult.FAIL;
        level.setBlock(pos, state.setValue(NIGHTS, night), 3);
        stack.hurtAndBreak(1, p, hand);
        PlayerData d = PlayerData.of(p);
        int year = HebrewCalendar.of(t.today()).year();
        if (d.once("menorah:" + year + ":" + night)) {
            d.add(p, 4, "Lit the menorah, night " + night);
            d.hanukkahNights |= 1 << (night - 1);
            Util.chime(p);
        }
        if (d.hanukkahNights == 255) Util.award(p, "hanukkah");
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(NIGHTS) == 0) return InteractionResult.PASS;
        if (!level.isClientSide()) level.setBlock(pos, state.setValue(NIGHTS, 0), 3);
        return InteractionResult.SUCCESS;
    }
}
