package mc959.flamingo;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class FlamingoRingItem extends Item {
    public FlamingoRingItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        if (player == null) return ActionResult.PASS;

        BlockPos clicked = context.getBlockPos();
        boolean water = world.getFluidState(clicked).getFluid() == Fluids.WATER;
        Vec3d hit = context.getHitPos();
        double y = water ? clicked.getY() + 0.12 : clicked.getY() + 1.02;
        double x = hit.x;
        double z = hit.z;

        if (!world.isClient) {
            FlamingoRingEntity ring = FlamingoSwimRing.FLAMINGO_RING_ENTITY.create(world);
            if (ring == null) return ActionResult.FAIL;
            ring.refreshPositionAndAngles(x, y, z, player.getYaw(), 0.0f);
            if (!world.isSpaceEmpty(ring)) return ActionResult.FAIL;
            world.spawnEntity(ring);
            player.startRiding(ring);
            if (!player.getAbilities().creativeMode) context.getStack().decrement(1);
        }
        return ActionResult.success(world.isClient);
    }
}
