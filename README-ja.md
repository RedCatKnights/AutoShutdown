# AutoShutdown

Velocityプロキシ全体のオンラインプレイヤー数を定期的に監視し、プレイヤー数が0人の状態が一定時間続いた場合にサーバーを自動的にシャットダウンするSpigot/Paper用プラグインです。

---
> ⚠️ **【重要なお知らせ】**
> このコードは私自身の環境（個人用）に合わせて作成・テストしたものです。今後のアップデートや不具合報告・バグ修正への対応については、気が向いたら対応するかもしれません（基本は未定です）。もしバグ報告や質問等があればGitHubのIssueにご連絡いただければと思いますが、対応は気が向いた際になる点をご了承ください。あくまで「メモ・バックアップ」または「同様の機能を探している方向け」の現状渡しとしての公開となりますので、あらかじめご了承ください。
---
## 🤖 開発に関する注記
本プラグインのコード作成にあたっては、AI（Gemini）のサポートを受けています。私自身に簡単なプログラミングの知識はあるものの、ゼロからのコーディングは困難なため、AIの協力に感謝しています。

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
  shutting-down: "[AutoShutdown] プレイヤーが {threshold} 分間不在だったため、サーバーをシャットダウンします。"

command:
  console-only: "このコマンドはコンソールからのみ実行できます。"
  unknown-subcommand: "不明なサブコマンドです。"
  invalid-boolean: "無効な引数です。使用法: /autoshutdown auto [true|false]"
  reloaded: "AutoShutdown の設定ファイルと言語ファイルを再読み込みしました。"
  auto-enabled: "自動シャットダウンを有効化しました。"
  auto-disabled: "自動シャットダウンを無効化しました。"
  help:
    - "--- AutoShutdown コマンド一覧 ---"
    - "/autoshutdown help - このヘルプメッセージを表示します"
    - "/autoshutdown status - 現在のプレイヤー数とシャットダウンタイマーを確認します"
    - "/autoshutdown reload - config.yml と languages.yml を再読み込みします"
    - "/autoshutdown auto [true|false] - 自動シャットダウンの有効化・無効化・切り替えを行います"
    - "---------------------------------"

status:
  connection-failed: "Velocity への接続に失敗しました。設定（IP/ポート）を確認してください。"
  header: "--- AutoShutdown ステータス ---"
  state: "自動シャットダウン: {state}"
  state-enabled: "有効"
  state-disabled: "無効"
  connected: "Velocity に接続済み。"
  players: "現在のプレイヤー数: {count}"
  threshold: "シャットダウンまでの時間: {threshold} 分"
  remaining: "シャットダウンまで残り: {time}"
  time-disabled: "無効"
  time-reset: "リセット済み（プレイヤー参加中）"
  time-remaining: "あと {remaining} 分"
  footer: "-------------------------------"
```
