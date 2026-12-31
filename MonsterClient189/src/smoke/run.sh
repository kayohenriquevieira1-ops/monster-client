#!/bin/bash
# Runs the client on a virtual screen and performs the mouse actions the test mod asks for.
cd "$(dirname "$0")/../.." || exit 1
mkdir -p run/smoke-out run/config
# Forge's animated loading screen can freeze on a virtual display.
printf 'enabled=false\n' > run/config/splash.properties
printf 'guiScale:2\npauseOnLostFocus:false\nsoundCategory_master:0.0\n' > run/options.txt
(
  while true; do
    if [ -f run/smoke-out/cmd ]; then
      read -r action a b c d < run/smoke-out/cmd
      rm -f run/smoke-out/cmd
      win=$(xdotool search --name '^Minecraft' | head -n 1)
      echo "smoke command: $action $a $b $c $d (window $win)"
      case "$action" in
        CLICKS) for i in $(seq 1 12); do xdotool click 1; sleep 0.04; xdotool click 3; sleep 0.04; done ;;
        WHEELUP) xdotool mousemove --window "$win" "$a" "$b"; for i in 1 2 3; do sleep 0.2; xdotool click 4; done ;;
        DRAG) xdotool mousemove --window "$win" "$a" "$b"; sleep 0.3; xdotool mousedown 1; sleep 0.3
              xdotool mousemove --window "$win" $(( (a + c) / 2 )) $(( (b + d) / 2 )); sleep 0.3
              xdotool mousemove --window "$win" "$c" "$d"; sleep 0.3; xdotool mouseup 1 ;;
      esac
    fi
    sleep 0.05
  done
) &
helper=$!
# If the game freezes, record where.
(
  sleep 240
  pid=$(jps -l | grep -i GradleStart | awk '{print $1}' | head -n 1)
  [ -n "$pid" ] && { echo '=== THREAD DUMP ==='; jstack "$pid" | grep -A25 '"Client thread"\|"Server thread"'; } | tee run/threads.txt
) &
dumper=$!
timeout 600 gradle runClient -Psmoke --no-daemon 2>&1 | tee run/smoke.log
kill $helper $dumper 2>/dev/null
cat run/threads.txt 2>/dev/null
grep -E 'identified [0-9]+ mods' run/smoke.log
grep -iE 'monster|coremod|candidate' run/logs/fml-client-latest.log | head -n 60
true
