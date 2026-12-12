# AutoShutdown

Velocityプロキシ全体のオンラインプレイヤー数を定期的に監視し、プレイヤー数が0人の状態が一定時間続いた場合にサーバーを自動的にシャットダウンするSpigot/Paper用プラグインです。

---
> ⚠️ **【重要な注意事項】**
> このコードは個人の環境向けに作成・テストされたものです。今後のアップデート、バグ報告、修正依頼については、気が向いたときにのみ対応する場合があります（基本的にはメンテナンスされていません）。万が一バグ報告や質問がある場合は、GitHubのIssueを開いていただいて構いませんが、確認できるのは気が向いたときのみとなります。主に個人の「メモ／バックアップ」として、あるいは同様の軽量な仕組みを探している方向けに現状のまま（as-is）公開していますので、あらかじめご了承の上でご使用ください。
---

## 🤖 開発について

このプラグインのコードはAI（Gemini）のサポートを受けて作成されました。私自身に基礎的なプログラミングの知識はありますが、ゼロから完全にコードを書くことは難しいため、AIの支援に大変感謝しています。

---

## ✨ 主な機能

* **ネットワーク全体のプレイヤー数監視:** Server List Ping（TCPソケット通信）を使用してVelocityプロキシに直接問い合わせ、接続されている全サーバーの合計オンラインプレイヤー数を取得します。これにより、他のバックエンドサーバーにプレイヤーがいる状態で誤ってシャットダウンされるのを防ぎます。
* **安全なサーバーシャットダウン:** 無人状態の設定時間に達すると、`Bukkit.shutdown()` を呼び出す前に自動的に `save-all` を実行してワールドデータを安全に保存します。
* **実行時の切り替えとリロード:** サーバーを再起動することなく、コンソールから直接自動シャットダウン監視の一時停止／再開や設定ファイルの再読み込みが行えます。
* **メッセージの完全外部ファイル化:** すべてのコンソールログ、コマンド出力、ステータスメッセージは `languages.yml` で自由にカスタマイズ可能です。

## 📋 動作要件

* **サーバーソフトウェア:** Spigot / Paper `1.13` 以降
* **Java:** Java `8` 以降
* **プロキシ:** Velocity（バックエンドサーバーからTCP Pingでアクセス可能であること）

## 💻 コマンド

すべてのコマンドは **サーバーコンソール専用** です（エイリアス: `/as`）。

| コマンド | 説明 |
| :--- | :--- |
| `/autoshutdown` または `/autoshutdown help` | 利用可能なコマンドの一覧を表示します。 |
| `/autoshutdown status` | 現在の自動シャットダウン状態（`ENABLED`/`DISABLED`）、Velocityへの接続状況、現在のオンラインプレイヤー数、シャットダウンまでの残り時間を表示します。 |
| `/autoshutdown reload` | `config.yml` と `languages.yml` を再読み込みし、経過時間カウンターをリセットして監視タスクを再起動します。 |
| `/autoshutdown auto [true\|false]` | 自動シャットダウン監視の有効化（`true`）、無効化（`false`）、または切り替え（引数なし）を行い、経過時間カウンターをリセットします。 |

## ⚙️ 設定ファイル

### `config.yml`

```yaml
# VelocityのIPアドレスとポート番号を設定してください。
velocity:
  ip: "127.0.0.1"
  port: 25565

# 全サーバーのプレイヤー数が0人になってから何分後にサーバーをシャットダウンするか。
# デフォルトは10分です。
shutdown-delay-minutes: 10
```

### `languages.yml`

初回起動時に `plugins/AutoShutdown/languages.yml` として自動生成されます。すべてのメッセージやプレースホルダー（`{threshold}`, `{state}`, `{count}`, `{time}`, `{remaining}`）を編集できます。

```yaml
log:
  shutting-down: "[AutoShutdown] No players for {threshold} minutes. Shutting down."

command:
  console-only: "This command is only for console."
  unknown-subcommand: "Unknown subcommand."
  invalid-boolean: "Invalid argument. Use: /autoshutdown auto [true|false]"
  reloaded: "AutoShutdown configuration and languages reloaded."
  auto-enabled: "Automatic shutdown has been ENABLED."
  auto-disabled: "Automatic shutdown has been DISABLED."
  help:
    - "--- AutoShutdown Commands ---"
    - "/autoshutdown help - Show this help message"
    - "/autoshutdown status - Check current player count and shutdown timer"
    - "/autoshutdown reload - Reload config.yml and languages.yml"
    - "/autoshutdown auto [true|false] - Enable, disable, or toggle automatic shutdown"
    - "-----------------------------"

status:
  connection-failed: "Failed to connect to Velocity. Check your config (IP/Port)."
  header: "--- AutoShutdown Status ---"
  state: "Auto-shutdown: {state}"
  state-enabled: "ENABLED"
  state-disabled: "DISABLED"
  connected: "Connected to Velocity."
  players: "Current players: {count}"
  threshold: "Shutdown threshold: {threshold} minutes"
  remaining: "Time until shutdown: {time}"
  time-disabled: "Disabled"
  time-reset: "Reset (Players online)"
  time-remaining: "{remaining} minutes"
  footer: "---------------------------"
```