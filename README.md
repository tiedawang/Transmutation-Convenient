[Introduction in English version(The English version of the documentation applies only to version 1.0.0)](./README(English).md)

(本文檔目前僅適用本項目的 1.0.0 版本)

# TransmutationConvenient - 便捷转化

## 本模組為《ProjectE》的附屬模組，致力於提高其與其他模組的可交互性、降低繁複操作

*目前僅支持 Forge + 1.20.1 的《Minecraft》版本*

### 必要的前置模組，缺失可能導致遊戲無法啟動：
- 无

### 非必要的前置模組，缺失可能導致部分內容缺失：
- 《Re:Avaritia》
- 《Colytra》
- 《Ice And Fire Community Edition》
- 《Curios API》
- 《Just Enough Items》
- 《ProjectE》

---

### 用於解決的問題：

- 修復在《ProjectE》中， `原版鞘翅沒有 EMC 值` & `即使用指令手動添加 EMC 值，也無法添加預期的數值` & `成功使用指令添加 EMC 值後，耐久不為滿的鞘翅仍然沒有EMC值` 的問題；將鞘翅的 EMC 值添加為5000。

- 修復在《Re:Avaritia》中，使用 `終焉鍛造台` 合成出的物品，不會被自動添加 EMC 值的問題。

- 修復當《IceAndFire Community Edition》、《ProjectE》、《ProjectE Integration》同時裝載時，會使所有物品的 EMC 值都無法正確加載的問題。

- 解決《ProjectE》中的 `暗物質劍` `紅物質劍` `紅物質拳劍` 默認按 C 鍵觸發的群體傷害效果，在 `虐殺敵對生物` 狀態下，既不會傷害《IceAndFire Community Edition》中已被馴服的 `龍` ，也不會傷害尚未被馴服的 `龍`的問題。

- 修復《ProjectE》中的 `豐收女神戒指` & `大天使的懲戒` 沒有被註冊為《Curios API》中的 `戒指` 的問題；使其被安放在《Curios API》中的 `戒指` 欄位時，能夠觸發應有的功能。

### 添加的功能：

- 在已學習轉化配方並且擁有足量 EMC 的情況下，在《Minecraft》原版的： `工作台` ，以及《Re:Avaritia》的： `伏聆工作台` `煉獄工作台` `終末工作台` `終焉工作台` `終焉鍛造台` 中。使用《Just Enough Items》的一鍵填入材料的功能時，將會自動從你的個人 EMC 賬戶中購買材料來彌補不足的材料。

- 當背包中持有來自《ProjectE》的 `便攜式轉化桌` 時，將自動學習背包中的物品的轉化配方。

- 使《ProjectE》的 `修復護符` 可以修復《Colytra》中，將胸甲與鞘翅融合而成的胸甲上的鞘翅。

- 添加 `EMC管道` 方塊，可以按照**優先級**傳遞 EMC 。且支持通過連接到轉化桌方塊，來自動將 EMC 匯入擺放該方塊的玩家的個人 EMC 賬戶。

- 添加 `自動販賣機` 方塊，可以將導入的物品自動販賣為 EMC ，並匯入擺放該方塊的玩家的個人 EMC 賬戶。

- 添加 `黑洞之桶` 物品，擁有三個模式，分別可以用於吸引物品、吸引流體、投擲來自《Re:Avaritia》的 `終望珍珠` 。且擁有自身獨立的存儲空間，且可以儲存流體。使用對 `黑洞之桶` 對 `自動販賣機` 使用 `Shift + 滑鼠右鍵` 將會一次性販賣全部內容物，包括內部流體。

- 為《IceAndFire Community Edition》中的 `龍息鍛爐` 添加配方映射器，使其製造的物品可以被《ProjectE》根據合成配方自動賦予 EMC 值

- 添加指令 `/sePE true` ，使用後將禁用《ProjectE》中的部分物品與裝備並改變部分物品的合成配方。使用 `/tcPE false` 指令，則可解除。針對認為過於強大的裝備會破壞遊戲平衡，同時又仍想使用《ProjectE》中的部分飾品的人設計。

- 使當玩家騎乘《IceAndFire Community Edition》中的 `龍` 時，在從 `龍` 身上脫離時，將獲得一次免疫摔落傷害的效果，並在觸發之後清除。

- 使得《ProjectE》中的 `禁止火把` 被註冊為《Curios API》中的 `護符`；使其被安放在《Curios API》中的 `護符` 欄位時，能夠觸發被放置為方塊時除照明外的應有功能。

- 當開啟原版碰撞箱顯示（F3+B）時，會以藍色線框顯示禁止火把方塊的排斥生效範圍；若把禁止火把戴在《Curios API》的 `護符` 欄位，也會顯示以玩家為中心的排斥範圍。

- 添加 `連擊石`，可作為《Curios API》的 `吊墜` 或 `護符` 佩戴；放在快捷欄或主副手時也生效。玩家攻擊時會給目標 3 秒的 `遠古版本的詛咒`，期間目標的受擊冷卻會被移除；目標還會額外僵直 0.2 秒，期間無法移動、攻擊或轉動視角（不是藥水效果）。對著非方塊、非空氣的實體長按左鍵時，會以每刻一次的頻率自動連點左鍵。只能從職業等級為大師的村民掉落，每次固定一個，不受掠奪附魔影響；EMC 值為 16000。

- 使玩家可以使用《ProjectE》中的 `賢者之石` 與部分物品合成：
    >與《Ice And Fire Community Edition》中的 `銀錠` 合成，將會得到來自《Minecraft》原版的 `鐵錠` 

    >與一定數量的來自《Minecraft》原版的 `銅錠` 合成，將會得到來自《Minecraft》原版的 `鐵錠` 

    >與一定數量的《Ice And Fire Community Edition》中的 `銀錠` 合成，將會得到來自《Minecraft》原版的 `金錠` 

**這些配方擁有逆向版本，且不消耗 `賢者之石` 。**

- 添加 `烈性賢者之石` ，與物品合成時將得到其燒製產物，且不消耗  `烈性賢者之石` ；同時擁有打火石的功能。

- 添加 `黎明機器` 方塊，放之後會使以其為中心大範圍的區域內被全部照亮，並使處於其中的玩家觀測到的天空的顏色變為 `白日` ； `黎明機器` 需要使用來自《ProjectE》中的 `紅物質` 與來自《Minecraft》原版的 `螢石` 合成。

### 已發現並修復的問題:

- 修復為《Re:Avaritia》添加的為 `終焉鍛造台` 合成出的物品，被自動添加 EMC 值遠遠小於合成材料的 EMC 值總和的問題

- 修復指令 `/sePE true` &  `/tcPE false` 修改物品和合成配方的行為，不會導致其 EMC 值變化的問題

- 修復`玩家有時可以利用滑鼠拖動往 黑洞之桶 內放入物品，有時則不能` & `使用滑鼠右鍵選取 黑洞之桶 中的物品時，會取出一個，而不是 50%` 的問題。

- 修復《ProjectE》中的 `大天使的懲戒` 被安放在《Curios API》的 `戒指` 欄位時， `當玩家按下滑鼠右鍵發射箭矢` & `當玩家按下滑鼠左鍵時發射箭矢` & `當玩家按下 G 鍵無法觸發戒指的模式切換` 的問題

---

## 經結構改革後，當前的項目狀態：

經過一次結構改革後，現在本項目進行了特殊的模塊化處理
他變成了樹狀的，由 `Root` 和 `Branch` 構成，其中 `Root` 不為遊戲添加任何修改； `Branch` 則根據針對哪一個模組而分，他們實現真正的功能

從設計預期上來說，玩家應可以自由增減 `Branch` ，但為了不引起錯誤，當你嘗試增減 `Branch` 時，請參照模組包內的 `BranchModificationGuide.txt` 進行

###  `Branch` 的命名規範：
- 名稱應根據每一個他針對的模組的縮寫而命名
- 使用 `branch` 結尾
- 縮寫應始終保持完全，例如應把《Ice And Fire Community Edition》縮寫為 `IAFCE` 而非其他
- 即使只針對一個模組，也應縮寫
- 針對多個模組的 `Branch` ，名字中的模組的名字縮寫，應該使用 `and` 進行連接；但不應該使用 `and` 連接模組的名字的縮寫與 `branch` 

### 以縮進體現結構的樹狀圖如下：

```
"Root" 他用於掃描 Branch 們的中繼資料 & 確認 Forge 是否真的載入了 Branch 們

    "PEandCbranch" 他用於處理《ProjectE》相關的功能，包括：精簡模式；自動學習；鞘翅 EMC 固定；與《Colytra》兼容

    "JEIandPEbranch" 他用於處理《Just Enough Items》與《ProjectE》相關的功能，包括：自動購買合成材料

    "PEandIAFCEbranch" 他用於處理《Ice And Fire Community Edition》與《ProjectE》相關的功能，包括：群體傷害對龍的判定修訂

    "PEandCAbranch" 他用於處理《ProjectE》與《Curios API》相關的功能，包括：將部分物品註冊為飾品

    "PEandRAbranch" 他用於處理《ProjectE》與《Re:Avaritia》相關的功能，包括：讓 終焉鍛造 可以被《ProjectE》解析

    "PEandPEIandIAFCEbranch" 他用於處理《ProjectE Integration》與《Ice And Fire Community Edition》與《ProjectE》相關的功能，包括：龍息鍛爐的配方映射；攔截舊龍爐的錯誤

    "IAFCEbranch" 他用於處理《Ice And Fire Community Edition》相關的功能，包括：脫離龍時的一次摔落傷害免疫

    "TCaddbranch" 他用於處理《TransmutationConvenient》為遊戲添加的內容，包括：EMC 管道；自動販賣機；黑洞之桶；烈性賢者之石；連擊石；黎明機器；賢者之石配方
```

---

## 開發背景：
本人長期受《Re:Avaritia》過於繁複且多樣化的合成材料所困擾，因多次陷入 `從轉化桌中尋找對應材料 → 發現仍然需要其他材料 → 繼續尋找` 的怪圈，故以為《Just Enough Items》添加的自動從 EMC 賬戶中購買並填入功能為起點，經多次迭代，成為目前的該模組

**每一個功能都來自於作者本人，在遊玩時經歷的某個具體困擾**

這也是 `TransmutationConvenient` 這個名字的起源，希望能讓每一個玩家體會到本人渴望的**便利**

---

# 聯繫方式：
- bilibili： `@QuickTimePlayer` （旧名称 `@鐵墓-鐵大王` 已不再适用）
- QQ：`3178802625`

**歡迎回報問題，但請不要對我的解決速度抱有期望**
