package com.transmutationconvenient.branch.peandcabranch.network;

import com.transmutationconvenient.branch.peandcabranch.PEandCAbranch;
import com.transmutationconvenient.branch.peandcabranch.compat.CurioActions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/**
 * PEandCAbranch 的網路通道：沒有其他東西響應時，由 Curios 槽裡的大天使的懲戒接手。
 */
public final class NetworkHandler {

	private static final String PROTOCOL = "1";

	public static SimpleChannel CHANNEL;

	private NetworkHandler() {
	}

	public static void register() {
		if (CHANNEL != null) {
			return;
		}
		CHANNEL = NetworkRegistry.newSimpleChannel(
				new ResourceLocation(PEandCAbranch.MOD_ID, "main"),
				() -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
		CHANNEL.registerMessage(0, CurioActionPacket.class,
				CurioActionPacket::encode, CurioActionPacket::decode, CurioActionPacket::handle);
	}

	/** Curios 接手的三種輸入。 */
	public enum CurioAction {
		RIGHT_CLICK_ARROW,
		LEFT_CLICK_VOLLEY,
		TOGGLE_MODE
	}

	/** 客戶端 → 服務端：沒有其他東西響應時，由 Curios 槽裡的大天使的懲戒接手。 */
	public record CurioActionPacket(CurioAction action) {

		public void encode(FriendlyByteBuf buf) {
			buf.writeEnum(action);
		}

		public static CurioActionPacket decode(FriendlyByteBuf buf) {
			return new CurioActionPacket(buf.readEnum(CurioAction.class));
		}

		public void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context context = ctx.get();
			context.enqueueWork(() -> {
				ServerPlayer player = context.getSender();
				if (player == null) {
					return;
				}
				switch (action) {
					case RIGHT_CLICK_ARROW -> CurioActions.fireArchangel(player);
					case LEFT_CLICK_VOLLEY -> CurioActions.fireArchangelVolley(player);
					case TOGGLE_MODE -> CurioActions.toggleArchangel(player);
				}
			});
			context.setPacketHandled(true);
		}
	}
}
