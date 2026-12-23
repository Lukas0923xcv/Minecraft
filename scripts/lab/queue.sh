#!/bin/bash
# queue.sh cpus job:mode ...
c=$1; shift; cd "$(dirname "$(readlink -f "$0")")"; out=${MC_LAB:-/tmp/mc-lab}/out/results.txt; mkdir -p "$(dirname "$out")"
for j in "$@"; do IFS=: read -r s n m <<<"$j"; timeout 500 python3 $s.py $n $m $c 2>&1 | grep --line-buffered -v ERRORS >> "$out"; done; echo "queue $c done" >> "$out"
