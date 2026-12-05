package com.transmutationconvenient.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 黎明機器：方塊本身發光 15，並在周圍 1000 格的球形範圍內把方塊光與天空光都固定為 15。
 *
 * <p>亮度由真正的光照引擎查詢提供；實際天光時間、存檔中的光照陣列與客戶端天空
 * 都沒有被改寫。機器放下或移除後，客戶端會重建附近已編譯的區段。
 */
public class DawnMachineBlock extends Block {

	public DawnMachineBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide() && !oldState.is(this)) {
			DawnZoneManager.add((ServerLevel) level, pos);
		}
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!level.isClientSide() && !newState.is(this)) {
			DawnZoneManager.remove((ServerLevel) level, pos);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
}
