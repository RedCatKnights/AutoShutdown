# AutoShutdown
This is a Spigot/Paper plugin that periodically monitors the number of online players on the Velocity proxy and automatically shuts down the server if the number of players remains at zero for a set period of time.

---
> ⚠️ **[Important Notice]**
> This code was created and tested for my own personal environment. Regarding future updates, bug reports, and fix requests, I may or may not address them when I feel like it (essentially unmaintained). If you happen to have any bug reports or questions, feel free to open a GitHub Issue—though I can only promise to look into them when I feel like it. This is released "as-is" primarily as a personal "memo / backup" or for anyone looking for a similar lightweight solution, so please keep that in mind before using.
---
## 🤖 Note on Development
The code for this plugin was created with the support of AI (Gemini). While I have basic programming knowledge, writing code completely from scratch is difficult, so I am very grateful for the AI's assistance.

---

## ✨ Features
* **Network-Wide Player Monitoring:** Queries the Velocity proxy directly via Server List Ping (TCP socket) to retrieve the total online player count across all connected servers, preventing premature shutdowns while players are active on other backend servers.
* **Safe Server Shutdown:** Automatically executes `save-all` before calling `Bukkit.shutdown()` once the empty-server threshold is reached.
* **Runtime Toggle & Reload:** Pause/resume automatic shutdown monitoring or reload configuration files directly from the server console without restarting.
* **Fully Externalized Messages:** All console logs, command outputs, and status messages are customizable in `languages.yml`.

## 📋 Requirements
* **Server Software:** Spigot / Paper `1.13` or later
* **Java:** Java `8` or later
* **Proxy:** Velocity (accessible via TCP ping from the backend server)

## 💻 Commands
All commands are **console-only** (alias: `/as`).

| Command | Description |
| :--- | :--- |
| `/autoshutdown` or `/autoshutdown help` | Displays the list of available commands. |
| `/autoshutdown status` | Displays the current auto-shutdown state (`ENABLED`/`DISABLED`), Velocity connection status, current online player count, and remaining time until shutdown. |
| `/autoshutdown reload` | Reloads `config.yml` and `languages.yml`, resets the idle counter, and restarts the monitoring task. |
| `/autoshutdown auto [true\|false]` | Enables (`true`), disables (`false`), or toggles (no argument) automatic shutdown monitoring and resets the idle counter. |

## ⚙️ Configuration

### `config.yml`
```yaml
# Please configure the IP address and port for velocity.
velocity:
  ip: "127.0.0.1"
  port: 25565

# How many minutes after the number of players on all servers reaches zero should the servers be shut down?
# Default is 10 minutes.
shutdown-delay-minutes: 10
```

### `languages.yml`
Generated automatically in `plugins/AutoShutdown/languages.yml` on first startup. You can customize all messages and placeholders (`{threshold}`, `{state}`, `{count}`, `{time}`, `{remaining}`).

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
