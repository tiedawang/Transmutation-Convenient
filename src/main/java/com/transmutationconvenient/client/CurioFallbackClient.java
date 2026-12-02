package com.transmutationconvenient.client;

import com.transmutationconvenient.TransmutationConvenientMod;
import com.transmutationconvenient.compat.CurioActions;
import com.transmutationconvenient.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 大天使的懲戒的「沒有其他東西響應時才接手」邏輯。
 *
 * <p>只追蹤一次右鍵／左鍵處理過程中，原版或其他模組有沒有實際回應：
 * 方塊、實體、手持物品的互動只要回傳非 PASS，或任何互動事件被取消，
 * 就視為有人回應，不再補發 Curio 箭。這裡不看是否對著空氣，也不看手上
 * 是否拿著物品。
 */
@Mod.EventBusSubscriber(modid = TransmutationConvenientMod.MOD_ID, value = Dist.CLIENT,
		bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CurioFallbackClient {

	private static final CurioFallbackState STATE = new CurioFallbackState();

	private CurioFallbackClient() {
	}

	public static void beginRightClick() {
		STATE.beginRightClick();
	}

	public static void cancelRightClick() {
		STATE.cancelRightClick();
	}

	public static void markRightClickResponse() {
		STATE.markRightClickResponse();
	}

	public static void endRightClick() {
		if (STATE.endRightClick()) {
			send(NetworkHandler.CurioAction.RIGHT_CLICK_ARROW);
		}
	}

	public static void beginLeftClick() {
		STATE.beginLeftClick();
	}

	public static void cancelLeftClick() {
		STATE.cancelLeftClick();
	}

	public static void markLeftClickResponse() {
		STATE.markLeftClickResponse();
	}

	public static void endLeftClick() {
		if (STATE.endLeftClick()) {
			send(NetworkHandler.CurioAction.LEFT_CLICK_VOLLEY);
		}
	}

	/** 其他模組取消左鍵／右鍵的 key mapping 時，代表它已經接手。 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
		if (!event.isCanceled()) {
			return;
		}
		if (event.isAttack()) {
			markLeftClickResponse();
		} else if (event.isUseItem()) {
			markRightClickResponse();
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.isCanceled()) {
			markRightClickResponse();
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
		if (event.isCanceled()) {
			markRightClickResponse();
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (event.isCanceled()) {
			markRightClickResponse();
		}
	}

	private static void send(NetworkHandler.CurioAction action) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.screen != null || minecraft.player.isSpectator()) {
			return;
		}
		if (!CurioActions.hasArchangel(minecraft.player)) {
			return;
		}
		NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.CurioActionPacket(action));
	}
}
