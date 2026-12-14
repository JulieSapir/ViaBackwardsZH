#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/deps build/classes

fetch() {
    dest="build/deps/${1##*/}"
    if [ ! -f "$dest" ]; then
        curl -fsSL "$1" -o "$dest.part"
        mv "$dest.part" "$dest"
    fi
}

fetch https://repo.viaversion.com/com/viaversion/viaversion/5.13.0/viaversion-5.13.0.jar
fetch https://repo.viaversion.com/com/viaversion/viabackwards/5.13.0/viabackwards-5.13.0.jar
fetch https://hub.spigotmc.org/nexus/content/repositories/snapshots/org/spigotmc/spigot-api/1.21.8-R0.1-SNAPSHOT/spigot-api-1.21.8-R0.1-20250930.150928-11-shaded.jar

javac --release 21 -encoding UTF-8 -proc:none -cp 'build/deps/*' \
    -d build/classes src/main/java/vbzh/ViaBackwardsZH.java
jar --create --file build/ViaBackwardsZH.jar -C build/classes . -C src/main/resources .
