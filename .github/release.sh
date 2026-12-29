#!/usr/bin/env bash
# Starts the finished jar in a normal game, once to write the cache and once to load it.
# usage: release.sh <loader:version> <jar>   e.g. forge:1.20.1-47.4.32
set -u
spec=$1 jar=$2 name=${1%%:*} work=$PWD/release-${1%%:*}
mkdir -p "$work/mods"
cp "$jar" "$work/mods/"
# .github/mods.txt: download links of mods this version needs, .github/release.env: other log lines to wait for
[ -f .github/mods.txt ] && (cd "$work/mods" && xargs -n1 curl -sfLO < "$OLDPWD/.github/mods.txt")
[ -f .github/release.env ] && . .github/release.env
printf 'onboardAccessibility:false\nsoundCategory_master:0.0\nmaxFps:30\n' > "$work/options.txt"

start() {
  local log=release-$name-$1.log want=$2
  # version 4 of the launcher fails on NeoForge installers, version 5 has other arguments
  local dir=(--main-dir "$HOME/mc" --work-dir "$work" start)
  [ "$name" = neoforge ] && dir=(--main-dir "$HOME/mc" start --mc-dir "$work")
  setsid xvfb-run -a portablemc "${dir[@]}" "$spec" -u Dev > "$log" 2>&1 &
  local pid=$!
  for _ in $(seq 1 480); do
    grep -qE "$want|Failed caching|Summoned CrashLoader|Crash Report" "$log" && break
    kill -0 $pid 2>/dev/null || break
    sleep 1
  done
  sleep "$3" # late crashes count too
  kill -- -$pid 2>/dev/null; sleep 2; pkill -9 -f "$work" 2>/dev/null; wait $pid 2>/dev/null
  echo "== $log"
  if grep -qE 'Failed caching|Summoned CrashLoader|Crash Report' "$log" || ! grep -qE "$want" "$log"; then
    grep -E 'Caused by|Mixin apply|InvalidInjection|Exception:|DashLoader' "$log" | cut -c1-300 | awk '!s[$0]++' | head -40
    echo "expected: $want"; tail -40 "$log" | cut -c1-260; exit 1
  fi
  grep -E 'Saved cache in|Created cache in|Loaded cache in|Loaded DashLoader|reloaded in' "$log" | cut -c1-200
}

start 1 "${SAVED:-Saved cache in|Created cache in}" 10
start 2 "${LOADED:-Loaded cache in|Loaded DashLoader in}" 40
