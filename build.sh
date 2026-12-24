#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/main build/test jars
javac --release 17 -encoding UTF-8 -cp 'libs/heroes_task_lib-1.0-SNAPSHOT.jar' -d build/main src/programs/*.java
jar --create --file jars/obf.jar -C build/main programs
javac --release 17 -encoding UTF-8 -cp 'libs/heroes_task_lib-1.0-SNAPSHOT.jar:jars/obf.jar' -d build/test tests/Checks.java
java -cp 'libs/heroes_task_lib-1.0-SNAPSHOT.jar:jars/obf.jar:build/test' Checks
