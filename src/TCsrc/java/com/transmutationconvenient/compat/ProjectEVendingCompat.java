package com.transmutationconvenient.compat;

import com.transmutationconvenient.machine.AutoVendingMachineBlock;
import com.transmutationconvenient.machine.AutoVendingMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 黑洞之桶對自動販賣機的 Shift＋右鍵收購。
 *
 * <p>自動販賣機和它的 EMC 入帳流程都需要 ProjectE，所以這段程式只會在
 * {@link com.transmutationconvenient.bucket.BlackHoleBucketItem} 確認 ProjectE
 * 存在後才被呼叫；缺少 ProjectE 時整個類別都不會被 JVM 載入。
 */
public final class ProjectEVendingCompat {

	private ProjectEVendingCompat() {
	}

	public static InteractionResult sellBucketContents(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (!(level.getBlockState(pos).getBlock() instanceof AutoVendingMachineBlock)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof AutoVendingMachineBlockEntity machine) {
			machine.sellBucketContents(context.getItemInHand());
		}
		return InteractionResult.SUCCESS;
	}
}
