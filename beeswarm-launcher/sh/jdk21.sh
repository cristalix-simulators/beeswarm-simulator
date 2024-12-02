#!/bin/bash

cd "${WORKING_DIRECTORY}" || return;

while getopts d:s: flag
do
    case "${flag}" in
        s) file=${OPTARG};;
        *) echo "Invalid parameter was provided!"; exit;
    esac
done

randomPort() {
    echo $(shuf -i 30000-33000 -n 1)
}

port=$(randomPort)
while netstat -an | grep -q "$port"; do
    port=$(randomPort)
done

chmod +r "$file"
while IFS='=' read -r key value; do
    if [[ ! $key =~ ^# && -n $key ]]; then
		if [ "$key" = "true" ] || [ "$key" = "false" ]; then
			export "$key='$value'"
		else
			export "$key=$value"
		fi
    fi
done < "$file"

cd "${WORKING_DIRECTORY}" || echo "Could not cd to ${WORKING_DIRECTORY}"

/usr/java21/jdk-21/bin/java --enable-preview \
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
    --add-opens java.management/sun.management=ALL-UNNAMED \
    --add-opens java.base/java.lang=ALL-UNNAMED \
    --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
    --add-opens java.base/java.io=ALL-UNNAMED \
    --add-exports java.base/sun.nio.ch=ALL-UNNAMED \
    --add-exports jdk.unsupported/sun.misc=ALL-UNNAMED \
    -Xms"${MEMORY}" -Xmx"${MEMORY}" \
    -cp "${JAR}" "${MAIN_CLASS}" \
    --port "${port}"

    bash