package com.transmutationconvenient.branch.peandcabranch.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.transmutationconvenient.branch.peandcabranch.compat.CurioActions;
import com.transmutationconvenient.branch.peandcabranch.network.NetworkHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.lwjgl.glfw.GLFW;

/**
 * 大天使的懲戒的輸入回退與 G 鍵切換邏輯。
 *
 * <p>只追蹤一次右鍵／左鍵處理過程中，原版或其他模組有沒有實際回應：
 * 方塊、實體、手持物品的互動只要回傳非 PASS，或任何互動事件被取消，
 * 就視為有人回應，不再補發 Curio 箭。這裡不看是否對著空氣，也不看手上
 * 是否拿著物品。
 *
 * <p>G 鍵由飾品接手；若主手或副手拿著 ProjectE 的模式切換物品，
 * 伺服器端會讓手持物品優先，避免同一次 G 同時切換兩個模式。
 */
public final class CurioFallbackClient {

	/** 切換 Curios 槽裡大天使的懲戒的模式；手持 ProjectE 模式物品時由伺服器讓手持物品優先。 */
	public static final KeyMapping CURIO_MODE = new KeyMapping(
			"key.transmutationconvenient.curio_mode",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_G,
			"key.categories.transmutationconvenient");

	private static final CurioFallbackState STATE = new CurioFallbackState();

	private CurioFallbackClient() {
	}

	/** 由 Branch 入口在客戶端呼叫一次。 */
	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CurioFallbackClient::onInteractionKey);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CurioFallbackClient::onRightClickBlock);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CurioFallbackClient::onEntityInteract);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CurioFallbackClient::onRightClickItem);
		MinecraftForge.EVENT_BUS.addListener(CurioFallbackClient::onClientTick);
	}

	public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(CURIO_MODE);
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

	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.START) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		while (CURIO_MODE.consumeClick()) {
			if (minecraft.screen != null || minecraft.player == null || minecraft.player.isSpectator()) {
				continue;
			}
			// 其他模組可能也綁在 G；由伺服器端判斷手持物品是否優先。
			if (NetworkHandler.CHANNEL == null) {
				continue;
			}
			NetworkHandler.CHANNEL.sendToServer(
					new NetworkHandler.CurioActionPacket(NetworkHandler.CurioAction.TOGGLE_MODE));
		}
	}

	/** 其他模組取消左鍵／右鍵的 key mapping 時，代表它已經接手。 */
	private static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
		if (!event.isCanceled()) {
			return;
		}
		if (event.isAttack()) {
			markLeftClickResponse();
		} else if (event.isUseItem()) {
			markRightClickResponse();
		}
	}

	private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.isCanceled()) {
			markRightClickResponse();
		}
	}

	private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
		if (event.isCanceled()) {
			markRightClickResponse();
		}
	}

	private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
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
		if (NetworkHandler.CHANNEL == null) {
			return;
		}
		NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.CurioActionPacket(action));
	}
}
