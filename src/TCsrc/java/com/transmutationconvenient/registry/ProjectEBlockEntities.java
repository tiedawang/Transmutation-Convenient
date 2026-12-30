package com.transmutationconvenient.registry;

import com.transmutationconvenient.branch.tcaddbranch.TCaddbranch;
import com.transmutationconvenient.machine.AutoVendingMachineBlockEntity;
import com.transmutationconvenient.pipe.EmcPipeBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 只在 ProjectE 存在時註冊的方塊實體類型。 */
public final class ProjectEBlockEntities {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TCaddbranch.CONTENT_NAMESPACE);

	public static final RegistryObject<BlockEntityType<EmcPipeBlockEntity>> EMC_PIPE =
			BLOCK_ENTITIES.register("emc_pipe",
					() -> BlockEntityType.Builder.of(EmcPipeBlockEntity::new,
							ProjectEBlocks.EMC_PIPE.get()).build(null));

	public static final RegistryObject<BlockEntityType<AutoVendingMachineBlockEntity>> AUTO_VENDING_MACHINE =
			BLOCK_ENTITIES.register("auto_vending_machine",
					() -> BlockEntityType.Builder.of(AutoVendingMachineBlockEntity::new,
							ProjectEBlocks.AUTO_VENDING_MACHINE.get()).build(null));

	private ProjectEBlockEntities() {
	}

	public static void register(IEventBus modEventBus) {
		BLOCK_ENTITIES.register(modEventBus);
	}
}
