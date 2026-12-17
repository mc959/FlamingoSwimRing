package mc959.flamingo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FlamingoSwimRing implements ModInitializer {
    public static final String MOD_ID = "flamingoswimring";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final FlamingoRingBlock FLAMINGO_RING_BLOCK = Registry.register(
            Registries.BLOCK, Identifier.of(MOD_ID, "flamingo_ring"),
            new FlamingoRingBlock(AbstractBlock.Settings.create().strength(0.2f).noCollision()
                    .nonOpaque().sounds(BlockSoundGroup.WOOL)));

    public static final Item FLAMINGO_RING_ITEM = Registry.register(
            Registries.ITEM, Identifier.of(MOD_ID, "flamingo_ring"),
            new BlockItem(FLAMINGO_RING_BLOCK, new Item.Settings()));

    public static final BlockEntityType<FlamingoRingBlockEntity> FLAMINGO_RING_ENTITY =
            Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(MOD_ID, "flamingo_ring"),
                    BlockEntityType.Builder.create(FlamingoRingBlockEntity::new, FLAMINGO_RING_BLOCK).build());

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(FLAMINGO_RING_ITEM));
        LOGGER.info("Flamingo Swim Ring initialized.");
    }
}