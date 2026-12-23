# Scripts tab for Crafty Controller 4

Adds a Scripts tab to every server in Crafty. Drag text files into it or write them there, then click Run to send
the commands to the server. Tested with Crafty 4.11.2 (native Linux install) and Minecraft 26.3.

## Install

On the Crafty host:

```sh
curl -fsSL https://raw.githubusercontent.com/Lukas0923xcv/Minecraft/main/crafty/install.sh | sudo bash && sudo systemctl restart crafty
```

The restart stops all Minecraft servers. Stop them in Crafty first. Servers with auto start come back by themselves.

If Crafty is not in `/var/opt/minecraft/crafty/crafty-4`, put the folder in front of `bash`:
`... | sudo CRAFTY=/path/to/crafty-4 bash`.

Run the install command again to get a newer version of the tab.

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

## Crafty updates

A Crafty update resets Crafty's files and drops the tab. The installer adds a step to `crafty.service` that puts it
back each time Crafty starts. If a new Crafty version is too different, that step changes nothing and Crafty starts
without the tab. The reason is in the log:

```sh
sudo journalctl -u crafty -b | grep "Scripts tab"
```

## Remove

```sh
curl -fsSL https://raw.githubusercontent.com/Lukas0923xcv/Minecraft/main/crafty/install.sh | sudo bash -s -- --remove && sudo systemctl restart crafty
```

The scripts themselves stay where they are (see above).
