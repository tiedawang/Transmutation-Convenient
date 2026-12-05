package com.transmutationconvenient.branch.peandcbranch.network;

import com.transmutationconvenient.branch.peandcbranch.PEandCbranch;
import com.transmutationconvenient.branch.peandcbranch.client.PEandCbranchClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/**
 * PEandCbranch 自己的網路通道。
 *
 * <p>Branch 是獨立的 Forge 模組，不能沿用 Root 或其他 Branch 的通道；這裡只處理
 * 「ProjectE 精簡狀態」這一個伺服器 → 客戶端封包。
 */
public final class PEandCbranchNetwork {

	private static final String PROTOCOL = "1";

	private static SimpleChannel channel;

	private PEandCbranchNetwork() {
	}

	public static void register() {
		if (channel != null) {
			return;
		}
		channel = NetworkRegistry.newSimpleChannel(
				new ResourceLocation(PEandCbranch.MOD_ID, "main"),
				() -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
		channel.registerMessage(0, SimplificationPacket.class,
				SimplificationPacket::encode, SimplificationPacket::decode,
				SimplificationPacket::handle);
	}

	/** 伺服器 → 客戶端：同步 ProjectE 精簡狀態，讓客戶端重建創造標籤。 */
	public static void sendSimplification(ServerPlayer player, boolean simplified) {
		if (channel == null) {
			return;
		}
		channel.send(PacketDistributor.PLAYER.with(() -> player),
				new SimplificationPacket(simplified));
	}

	public record SimplificationPacket(boolean simplified) {

		public void encode(FriendlyByteBuf buf) {
			buf.writeBoolean(simplified);
		}

		public static SimplificationPacket decode(FriendlyByteBuf buf) {
			return new SimplificationPacket(buf.readBoolean());
		}

		public void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context context = ctx.get();
			context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> PEandCbranchClient.applySimplification(simplified)));
			context.setPacketHandled(true);
		}
	}
}
