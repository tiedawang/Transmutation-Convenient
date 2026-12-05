package com.transmutationconvenient.root;

/** Root 對單一 Branch 的最終判定。 */
public enum BranchStatus {
	/** 依賴條件滿足，入口已成功呼叫。 */
	ACTIVE,
	/** 依賴條件不滿足，Branch 未被載入。 */
	SKIPPED,
	/** 入口或初始化過程拋出例外，Branch 未被採用。 */
	FAILED,
	/** branch.json 缺失或格式錯誤，Branch 未被採用。 */
	INVALID
}
