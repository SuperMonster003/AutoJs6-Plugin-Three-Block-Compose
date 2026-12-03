3-Block Compose 让 AutoJs6 脚本使用 Jetpack Compose 与 Material 3 界面: 脚本通过 `compose` 声明界面, 插件负责渲染, 可用于 UI 模式页面, 悬浮窗与对话框. 插件还提供可视化设计器与组件画廊, 从桌面图标打开.

### 开始使用

1. 确认 AutoJs6 插件中心里本插件已启用.
2. 从桌面图标打开 3-Block Compose, 点 + 按钮 "新建工程", 或在菜单中选择 "导入脚本或 zip".
3. 在画布或 "大纲" 中选中节点, 在 "属性" 页修改, 完成后点 "保存".
4. 在编辑页菜单中选择 "在 AutoJs6 中运行" 运行脚本, 或选择 "在 AutoJs6 编辑器中打开" 继续编写.

### 主要功能

- **Material 3 组件**: 文本, 按钮, 输入框, 列表, 导航, 菜单, 日期选择等组件, 支持状态, 事件与修饰链.
- **多种承载方式**: `compose.mount` 显示 UI 模式页面, `compose.floaty` 创建悬浮窗, `compose.dialog` 显示对话框, `compose.attach` 嵌入 XML 布局.
- **可视化设计器**: 编辑 JavaScript, TSX 与 "UI (XML)" 工程, 提供画布, "大纲", "属性", "状态" 与 "控制台" 页, 并即时显示 "校验结果".
- **交互预览**: 打开 "交互预览" 后, JavaScript 工程在插件内的受限沙箱中运行; "UI (XML)" 工程交给 AutoJs6 真实运行, 首次打开时需要确认.
- **组件画廊**: "组件画廊" 按类别展示组件的预览与脚本, 可以 "复制脚本" 或 "在 AutoJs6 中运行".
- **编辑器联动**: AutoJs6 编辑器菜单中的 "在 3-Block Compose 设计器中打开" 直接编辑当前脚本, 保存后回到编辑器会自动载入修改.
- **工程管理**: 可以导入脚本, zip 与文件夹, 选择 "导出到文件", 或通过 "导入 AutoJs6 脚本目录" 交给 AutoJs6.

### 在脚本中使用

UI 模式脚本用 `compose.state` 保存状态, 把渲染函数交给 `compose.mount`, 状态变化后界面自动更新:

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

- 非 UI 脚本可以用 `compose.floaty` 创建悬浮窗, 需要先为 AutoJs6 授予悬浮窗权限; 缺少权限时报 `PERMISSION_REQUIRED`, 不会自动打开授权页面.
- `.tsx` 文件可以用 TSX 标签编写界面, 需要 TypeScript Engine 插件; 普通 `.js` 脚本不需要.
- Bun 中通过 `host.compose` 使用, 需先在 Bun Runtime 插件的设置页开启 `ui.compose`.

### 运行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 设计器中的 TSX 工程需要 TypeScript Engine 0.7.0 或更高版本, 未安装时以只读源码打开.
- 交互预览中运行 JavaScript 工程需要 Android 8.0 或更高版本; "UI (XML)" 工程的交互预览需要 Android 13 或更高版本, Android 15 起画布中的输入框才能接收键盘输入.
- 设计器在没有 AutoJs6 时也可以编辑工程; 运行, 在 AutoJs6 编辑器中打开与布局预览需要已安装 AutoJs6.

### 常见问题

**调用 `compose` 时报错的原因**

`compose` 由 AutoJs6 提供, 渲染由本插件完成. 本插件未安装, 已被关闭或与 AutoJs6 不兼容时调用会报错; 在插件中心启用或更新本插件后重新运行脚本, 也可以先用 `compose.isAvailable()` 检查.

**挂载时提示需要 UI 模式的处理**

`compose.mount` 只能在 UI 模式脚本中使用, 在脚本开头加上 `'ui';` 即可; 非 UI 脚本可以改用 `compose.floaty` 或 `compose.dialog`.

**设计器运行脚本的情形**

编辑时只解析脚本并用插件自带的渲染器预览, 事件处理函数不会执行. 打开 "交互预览" 后, JavaScript 工程在沙箱中运行, 只能使用 compose, console, toast 与定时器, 单次运行超过约 3 秒会被停止; "UI (XML)" 工程由 AutoJs6 完整运行, 文件, 网络等副作用会真实发生.

**设计器拒绝打开某些脚本的原因**

设计器只识别顶层的 `compose.state` 声明与唯一的 `compose.mount`, `compose.floaty` 或 `compose.dialog` 调用, 其他语句原样保留; 多处挂载, 根节点不是 compose 组件等结构无法对应到画布, 会拒绝打开并指出行列.

**打包应用使用本插件的条件**

打包后的应用在运行时同样需要设备上安装并启用兼容的 3-Block Compose, 启用状态按该应用单独记录.

完整的 API 见 [AutoJs6 文档 > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose), 设计器用法见 [AutoJs6 文档 > 3-Block Compose 设计器](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner), 其他信息见 [项目主页](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose).
