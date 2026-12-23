# Scripts and Performance tabs for Crafty Controller 4

The Scripts tab is on every server in Crafty. Drag text files into it or write them there, then click Run to send
the commands to the server.

The Performance tab is on servers with this pack's dashboard mod. It shows TPS, tick time, CPU, memory, mobs and
players over time, warns about problems and checks every backup.

Tested with Crafty 4.11.2 (native Linux install) and Minecraft 26.3.

## Install

On the Crafty host:

```sh
curl -fsSL https://raw.githubusercontent.com/Lukas0923xcv/Minecraft/main/crafty/install.sh | sudo bash && sudo systemctl restart crafty
```

The restart stops all Minecraft servers. Stop them in Crafty first. Servers with auto start come back by themselves.

If Crafty is not in `/var/opt/minecraft/crafty/crafty-4`, put the folder in front of `bash`:
`... | sudo CRAFTY=/path/to/crafty-4 bash`.

Run the install command again to get a newer version of the tabs.

## Writing scripts

One command per line, with or without the leading `/`. Empty lines and lines that start with `#` are skipped.
`wait 5` pauses for 5 seconds.

```
# Clean arena
kill @e[type=!player]
time set noon
wait 2
say Arena is ready
```

Every command that works in Crafty's terminal works here, `op`, `whitelist` and `stop` included. A wrong command
does not end the script. Minecraft's answer to each command shows below the list.

The browser sends the lines, so keep the tab open until the script has finished.

`scripts/` has two examples: `test-server-setup.txt` stops time, weather and mob spawning, and
`normal-server-rules.txt` sets those rules back to Minecraft's defaults.

Users need the Commands and Files permissions for a server to see its Scripts tab.

## Choosing the servers

When you upload, write or edit a script, "Available on" sets where it shows up:

- This server only (the default)
- All servers, including new ones: servers you create later have the script too. Only a superuser can pick this.
- Selected servers: tick them in the list

A shared script is one file. An edit changes it on every server, and Delete removes it from every server. To switch
an existing script, click Edit, change "Available on" and save.

Everyone who can see the Scripts tab of a server can run the shared scripts there. Only users with access to all
servers a script is on can edit or delete it.

Scripts for one server are stored in that server's `scripts` folder, so Crafty's backups of the server include them.
Shared scripts are stored in Crafty's `app/config/shared_scripts` folder, which those backups do not cover.

## Performance tab

The graphs need perfdash 1.6.0 or newer. The mod writes one line every 10 seconds to `perfdash/history` in the server
folder and keeps 14 days, and Crafty only reads those files. Load tests are shaded gray and their values stay hidden
until you tick "Show load test values". Users need the Logs permission.

| Warning | When |
|---|---|
| Low TPS | Below 15 for 2 minutes |
| Java memory | More than 90% full for 5 minutes, garbage collections included |
| Machine memory | Less than 5% available for 2 minutes |
| Crash | The server ended with an exit code that is not in its "ignored exits" setting |
| Backup | A backup failed, or the check found damage in it |

Warnings are listed on the page, put a mark on the tab and pop up while Crafty is open. The same warning pops up at
most once an hour. During a load test and for 2 minutes after it, TPS and memory don't warn.

### Backups

After each zip backup, `check_backup.py` reads the file with low priority: checksums, `level.dat` and every chunk. The
page shows the result, and `perfdash/backup-check.json` in the server folder has a copy. It finds damaged files and
chunks, but it can't know about a file that never made it into the zip, other than `server.properties`, `level.dat`
and the chunks as a whole. You can also run it by hand:

```sh
python3 /usr/local/lib/crafty-scripts-tab/check_backup.py BACKUP.zip
```

If the default backup job has no schedule, a button sets one up: daily at 04:00 in the time zone of the machine, the newest 14 are kept, and the
server pauses its own saving during the copy (`save-off`, `save-all flush`, then `save-on`). If Crafty itself is
stopped in the middle of a backup, `save-on` is not sent. Then restart the server or send `save-on` yourself.

## Crafty updates

A Crafty update resets Crafty's files and drops the tabs. The installer adds a step to `crafty.service` that puts them
back each time Crafty starts. If one tab doesn't fit a new Crafty version, it is left out, and Crafty starts with the
other one. The reason is in the log:

```sh
sudo journalctl -u crafty -b | grep " tab:"
```

## Remove

```sh
curl -fsSL https://raw.githubusercontent.com/Lukas0923xcv/Minecraft/main/crafty/install.sh | sudo bash -s -- --remove && sudo systemctl restart crafty
```

The scripts themselves stay where they are (see above), and so do the warnings in `app/config/performance`.
