#!/bin/bash
# Installs the Scripts and Performance tabs for Crafty Controller 4 (native install with
# crafty.service). Run as root. "--remove" takes them out again.
set -euo pipefail

SOURCE="${SOURCE:-https://raw.githubusercontent.com/Lukas0923xcv/Minecraft/main/crafty}"
CRAFTY="${CRAFTY:-/var/opt/minecraft/crafty/crafty-4}"
LIB=/usr/local/lib/crafty-scripts-tab
FILES=(
    apply_scripts_tab.py server_scripts.html shared_scripts.py server_performance.html
    performance_api.py performance_monitor.py check_backup.py
)
DROPIN=/etc/systemd/system/crafty.service.d/scripts-tab.conf

main() {
    if [ "$(id -u)" -ne 0 ]; then
        echo "Run this with sudo." >&2
        exit 1
    fi
    if [ ! -f "$CRAFTY/app/classes/web/panel_handler.py" ]; then
        echo "No Crafty found in $CRAFTY." >&2
        exit 1
    fi

    if [ "${1:-}" = "--remove" ]; then
        python3 "$LIB/apply_scripts_tab.py" "$CRAFTY" --remove
        rm -f "$DROPIN"
        rm -rf "$LIB"
        systemctl daemon-reload
        echo "Restart Crafty to finish: sudo systemctl restart crafty"
        return
    fi

    local tmp
    tmp="$(mktemp -d)"
    # shellcheck disable=SC2064
    trap "rm -rf '$tmp'" EXIT
    for file in "${FILES[@]}"; do
        curl -fsSL "$SOURCE/$file" -o "$tmp/$file"
    done

    install -d -m 755 "$LIB" "$(dirname "$DROPIN")"
    for file in "${FILES[@]}"; do
        install -m 644 "$tmp/$file" "$LIB/"
    done
    python3 "$LIB/apply_scripts_tab.py" "$CRAFTY"

    # The leading "-" lets Crafty start even if a tab can't be added.
    cat > "$DROPIN" <<UNIT
[Service]
ExecStartPre=-/usr/bin/python3 $LIB/apply_scripts_tab.py $CRAFTY
UNIT
    systemctl daemon-reload
    echo "Restart Crafty to see the tabs: sudo systemctl restart crafty"
}

main "$@"
