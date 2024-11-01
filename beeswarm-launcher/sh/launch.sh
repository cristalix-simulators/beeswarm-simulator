#!/bin/bash

while getopts n:a:p: flag
do
    case "${flag}" in
        n) windowName=${OPTARG};;
        a) attachToSession=${OPTARG};;
        p) path=${OPTARG};;
        *) echo "Invalid parameter was provided!"; exit;
    esac
done

if [ -z "$windowName" ] || [ -z "$path" ]; then
  echo "Not all required variables are set!"
  exit
fi

cd "$path" || exit

launcherSessionName="launcher"

if ! tmux has-session -t $launcherSessionName 2>/dev/null; then
  tmux new-session -d -t $launcherSessionName
fi

sleep 3

if tmux has-session -t "$launcherSessionName:$windowName" 2>/dev/null; then
  tmux kill-window -t "$launcherSessionName:$windowName"
fi

sleep 3

tmux set -g mouse on

tmux new-window -t $launcherSessionName -n "$windowName" "/usr/java21/jdk-21/bin/java --enable-preview \
    -XX:+UseG1GC \
    -XX:+ParallelRefProcEnabled \
    -XX:MaxGCPauseMillis=200 \
    -XX:+UnlockExperimentalVMOptions \
    -XX:+DisableExplicitGC \
    -XX:+AlwaysPreTouch \
    -XX:G1NewSizePercent=30 \
    -XX:G1MaxNewSizePercent=40 \
    -XX:G1HeapRegionSize=8M \
    -XX:G1ReservePercent=20 \
    -XX:G1HeapWastePercent=5 \
    -XX:G1MixedGCCountTarget=4 \
    -XX:InitiatingHeapOccupancyPercent=15 \
    -XX:G1MixedGCLiveThresholdPercent=90 \
    -XX:G1RSetUpdatingPauseTimePercent=5 \
    -XX:SurvivorRatio=32 \
    -XX:+PerfDisableSharedMem \
    -XX:MaxTenuringThreshold=1 \
    -Dusing.aikars.flags=https://mcflags.emc.gs \
    -Daikars.new.flags=true \
    --add-opens java.base/java.util.concurrent.atomic=ALL-UNNAMED \
    --add-opens java.logging/java.util.logging=ALL-UNNAMED \
    --add-opens java.base/java.lang.ref=ALL-UNNAMED \
    --add-opens java.base/java.security=ALL-UNNAMED \
    --add-opens java.base/java.net=ALL-UNNAMED \
    --add-opens java.base/java.util.concurrent.locks=ALL-UNNAMED \
    --add-opens java.base/java.security.cert=ALL-UNNAMED \
    --add-opens java.base/java.util=ALL-UNNAMED \
    --add-opens java.base/java.lang.invoke=ALL-UNNAMED \
    --add-opens java.base/jdk.internal.access=ALL-UNNAMED \
    --add-opens java.base/jdk.internal.misc=ALL-UNNAMED \
    --add-opens java.base/java.time=ALL-UNNAMED \
    --add-opens java.base/java.lang=ALL-UNNAMED \
    --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
    --add-opens java.base/java.io=ALL-UNNAMED \
    --add-exports java.base/sun.nio.ch=ALL-UNNAMED \
    --add-exports jdk.unsupported/sun.misc=ALL-UNNAMED \
    -Xms128m -Xms128m \
    -cp beeswarm-launcher.jar dev.matswuuu.beeswarm.launcher.Main"

if [ "$attachToSession" = "true" ]; then
  tmux attach-session -t "$launcherSessionName:$windowName"
fi