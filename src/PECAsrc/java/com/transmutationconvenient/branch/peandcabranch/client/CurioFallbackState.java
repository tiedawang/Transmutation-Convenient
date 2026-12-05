package com.transmutationconvenient.branch.peandcabranch.client;

/**
 * 一次右鍵／左鍵處理流程的狀態：有沒有其他東西回應。
 *
 * <p>這個類別刻意不依賴 Minecraft，讓「沒有回應就接手」的判斷可以獨立測試。
 * 每次 {@code endRightClick()} 都代表一次完整的 {@code startUseItem}；按住
 * 右鍵時原版會每隔 {@code rightClickDelay} 刻再呼叫一次，因此每次都沒有
 * 回應時會連續回傳 {@code true}，對應連續射擊。
 */
public final class CurioFallbackState {

	private boolean rightClickPending;
	private boolean rightClickResponded;
	private boolean leftClickPending;
	private boolean leftClickResponded;

	public void beginRightClick() {
		rightClickPending = true;
		rightClickResponded = false;
	}

	public void cancelRightClick() {
		rightClickPending = false;
	}

	public void markRightClickResponse() {
		if (rightClickPending) {
			rightClickResponded = true;
		}
	}

	/** @return 這次右鍵是否應由 Curio 接手 */
	public boolean endRightClick() {
		if (!rightClickPending) {
			return false;
		}
		boolean fire = !rightClickResponded;
		rightClickPending = false;
		return fire;
	}

	public void beginLeftClick() {
		leftClickPending = true;
		leftClickResponded = false;
	}

	public void cancelLeftClick() {
		leftClickPending = false;
	}

	public void markLeftClickResponse() {
		if (leftClickPending) {
			leftClickResponded = true;
		}
	}

	/** @return 這次左鍵是否應由 Curio 接手 */
	public boolean endLeftClick() {
		if (!leftClickPending) {
			return false;
		}
		boolean fire = !leftClickResponded;
		leftClickPending = false;
		return fire;
	}
}
