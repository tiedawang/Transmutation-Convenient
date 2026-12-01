package com.transmutationconvenient.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 黎明機器的座標存檔。
 *
 * <p>黎明機器的效果半徑是 1000 格，遠大於一般區塊載入範圍；機器所在區塊卸載後，
 * 效果不能跟著消失。所以座標另外存在每個世界一份的 {@link SavedData} 裡，
 * 不依賴方塊實體是否載入。
 */
public final class DawnZoneData extends SavedData {

	private static final String DATA_NAME = "transmutationconvenient_dawn_machines";
	private static final String POSITIONS_KEY = "positions";

	private final Set<BlockPos> positions = new HashSet<>();

	public static DawnZoneData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(
				DawnZoneData::load, DawnZoneData::new, DATA_NAME);
	}

	public static DawnZoneData load(CompoundTag tag) {
		DawnZoneData data = new DawnZoneData();
		for (long packed : tag.getLongArray(POSITIONS_KEY)) {
			data.positions.add(BlockPos.of(packed));
		}
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		long[] packed = new long[positions.size()];
		int index = 0;
		for (BlockPos pos : positions) {
			packed[index++] = pos.asLong();
		}
		tag.putLongArray(POSITIONS_KEY, packed);
		return tag;
	}

	public Set<BlockPos> positions() {
		return Collections.unmodifiableSet(positions);
	}

	public void add(BlockPos pos) {
		if (positions.add(pos.immutable())) {
			setDirty();
		}
	}

	public void remove(BlockPos pos) {
		if (positions.remove(pos)) {
			setDirty();
		}
	}
}
