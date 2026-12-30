package com.transmutationconvenient.registry;

import com.transmutationconvenient.branch.tcaddbranch.TCaddbranch;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 只在 ProjectE 存在時註冊的方塊物品。 */
public final class ProjectEItems {

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(ForgeRegistries.ITEMS, TCaddbranch.CONTENT_NAMESPACE);

	public static final RegistryObject<Item> EMC_PIPE =
			ITEMS.register("emc_pipe", () -> new BlockItem(ProjectEBlocks.EMC_PIPE.get(), new Item.Properties()));

	public static final RegistryObject<Item> AUTO_VENDING_MACHINE =
			ITEMS.register("auto_vending_machine",
					() -> new BlockItem(ProjectEBlocks.AUTO_VENDING_MACHINE.get(), new Item.Properties()));

	private ProjectEItems() {
	}

	public static void register(IEventBus modEventBus) {
		ITEMS.register(modEventBus);
	}
}
