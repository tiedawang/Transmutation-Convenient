package com.transmutationconvenient.client;

import com.transmutationconvenient.TransmutationConvenientMod;
import com.transmutationconvenient.machine.DawnZoneManager;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * 黎明機器座標變更後，重建玩家周圍已載入的區段。
 *
 * <p>原版與 Embeddium 的區塊網格都會在編譯時把光照烘進頂點；只改
 * {@code LightEngine} 的查詢值不會讓已編譯的網格變亮。這裡在座標封包真的
 * 改變快取後，對玩家附近每個非空氣區段呼叫 {@link net.minecraft.client.renderer.LevelRenderer#setSectionDirty(int, int, int)}：
 * <ul>
 *   <li>Embeddium 會把這個呼叫轉成 {@code RenderSectionManager.scheduleRebuild}，
 *       只重建該區段，不會像 {@code allChanged()} 那樣重建整個渲染器；</li>
 *   <li>原版則會把對應的 {@code RenderChunk} 標成 dirty，由原版區塊編譯流程重建。</li>
 * </ul>
 *
 * <p>區段座標會依與相機的距離排序，並分幀標記，避免一次標記數万個區段造成
 * 單幀卡頓。標記完成後，重建工作由原版／Embeddium 的區塊編譯器接手。
 */
@Mod.EventBusSubscriber(modid = TransmutationConvenientMod.MOD_ID, value = Dist.CLIENT,
		bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DawnZoneClientRemesh {

	/** 每客戶端刻最多標記多少個區段。 */
	private static final int SECTIONS_PER_TICK = 4096;

	private static boolean pending;
	private static ResourceLocation dimension;
	private static List<BlockPos> centers;
	private static LongArrayList sections;
	private static int cursor;

	private DawnZoneClientRemesh() {
	}

	/** 收到座標變更；affectedCenters 是新舊機器座標的聯集，移除時也能判斷要重建哪裡。 */
	public static void request(ResourceLocation dimension, List<BlockPos> affectedCenters) {
		DawnZoneClientRemesh.dimension = dimension;
		DawnZoneClientRemesh.centers = List.copyOf(affectedCenters);
		DawnZoneClientRemesh.sections = null;
		DawnZoneClientRemesh.cursor = 0;
		DawnZoneClientRemesh.pending = true;
	}

	/** 離線時清掉未完成的工作。 */
	public static void clear() {
		pending = false;
		dimension = null;
		centers = null;
		sections = null;
		cursor = 0;
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !pending) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			clear();
			return;
		}
		if (dimension != null && !dimension.equals(level.dimension().location())) {
			clear();
			return;
		}
		if (sections == null) {
			sections = buildQueue(minecraft, level);
			cursor = 0;
			if (sections.isEmpty()) {
				clear();
				return;
			}
		}

		int end = Math.min(sections.size(), cursor + SECTIONS_PER_TICK);
		while (cursor < end) {
			long section = sections.getLong(cursor++);
			minecraft.levelRenderer.setSectionDirty(
					SectionPos.x(section), SectionPos.y(section), SectionPos.z(section));
		}
		if (cursor >= sections.size()) {
			clear();
		}
	}

	private static LongArrayList buildQueue(Minecraft minecraft, ClientLevel level) {
		LongArrayList queue = new LongArrayList();
		BlockPos cameraPos = minecraft.gameRenderer.getMainCamera().getBlockPosition();
		if (cameraPos == null) {
			return queue;
		}
		int renderDistance = Math.max(2, minecraft.options.getEffectiveRenderDistance());
		double reach = renderDistance * 16.0D + 32.0D;
		if (!isAnyCenterNear(centers, cameraPos, reach)) {
			return queue;
		}

		int centerChunkX = SectionPos.blockToSectionCoord(cameraPos.getX());
		int centerChunkZ = SectionPos.blockToSectionCoord(cameraPos.getZ());
		for (int chunkX = centerChunkX - renderDistance; chunkX <= centerChunkX + renderDistance; chunkX++) {
			for (int chunkZ = centerChunkZ - renderDistance; chunkZ <= centerChunkZ + renderDistance; chunkZ++) {
				ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
				if (!(chunk instanceof LevelChunk levelChunk)) {
					continue;
				}
				LevelChunkSection[] sections = levelChunk.getSections();
				for (int index = 0; index < sections.length; index++) {
					if (sections[index].hasOnlyAir()) {
						continue;
					}
					int sectionY = level.getSectionYFromSectionIndex(index);
					queue.add(SectionPos.asLong(chunkX, sectionY, chunkZ));
				}
			}
		}
		queue.sort((first, second) -> Double.compare(
				sectionDistanceSquared(first, cameraPos),
				sectionDistanceSquared(second, cameraPos)));
		return queue;
	}

	/**
	 * 判斷相機周圍的方塊是否可能被任何一台機器的球照到。
	 *
	 * <p>機器可能已經被移除（新座標集合是空的），所以用封包帶來的「新舊聯集」，
	 * 而不是目前的光照快取。
	 */
	private static boolean isAnyCenterNear(List<BlockPos> centers, BlockPos cameraPos, double reach) {
		if (centers == null || centers.isEmpty()) {
			return false;
		}
		double limit = DawnZoneManager.RADIUS + reach;
		double limitSquared = limit * limit;
		for (BlockPos center : centers) {
			double dx = center.getX() - cameraPos.getX();
			double dy = center.getY() - cameraPos.getY();
			double dz = center.getZ() - cameraPos.getZ();
			if (dx * dx + dy * dy + dz * dz <= limitSquared) {
				return true;
			}
		}
		return false;
	}

	private static double sectionDistanceSquared(long section, BlockPos cameraPos) {
		double x = (SectionPos.x(section) << 4) + 8.0D;
		double y = (SectionPos.y(section) << 4) + 8.0D;
		double z = (SectionPos.z(section) << 4) + 8.0D;
		double dx = x - cameraPos.getX();
		double dy = y - cameraPos.getY();
		double dz = z - cameraPos.getZ();
		return dx * dx + dy * dy + dz * dz;
	}
}
