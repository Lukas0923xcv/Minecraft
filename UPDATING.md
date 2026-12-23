# Updating the server with one button

Crafty's own **Update Center** button installs the newest
[release](https://github.com/Lukas0923xcv/minecraft/releases) of this pack. Nothing has to be
installed on the Crafty host and no shell command is needed.

## One-time setup in Crafty

You need a superuser account in Crafty, because only superusers see the *Advanced* option.

1. Open the server and go to the **Update Center** tab.
2. Change the dropdown from **Basic** to **Advanced**.
3. **Server Executable Update URL**:

   ```
   https://github.com/Lukas0923xcv/minecraft/releases/latest/download/server.jar
   ```

4. The executable field below it stays `server.jar`. Click **Submit**.
5. Optional: turn on **Alert On New Version**. Crafty then checks every 12 hours and shows
   *New Version Available* in the Update Center.

The *Server Execution Command* on the Config tab stays as it is.

## Updating

Open **Update Center** and click **Update Server**. Crafty then

1. stops the server (players are disconnected),
2. makes a backup with the server's default backup configuration,
3. downloads the new `server.jar` from GitHub,
4. starts the server again if it was running before.

The terminal shows what changed on that start:

```
[pack] installed mods/lithium-fabric-0.26.3+mc26.3.jar
[pack] moved mods/lithium-fabric-0.26.2+mc26.3.jar to pack/old-mods
[pack] Updated pack v1.1.0 -> v1.2.0
```

## What an update changes

| Files | On an update |
|---|---|
| World, whitelist, ops, bans, everything not listed here | never touched |
| `server.properties`, `eula.txt` | created if missing, otherwise never touched |
| `config/` | a file you or a mod changed is kept. If its default changed in the release, the new default is put in `pack/new-config/` for comparison. Unchanged files get the new default |
| Pack mods in `mods/` | replaced by the release's builds. Old builds are moved to `pack/old-mods/` |
| Your own extra mods in `mods/` | kept. After a new Minecraft version, check that they support it |

This happens once, on the first start after `server.jar` changed. If you delete a pack mod, it stays
deleted on restarts and comes back with the next update.

## If something goes wrong

* **The update failed and the server is stopped.** Crafty doesn't start the server again after a failed
  backup or download. Press **Start** to run the old version, then try the update later. A new release
  has no `server.jar` until its build has finished (about 10 minutes, if it was created in the GitHub UI).
* **`Invalid or corrupt jarfile server.jar`**: the download was cut off. Click **Update Server** again.
* **`[pack] Update failed, server NOT started`**: the line says why, usually a full disk or file permissions.
  Fix that and press **Start**; the update continues.
* **Going back**: restore the backup from step 2 in the **Backup** tab. Without a new Minecraft version in
  between, it is enough to set the URL to an older release from v1.1.0 on, for example
  `https://github.com/Lukas0923xcv/minecraft/releases/download/v1.1.0/server.jar`, and click **Update Server**.
  A world that a newer Minecraft version has opened can't go back without the backup.

## How it works

Crafty can only replace the server executable, not `mods/`. So the `server.jar` of each release contains
the whole pack: the Fabric server launcher, all mods and the default configs. Its main class
([`PackLauncher`](launcher/src/main/java/io/github/lukas0923xcv/packlauncher/PackLauncher.java)) checks
the hash of every file, updates the folder and then starts Fabric in the same process. The installed
version is recorded in `pack/installed.txt`. `server.jar.sha256` in the release is what Crafty's version check reads.
