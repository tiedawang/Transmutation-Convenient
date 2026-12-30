package com.transmutationconvenient.registry;

import com.transmutationconvenient.branch.tcaddbranch.TCaddbranch;
import com.transmutationconvenient.machine.DawnMachineBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 方塊註冊。 */
public final class ModBlocks {

	public static final DeferredRegister<Block> BLOCKS =
			DeferredRegister.create(ForgeRegistries.BLOCKS, TCaddbranch.CONTENT_NAMESPACE);

	/** 黎明機器：方塊本身發光 15，並在 1000 格球形範圍內把方塊光與天空光都固定為 15。 */
	public static final RegistryObject<Block> DAWN_MACHINE = BLOCKS.register(
			"dawn_machine",
			() -> new DawnMachineBlock(BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_ORANGE)
					.strength(3.5F)
					.lightLevel(state -> 15)
					.sound(SoundType.GLASS)));

	private ModBlocks() {
	}

	public static void register(IEventBus modEventBus) {
		BLOCKS.register(modEventBus);
	}
}
