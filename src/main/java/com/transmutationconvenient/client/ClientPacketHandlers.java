package com.transmutationconvenient.client;

import com.transmutationconvenient.bucket.BlackHoleBucketMenu;
import com.transmutationconvenient.machine.DawnZoneManager;
import com.transmutationconvenient.projecte.ProjectESimplificationClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

/** 客戶端封包處理（只會在客戶端載入）。 */
public final class ClientPacketHandlers {

	private ClientPacketHandlers() {
	}

	public static void applyBucketData(int containerId, long[] counts, List<FluidStack> fluids) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player != null && minecraft.player.containerMenu instanceof BlackHoleBucketMenu menu) {
			menu.applyClientData(containerId, counts, fluids);
		}
	}

	/** 連擊石命中玩家：開始客戶端僵直鎖定。 */
	public static void applyStun(int ticks, float yaw, float pitch) {
		StunClientState.begin(ticks, yaw, pitch);
	}

	public static void applyProjectESimplification(boolean simplified) {
		ProjectESimplificationClientState.setEnabled(simplified);
		ClientCreativeTabs.rebuild();
	}

	/** 伺服器同步目前維度的黎明機器座標；座標真的變了才重建受影響的區段。 */
	public static void applyDawnZones(ResourceLocation dimension, List<BlockPos> positions) {
		DawnZoneManager.ClientZoneChange change = DawnZoneManager.applyClientZones(dimension, positions);
		if (change.changed()) {
			DawnZoneClientRemesh.request(dimension, change.affectedCenters());
		}
	}
}
