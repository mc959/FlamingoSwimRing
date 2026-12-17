package mc959.flamingo;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class FlamingoRingBlockEntity extends BlockEntity {
    public FlamingoRingBlockEntity(BlockPos pos, BlockState state) {
        super(FlamingoSwimRing.FLAMINGO_RING_ENTITY, pos, state);
    }
}
