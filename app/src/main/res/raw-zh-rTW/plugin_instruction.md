3-Block Compose 讓 AutoJs6 指令碼使用 Jetpack Compose 與 Material 3 介面: 指令碼透過 `compose` 宣告介面, 外掛負責轉譯, 可用於 UI 模式頁面, 懸浮窗與對話方塊. 外掛還提供視覺化設計器與元件畫廊, 從桌面圖示開啟.

### 開始使用

1. 確認 AutoJs6 外掛中心裡本外掛已啟用.
2. 從桌面圖示開啟 3-Block Compose, 點 + 按鈕 "新增專案", 或在選單中選擇 "匯入指令碼或 zip".
3. 在畫布或 "大綱" 中選取節點, 在 "屬性" 頁修改, 完成後點 "儲存".
4. 在編輯頁選單中選擇 "在 AutoJs6 中執行" 執行指令碼, 或選擇 "在 AutoJs6 編輯器中開啟" 繼續撰寫.

### 主要功能

- **Material 3 元件**: 文字, 按鈕, 輸入框, 清單, 導覽, 選單, 日期選擇等元件, 支援狀態, 事件與修飾鏈.
- **多種承載方式**: `compose.mount` 顯示 UI 模式頁面, `compose.floaty` 建立懸浮窗, `compose.dialog` 顯示對話方塊, `compose.attach` 嵌入 XML 版面配置.
- **視覺化設計器**: 編輯 JavaScript, TSX 與 "UI (XML)" 專案, 提供畫布, "大綱", "屬性", "狀態" 與 "主控台" 頁, 並即時顯示 "驗證結果".
- **互動預覽**: 開啟 "互動預覽" 後, JavaScript 專案在外掛內的受限沙箱中執行; "UI (XML)" 專案交給 AutoJs6 實際執行, 第一次開啟時需要確認.
- **元件畫廊**: "元件畫廊" 依類別展示元件的預覽與指令碼, 可以 "複製指令碼" 或 "在 AutoJs6 中執行".
- **編輯器連動**: AutoJs6 編輯器選單中的 "在 3-Block Compose 設計器中開啟" 直接編輯目前的指令碼, 儲存後回到編輯器會自動載入修改.
- **專案管理**: 可以匯入指令碼, zip 與資料夾, 選擇 "匯出至檔案", 或透過 "匯入 AutoJs6 指令碼目錄" 交給 AutoJs6.

### 在指令碼中使用

UI 模式指令碼用 `compose.state` 儲存狀態, 把轉譯函式交給 `compose.mount`, 狀態變化後介面自動更新:

```js
'ui';

let count = compose.state(0);
compose.mount(function () {
    return compose.Column({padding: 16},
        compose.Text({key: 'count', text: 'Count: ' + count.value}),
        compose.Button({key: 'increment', onClick: function () {
            count.value++;
        }}, 'Increment'));
});
```

- 非 UI 指令碼可以用 `compose.floaty` 建立懸浮窗, 需要先為 AutoJs6 授予懸浮窗權限; 缺少權限時回報 `PERMISSION_REQUIRED`, 不會自動開啟授權頁面.
- `.tsx` 檔案可以用 TSX 標籤撰寫介面, 需要 TypeScript Engine 外掛; 一般 `.js` 指令碼不需要.
- Bun 中透過 `host.compose` 使用, 需先在 Bun Runtime 外掛的設定頁開啟 `ui.compose`.

### 執行需求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 設計器中的 TSX 專案需要 TypeScript Engine 0.7.0 或更高版本, 未安裝時以唯讀原始碼開啟.
- 互動預覽中執行 JavaScript 專案需要 Android 8.0 或更高版本; "UI (XML)" 專案的互動預覽需要 Android 13 或更高版本, Android 15 起畫布中的輸入框才能接收鍵盤輸入.
- 設計器在沒有 AutoJs6 時也可以編輯專案; 執行, 在 AutoJs6 編輯器中開啟與版面配置預覽需要已安裝 AutoJs6.

### 常見問題

**呼叫 `compose` 時發生錯誤的原因**

`compose` 由 AutoJs6 提供, 轉譯由本外掛完成. 本外掛未安裝, 已被關閉或與 AutoJs6 不相容時呼叫會發生錯誤; 在外掛中心啟用或更新本外掛後重新執行指令碼, 也可以先用 `compose.isAvailable()` 檢查.

**掛載時提示需要 UI 模式的處理**

`compose.mount` 只能在 UI 模式指令碼中使用, 在指令碼開頭加上 `'ui';` 即可; 非 UI 指令碼可以改用 `compose.floaty` 或 `compose.dialog`.

**設計器執行指令碼的情形**

編輯時只解析指令碼並用外掛內建的轉譯器預覽, 事件處理函式不會執行. 開啟 "互動預覽" 後, JavaScript 專案在沙箱中執行, 只能使用 compose, console, toast 與計時器, 單次執行超過約 3 秒會被停止; "UI (XML)" 專案由 AutoJs6 完整執行, 檔案, 網路等副作用會實際發生.

**設計器拒絕開啟某些指令碼的原因**

設計器只識別頂層的 `compose.state` 宣告與唯一的 `compose.mount`, `compose.floaty` 或 `compose.dialog` 呼叫, 其他陳述式原樣保留; 多處掛載, 根節點不是 compose 元件等結構無法對應到畫布, 會拒絕開啟並指出行列.

**打包應用程式使用本外掛的條件**

打包後的應用程式在執行時同樣需要裝置上安裝並啟用相容的 3-Block Compose, 啟用狀態依該應用程式單獨記錄.

完整的 API 見 [AutoJs6 文件 > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose), 設計器用法見 [AutoJs6 文件 > 3-Block Compose 設計器](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner), 其他資訊見 [專案主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose).
