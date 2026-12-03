3-Block Compose 讓 AutoJs6 腳本使用 Jetpack Compose 與 Material 3 界面: 腳本通過 `compose` 聲明界面, 插件負責渲染, 可用於 UI 模式頁面, 懸浮窗與對話框. 插件還提供可視化設計器與組件畫廊, 從桌面圖標打開.

### 開始使用

1. 確認 AutoJs6 插件中心裏本插件已啟用.
2. 從桌面圖標打開 3-Block Compose, 點 + 按鈕 "新建工程", 或在菜單中選擇 "匯入腳本或 zip".
3. 在畫布或 "大綱" 中選中節點, 在 "屬性" 頁修改, 完成後點 "儲存".
4. 在編輯頁菜單中選擇 "在 AutoJs6 中運行" 運行腳本, 或選擇 "在 AutoJs6 編輯器中打開" 繼續編寫.

### 主要功能

- **Material 3 組件**: 文字, 按鈕, 輸入框, 列表, 導航, 菜單, 日期選擇等組件, 支援狀態, 事件與修飾鏈.
- **多種承載方式**: `compose.mount` 顯示 UI 模式頁面, `compose.floaty` 建立懸浮窗, `compose.dialog` 顯示對話框, `compose.attach` 嵌入 XML 佈局.
- **可視化設計器**: 編輯 JavaScript, TSX 與 "UI (XML)" 工程, 提供畫布, "大綱", "屬性", "狀態" 與 "控制台" 頁, 並即時顯示 "校驗結果".
- **互動預覽**: 打開 "互動預覽" 後, JavaScript 工程在插件內的受限沙盒中運行; "UI (XML)" 工程交給 AutoJs6 真實運行, 首次打開時需要確認.
- **組件畫廊**: "組件畫廊" 按類別展示組件的預覽與腳本, 可以 "複製腳本" 或 "在 AutoJs6 中運行".
- **編輯器聯動**: AutoJs6 編輯器菜單中的 "在 3-Block Compose 設計器中打開" 直接編輯當前腳本, 儲存後回到編輯器會自動載入修改.
- **工程管理**: 可以匯入腳本, zip 與文件夾, 選擇 "匯出到檔案", 或通過 "匯入 AutoJs6 腳本目錄" 交給 AutoJs6.

### 在腳本中使用

UI 模式腳本用 `compose.state` 保存狀態, 把渲染函數交給 `compose.mount`, 狀態變化後界面自動更新:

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

- 非 UI 腳本可以用 `compose.floaty` 建立懸浮窗, 需要先為 AutoJs6 授予懸浮窗權限; 缺少權限時報 `PERMISSION_REQUIRED`, 不會自動打開授權頁面.
- `.tsx` 文件可以用 TSX 標籤編寫界面, 需要 TypeScript Engine 插件; 普通 `.js` 腳本不需要.
- Bun 中透過 `host.compose` 使用, 需先在 Bun Runtime 插件的設定頁開啟 `ui.compose`.

### 運行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 設計器中的 TSX 工程需要 TypeScript Engine 0.7.0 或更高版本, 未安裝時以唯讀源碼打開.
- 互動預覽中運行 JavaScript 工程需要 Android 8.0 或更高版本; "UI (XML)" 工程的互動預覽需要 Android 13 或更高版本, Android 15 起畫布中的輸入框才能接收鍵盤輸入.
- 設計器在沒有 AutoJs6 時也可以編輯工程; 運行, 在 AutoJs6 編輯器中打開與佈局預覽需要已安裝 AutoJs6.

### 常見問題

**調用 `compose` 時報錯的原因**

`compose` 由 AutoJs6 提供, 渲染由本插件完成. 本插件未安裝, 已被關閉或與 AutoJs6 不兼容時調用會報錯; 在插件中心啟用或更新本插件後重新運行腳本, 也可以先用 `compose.isAvailable()` 檢查.

**掛載時提示需要 UI 模式的處理**

`compose.mount` 只能在 UI 模式腳本中使用, 在腳本開頭加上 `'ui';` 即可; 非 UI 腳本可以改用 `compose.floaty` 或 `compose.dialog`.

**設計器運行腳本的情形**

編輯時只解析腳本並用插件自帶的渲染器預覽, 事件處理函數不會執行. 打開 "互動預覽" 後, JavaScript 工程在沙盒中運行, 只能使用 compose, console, toast 與定時器, 單次運行超過約 3 秒會被停止; "UI (XML)" 工程由 AutoJs6 完整運行, 文件, 網絡等副作用會真實發生.

**設計器拒絕打開某些腳本的原因**

設計器只識別頂層的 `compose.state` 聲明與唯一的 `compose.mount`, `compose.floaty` 或 `compose.dialog` 調用, 其他語句原樣保留; 多處掛載, 根節點不是 compose 組件等結構無法對應到畫布, 會拒絕打開並指出行列.

**打包應用使用本插件的條件**

打包後的應用在運行時同樣需要設備上安裝並啟用兼容的 3-Block Compose, 啟用狀態按該應用單獨記錄.

完整的 API 見 [AutoJs6 文檔 > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose), 設計器用法見 [AutoJs6 文檔 > 3-Block Compose 設計器](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner), 其他資訊見 [項目主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose).
