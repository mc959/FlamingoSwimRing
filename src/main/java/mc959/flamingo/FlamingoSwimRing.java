package mc959.flamingo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FlamingoSwimRing implements ModInitializer {
    public static final String MOD_ID = "flamingoswimring";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final EntityType<FlamingoRingEntity> FLAMINGO_RING_ENTITY = Registry.register(
            Registries.ENTITY_TYPE, Identifier.of(MOD_ID, "flamingo_ring"),
            EntityType.Builder.create(FlamingoRingEntity::new, SpawnGroup.MISC)
                    .dimensions(2.0f, 0.72f)
                    .maxTrackingRange(10)
                    .trackingTickInterval(2)
                    .build("flamingo_ring"));

    public static final Item FLAMINGO_RING_ITEM = Registry.register(
            Registries.ITEM, Identifier.of(MOD_ID, "flamingo_ring"),
            new FlamingoRingItem(new Item.Settings().maxCount(1)));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(FLAMINGO_RING_ITEM));
        LOGGER.info("Flamingo Swim Ring vehicle initialized.");
    }
}
