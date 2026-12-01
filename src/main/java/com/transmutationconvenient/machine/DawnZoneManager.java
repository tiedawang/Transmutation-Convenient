package com.transmutationconvenient.machine;

import com.transmutationconvenient.TransmutationConvenientMod;
import com.transmutationconvenient.network.NetworkHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 黎明機器的生效區域。
 *
 * <p>機器座標由 {@link DawnZoneData} 存在世界存檔；這裡的快取只用來讓
 * 光照引擎的亮度查詢不必每次讀存檔。伺服器端在世界載入時從存檔填入，
 * 客戶端則由 {@link NetworkHandler.DawnZonesPacket} 同步。
 *
 * <p>半徑 1000 格是球形判定，不是方形；判定時不載入或掃描區塊。
 */
@Mod.EventBusSubscriber(modid = TransmutationConvenientMod.MOD_ID,
		bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DawnZoneManager {

	/** 以機器方塊為中心的球形半徑。 */
	public static final double RADIUS = 1000.0D;
	/** 天空效果在球形邊緣淡出的距離；只影響視覺，不影響光照判定。 */
	private static final double SKY_FADE_DISTANCE = 128.0D;
	private static final double RADIUS_SQUARED = RADIUS * RADIUS;

	private static final Map<Level, Set<BlockPos>> ZONES = new ConcurrentHashMap<>();
	private static final Map<ResourceLocation, Set<BlockPos>> CLIENT_ZONES = new ConcurrentHashMap<>();

	private DawnZoneManager() {
	}

	/** 某個方塊位置是否落在任何黎明機器的球形範圍內。 */
	public static boolean isInZone(Level level, BlockPos pos) {
		Set<BlockPos> zones = level.isClientSide()
				? CLIENT_ZONES.get(level.dimension().location())
				: zones(level);
		if (zones == null || zones.isEmpty()) {
			return false;
		}
		for (BlockPos center : zones) {
			double dx = center.getX() - pos.getX();
			double dy = center.getY() - pos.getY();
			double dz = center.getZ() - pos.getZ();
			if (dx * dx + dy * dy + dz * dz <= RADIUS_SQUARED) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 黎明天空的強度：球心為 1，接近半徑邊緣時線性淡出到 0。
	 * 只給客戶端天空顏色使用，不影響 {@link #isInZone} 的光照判定。
	 */
	public static float zoneIntensity(Level level, double x, double y, double z) {
		Set<BlockPos> zones = level.isClientSide()
				? CLIENT_ZONES.get(level.dimension().location())
				: zones(level);
		if (zones == null || zones.isEmpty()) {
			return 0.0F;
		}
		double best = 0.0D;
		for (BlockPos center : zones) {
			double dx = center.getX() + 0.5D - x;
			double dy = center.getY() + 0.5D - y;
			double dz = center.getZ() + 0.5D - z;
			double distanceSquared = dx * dx + dy * dy + dz * dz;
			if (distanceSquared > RADIUS_SQUARED) {
				continue;
			}
			double distance = Math.sqrt(distanceSquared);
			double intensity = (RADIUS - distance) / SKY_FADE_DISTANCE;
			if (intensity > best) {
				best = intensity;
				if (best >= 1.0D) {
					return 1.0F;
				}
			}
		}
		return (float) Math.max(0.0D, Math.min(1.0D, best));
	}

	/** 伺服器端加入一台機器；已存在就不重複廣播。 */
	public static void add(ServerLevel level, BlockPos pos) {
		Set<BlockPos> zones = zones(level);
		BlockPos immutable = pos.immutable();
		if (!zones.add(immutable)) {
			return;
		}
		DawnZoneData.get(level).add(immutable);
		NetworkHandler.broadcastDawnZones(level);
	}

	/** 伺服器端移除一台機器。 */
	public static void remove(ServerLevel level, BlockPos pos) {
		Set<BlockPos> zones = zones(level);
		if (!zones.remove(pos)) {
			return;
		}
		DawnZoneData.get(level).remove(pos);
		NetworkHandler.broadcastDawnZones(level);
	}

	/** 目前這個世界全部機器座標的快照。 */
	public static List<BlockPos> positions(ServerLevel level) {
		return new ArrayList<>(zones(level));
	}

	/**
	 * 客戶端收到同步封包：替換該維度的座標集合。
	 *
	 * @return 這次是否真的改變，以及新舊座標的聯集；客戶端據此重建受影響的區段。
	 *         回傳聯集而不是只回傳新增座標，是因為移除機器時也要把原本被照亮的地方
	 *         重建回正常亮度。
	 */
	public static ClientZoneChange applyClientZones(ResourceLocation dimension, List<BlockPos> positions) {
		Set<BlockPos> zones = ConcurrentHashMap.newKeySet();
		for (BlockPos pos : positions) {
			zones.add(pos.immutable());
		}
		Set<BlockPos> previous = CLIENT_ZONES.put(dimension, zones);
		if (previous == null) {
			return new ClientZoneChange(!zones.isEmpty(), List.copyOf(zones));
		}
		if (previous.equals(zones)) {
			return new ClientZoneChange(false, List.of());
		}
		Set<BlockPos> affected = new HashSet<>(previous);
		affected.addAll(zones);
		return new ClientZoneChange(true, List.copyOf(affected));
	}

	/** 客戶端座標集合的變更結果。 */
	public record ClientZoneChange(boolean changed, List<BlockPos> affectedCenters) {
	}

	/** 客戶端離線時清掉快取，避免把上一個存檔的座標帶進新世界。 */
	public static void clearClientZones() {
		CLIENT_ZONES.clear();
	}

	/** 玩家登入或換維度時，把該維度的機器座標送給客戶端。 */
	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			NetworkHandler.sendDawnZones(player);
		}
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			NetworkHandler.sendDawnZones(player);
		}
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			NetworkHandler.sendDawnZones(player);
		}
	}

	@SubscribeEvent
	public static void onLevelLoad(LevelEvent.Load event) {
		if (event.getLevel() instanceof ServerLevel serverLevel) {
			Set<BlockPos> zones = zones(serverLevel);
			zones.addAll(DawnZoneData.get(serverLevel).positions());
		}
	}

	@SubscribeEvent
	public static void onLevelUnload(LevelEvent.Unload event) {
		if (event.getLevel() instanceof Level level) {
			ZONES.remove(level);
		}
	}

	private static Set<BlockPos> zones(Level level) {
		return ZONES.computeIfAbsent(level, key -> ConcurrentHashMap.newKeySet());
	}
}
