package mc959.flamingo;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class FlamingoRingEntity extends BoatEntity {
    public FlamingoRingEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
        setVariant(Type.OAK);
    }

    @Override
    public Item asItem() {
        return FlamingoSwimRing.FLAMINGO_RING_ITEM;
    }

    @Override
    protected float getPassengerHorizontalOffset() {
        return 0.0f;
    }
}
