package com.transmutationconvenient.registry;

import com.transmutationconvenient.branch.tcaddbranch.TCaddbranch;
import com.transmutationconvenient.bucket.BlackHoleBucketItem;
import com.transmutationconvenient.item.PotentPhilosophersStoneItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 物品與創造模式物品欄註冊。 */
public final class ModItems {

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(ForgeRegistries.ITEMS, TCaddbranch.CONTENT_NAMESPACE);

	public static final DeferredRegister<CreativeModeTab> TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TCaddbranch.CONTENT_NAMESPACE);

	public static final RegistryObject<Item> DAWN_MACHINE =
			ITEMS.register("dawn_machine",
					() -> new BlockItem(ModBlocks.DAWN_MACHINE.get(), new Item.Properties()));

	public static final RegistryObject<Item> BLACK_HOLE_BUCKET =
			ITEMS.register("black_hole_bucket",
					() -> new BlackHoleBucketItem(new Item.Properties().stacksTo(1)));

	public static final RegistryObject<Item> POTENT_PHILOSOPHERS_STONE =
			ITEMS.register("potent_philosophers_stone",
					() -> new PotentPhilosophersStoneItem(
							new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

	/** 連擊石：Curios 吊墜／護符，或放在手部／快捷欄時讓攻擊附加遠古詛咒。 */
	public static final RegistryObject<Item> ONE_SEVEN_STONE =
			ITEMS.register("one_seven_stone",
					() -> new Item(new Item.Properties().stacksTo(1)));

	/**
	 * 創造模式物品欄的顯示順序。前兩項只在 ProjectE 存在時才會註冊，所以用註冊名
	 * 動態查詢；缺少時直接略過，不在這裡引用 ProjectE 專屬的 RegistryObject。
	 */
	private static final String[] TAB_ORDER = {
			"emc_pipe",
			"auto_vending_machine",
			"dawn_machine",
			"black_hole_bucket",
			"potent_philosophers_stone",
			"one_seven_stone"
	};

	/** 本模組專屬創造模式物品欄「便捷轉化」。 */
	public static final RegistryObject<CreativeModeTab> TAB = TABS.register(
			"transmutationconvenient",
			() -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.transmutationconvenient"))
					.icon(ModItems::tabIcon)
					.displayItems((params, output) -> {
						for (String path : TAB_ORDER) {
							Item item = tabItem(path);
							if (item != null) {
								output.accept(item);
							}
						}
					})
					.build());

	/** 有 EMC 管道時用它當圖示；沒有 ProjectE 時退回黎明機器。 */
	private static ItemStack tabIcon() {
		Item pipe = tabItem("emc_pipe");
		Item icon = pipe != null ? pipe : DAWN_MACHINE.get();
		return icon == null ? ItemStack.EMPTY : new ItemStack(icon);
	}

	/**
	 * 依註冊名取得頁籤物品；缺少時回傳 null。
	 *
	 * <p>Forge 的 {@code ITEMS.getValue} 對不存在的登錄名會回傳 {@code Items.AIR}
	 * （預設值）而不是 null。AIR 的 ItemStack 數量是 0，直接交給
	 * {@code output.accept} 會觸發 Forge 的「The stack count must be 1」檢查，
	 * 在沒有 ProjectE、emc_pipe 未註冊時打開創造模式物品欄就會崩潰。
	 */
	private static Item tabItem(String path) {
		Item item = ForgeRegistries.ITEMS.getValue(
				new ResourceLocation(TCaddbranch.CONTENT_NAMESPACE, path));
		return item == null || item == Items.AIR ? null : item;
	}

	private ModItems() {
	}

	public static void register(IEventBus modEventBus) {
		ITEMS.register(modEventBus);
		TABS.register(modEventBus);
	}
}
