# UsefulChatMod

Minecraft 1.20.1 向けのクライアントサイドチャット Mod。Forge と Fabric に対応します。

## 機能

- チャットにタイムスタンプを表示し、形式と色を設定
- 通常チャットと `/tell` の表示色を設定
- 受信した `/tell` で通知音を再生
- チャット画面で「全体チャット」と「個人チャット」を切り替え
- F9 で設定画面を開く
- コピー可能なメッセージをクリックすると入力欄に追加、Shift + クリックでクリップボードにコピー、Alt + クリックで Google 検索、Ctrl + クリックで X/Twitter 検索

チャット画面右上の `?` をクリックすると操作ガイドを表示し、もう一度クリックすると閉じます。コピー可能な本文にカーソルを合わせると、押しているキーで実行される操作が表示されます。タブ切り替えやクリック操作の実行後には短い確認メッセージが出ます。

設定は `config/usefulchatmod.json` に保存されます。Forge の Mod 設定画面からも開けます。
設定画面の色ボタンには現在の色見本が表示されます。「表示プレビュー」からタイムスタンプと通常チャット・`/tell` の完成例を確認できます。

## ビルド

Java 17 を使用します。Windows では次のコマンドで両ローダーの JAR を作成できます。

```powershell
.\gradlew.bat :fabric:build :forge:build
```

通常の Mod JAR は `fabric/build/libs/usefulchatmod-fabric-1.20.1-v1.2.0.jar` と `forge/build/libs/usefulchatmod-forge-1.20.1-v1.2.0.jar` です。Fabric 版には Fabric API が必要です。

## ソース構成

- `common/` — チャット機能、設定画面、Mixin、共通リソース
- `fabric/` — Fabric の起動処理、キー登録、音の登録
- `forge/` — Forge の起動処理、キー登録、音の登録

旧版の Forge 1.16.5 は `main` ブランチを参照してください。

## 画面例

以下は元の README に掲載されていた Forge 1.16.5 版の画像です。

![旧版のチャット画面](https://github.com/TACOWASA059/UsefulChatMod/assets/115648249/18688fe7-b2b3-469b-a0a4-90fd875c3294)

![旧版の設定画面](https://github.com/TACOWASA059/UsefulChatMod/assets/115648249/c2309d70-e0de-4561-ada6-6946237170da)

![旧版の表示例](https://github.com/TACOWASA059/UsefulChatMod/assets/115648249/f028cf8c-0408-4905-a4ed-5343e902f78c)

ライセンス: MIT
