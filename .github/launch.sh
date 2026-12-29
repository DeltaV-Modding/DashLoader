#!/usr/bin/env bash
# Starts the dev client twice and checks that the second start uses the cache of the first.
set -u
chmod +x gradlew
mkdir -p run
printf 'onboardAccessibility:false\nsoundCategory_master:0.0\nmaxFps:30\n' > run/options.txt

launch() {
  local log=$1 want=$2
  setsid xvfb-run -a ./gradlew runClient --console=plain > "$log" 2>&1 &
  local pid=$!
  for _ in $(seq 1 420); do
    grep -qE "$want|Failed caching|Summoned CrashLoader|Minecraft Crash Report|BUILD FAILED" "$log" && break
    kill -0 $pid 2>/dev/null || break
    sleep 1
  done
  sleep 15
  kill -- -$pid 2>/dev/null; ./gradlew --stop > /dev/null 2>&1; pkill -f devlaunch 2>/dev/null; wait $pid 2>/dev/null
  echo "== $log"
  grep -iE 'dashloader|crash|exception|mixin apply' "$log" | grep -vE '^\s+at ' | cut -c1-260 | sort -u | head -60
  if grep -qE 'Failed caching|Summoned CrashLoader|Minecraft Crash Report' "$log" || ! grep -qE "$want" "$log"; then
    echo "expected: $want"; tail -60 "$log" | cut -c1-260; exit 1
  fi
}

launch launch-1.log 'Saved cache in'
launch launch-2.log 'Minecraft reloaded in'
grep -q 'Loaded cache in' launch-2.log || { echo "the second start did not load the cache"; exit 1; }
