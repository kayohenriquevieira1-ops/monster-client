#!/bin/bash
# Runs the client on a virtual screen and performs the mouse actions the test mod asks for.
cd "$(dirname "$0")/../.." || exit 1
mkdir -p run/smoke-out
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
timeout 900 gradle runClient -Psmoke --no-daemon 2>&1 | tee run/smoke.log
kill $helper
