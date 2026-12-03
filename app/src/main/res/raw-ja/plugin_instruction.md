3-Block Compose は AutoJs6 のスクリプトで Jetpack Compose と Material 3 の画面を使えるようにします. スクリプトは `compose` で画面を宣言し, プラグインがそれを UI モードのページ, フローティングウィンドウ, ダイアログとして描画します. ビジュアルデザイナーとコンポーネントギャラリーも備えており, アイコンから開けます.

### はじめに

1. AutoJs6 のプラグインセンターで本プラグインが有効になっていることを確認します.
2. アイコンから 3-Block Compose を開き, + ボタンの "新規プロジェクト" をタップするか, メニューで "スクリプトまたは zip をインポート" を選びます.
3. キャンバスまたは "アウトライン" でノードを選び, "プロパティ" ページで変更し, 終わったら "保存" をタップします.
4. 編集ページのメニューで "AutoJs6 で実行" を選んでスクリプトを実行するか, "AutoJs6 のエディターで開く" を選んで続きを書きます.

### 主な機能

- **Material 3 コンポーネント**: テキスト, ボタン, 入力欄, リスト, ナビゲーション, メニュー, 日付選択などがあり, 状態, イベント, 修飾子チェーンを使えます.
- **複数の表示先**: `compose.mount` は UI モードのページ, `compose.floaty` はフローティングウィンドウ, `compose.dialog` はダイアログを表示し, `compose.attach` は XML レイアウトに埋め込みます.
- **ビジュアルデザイナー**: JavaScript, TSX, "UI (XML)" のプロジェクトを編集でき, キャンバスと "アウトライン", "プロパティ", "状態", "コンソール" の各ページを備え, 編集中に "検証結果" を表示します.
- **操作プレビュー**: "操作プレビュー" をオンにすると, JavaScript プロジェクトはプラグイン内の制限付きサンドボックスで実行されます. "UI (XML)" プロジェクトは初回の確認後, AutoJs6 で実際に実行されます.
- **コンポーネントギャラリー**: "コンポーネントギャラリー" はカテゴリ別にコンポーネントのプレビューとスクリプトを示し, "スクリプトをコピー" や "AutoJs6 で実行" ができます.
- **エディター連携**: AutoJs6 のエディターのメニューにある "3-Block Compose デザイナーで開く" で現在のスクリプトを直接編集でき, 保存後にエディターへ戻ると変更が読み込まれます.
- **プロジェクト管理**: スクリプト, zip, フォルダーをインポートでき, "ファイルに書き出す" や "AutoJs6 のスクリプトフォルダーに取り込む" で AutoJs6 に渡せます.

### スクリプトでの使い方

UI モードのスクリプトは `compose.state` で状態を持ち, 描画関数を `compose.mount` に渡します. 状態が変わると画面は自動的に更新されます:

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

- UI モードでないスクリプトは, AutoJs6 にフローティングウィンドウの権限を与えたうえで `compose.floaty` でウィンドウを作れます. 権限がない場合は `PERMISSION_REQUIRED` となり, 権限ページは自動で開きません.
- `.tsx` ファイルでは TSX タグで画面を書けますが, TypeScript Engine プラグインが必要です. 通常の `.js` スクリプトでは不要です.
- Bun では, Bun Runtime プラグインの設定ページで `ui.compose` をオンにしてから `host.compose` を使います.

### 動作要件

- Android 7.0 以降, AutoJs6 6.8.0 以降.
- デザイナーの TSX プロジェクトには TypeScript Engine 0.7.0 以降が必要です. ない場合は読み取り専用のソースとして開きます.
- 操作プレビューで JavaScript プロジェクトを実行するには Android 8.0 以降が必要です. "UI (XML)" プロジェクトの操作プレビューには Android 13 以降が必要で, キャンバス上の入力欄がキーボード入力を受け取れるのは Android 15 以降です.
- デザイナーは AutoJs6 がなくてもプロジェクトを編集できます. 実行, AutoJs6 のエディターで開く操作, レイアウトプレビューには AutoJs6 のインストールが必要です.

### よくある質問

**`compose` の呼び出しでエラーになる理由**

`compose` は AutoJs6 が提供し, 描画は本プラグインが行います. 本プラグインが未インストール, オフ, または AutoJs6 と互換性がない場合, 呼び出しはエラーになります. プラグインセンターで本プラグインを有効にするか更新してからスクリプトを再実行するか, 先に `compose.isAvailable()` で確認してください.

**マウント時に UI モードが必要と表示された場合の対処**

`compose.mount` は UI モードのスクリプトでのみ使えます. スクリプトの先頭に `'ui';` を加えてください. UI モードでないスクリプトでは `compose.floaty` または `compose.dialog` を使えます.

**デザイナーがスクリプトを実行する場合**

編集中はスクリプトを解析してプラグイン内蔵の描画で表示するだけで, イベントハンドラーは実行されません. "操作プレビュー" をオンにすると, JavaScript プロジェクトは compose, console, toast, タイマーだけを使えるサンドボックスで実行され, 1 回の実行が約 3 秒を超えると停止されます. "UI (XML)" プロジェクトは AutoJs6 で完全に実行されるため, ファイルやネットワークへのアクセスなどの副作用が実際に起こります.

**デザイナーが一部のスクリプトを開けない理由**

デザイナーが認識するのは, トップレベルの `compose.state` 宣言と, 1 つだけの `compose.mount`, `compose.floaty` または `compose.dialog` の呼び出しで, ほかの文はそのまま保持します. 複数のマウントや compose コンポーネントでないルートなど, キャンバスに対応できない構造は行と列を示して拒否されます.

**パッケージ化したアプリで本プラグインを使う場合**

パッケージ化したアプリも, 実行時に互換性のある 3-Block Compose が端末にインストールされ有効になっている必要があり, 有効状態はそのアプリごとに記録されます.

API の詳細は [AutoJs6 ドキュメント > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose) を, デザイナーの使い方は [AutoJs6 ドキュメント > 3-Block Compose デザイナー](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner) を, その他の情報は [プロジェクトホームページ](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose) を参照してください.
