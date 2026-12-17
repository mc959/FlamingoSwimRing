package mc959.flamingo;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.WorldAccess;

public class FlamingoRingBlock extends BlockWithEntity {
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    private static final MapCodec<FlamingoRingBlock> CODEC = createCodec(FlamingoRingBlock::new);
    private static final VoxelShape OUTLINE = VoxelShapes.cuboid(0.05, 0.0, 0.05, 0.95, 0.82, 0.95);

    // Four collision strips approximate the inflatable ring while preserving its open center.
    private static final VoxelShape COLLISION = VoxelShapes.union(
            VoxelShapes.cuboid(0.08, 0.08, 0.08, 0.92, 0.30, 0.30),
            VoxelShapes.cuboid(0.08, 0.08, 0.70, 0.92, 0.30, 0.92),
            VoxelShapes.cuboid(0.08, 0.08, 0.30, 0.30, 0.30, 0.70),
            VoxelShapes.cuboid(0.70, 0.08, 0.30, 0.92, 0.30, 0.70));

    public FlamingoRingBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<net.minecraft.block.Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        boolean water = context.getWorld().getFluidState(context.getBlockPos()).getFluid() == Fluids.WATER;
        return getDefaultState().with(WATERLOGGED, water);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
            WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos,
            net.minecraft.block.ShapeContext context) {
        return OUTLINE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos,
            net.minecraft.block.ShapeContext context) {
        return COLLISION;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FlamingoRingBlockEntity(pos, state);
    }
}
