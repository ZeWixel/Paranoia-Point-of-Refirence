#!/bin/sh
set -eu
: "${JAVA_HOME:?Set JAVA_HOME to a JDK}"
: "${FREEJ2ME_CLASSES:?Set FREEJ2ME_CLASSES to compiled FreeJ2ME-Plus classes}"
: "${FREEJ2ME_RESOURCES:?Set FREEJ2ME_RESOURCES to FreeJ2ME-Plus resources}"
ROOT=$(CDPATH= cd -- "$(dirname "$0")/.." && pwd)
cd "$ROOT"
mkdir -p build/emulator-test build/emulator-data
"$JAVA_HOME/bin/javac" -encoding UTF-8 -cp "$FREEJ2ME_CLASSES" -d build/emulator-test tests/emulator/Smoke.java tests/emulator/RoomSmoke.java tests/emulator/CrawlerSmoke.java tests/emulator/ChapterSmoke.java tests/emulator/SideRoomSmoke.java tests/emulator/MetroSmoke.java
cd "$ROOT/build/emulator-data"
"$JAVA_HOME/bin/java" -Djava.awt.headless=true -Dfile.encoding=ISO_8859_1 -cp "$ROOT/build/emulator-test:$FREEJ2ME_CLASSES:$FREEJ2ME_RESOURCES" Smoke "$ROOT/dist/PointOfReference.jar" "$ROOT/build/emulator-data/"
"$JAVA_HOME/bin/java" -Djava.awt.headless=true -Dfile.encoding=ISO_8859_1 -cp "$ROOT/build/emulator-test:$FREEJ2ME_CLASSES:$FREEJ2ME_RESOURCES" RoomSmoke "$ROOT/dist/PointOfReference.jar" "$ROOT/build/emulator-data/"

"$JAVA_HOME/bin/java" -Djava.awt.headless=true -Dfile.encoding=ISO_8859_1 -cp "$ROOT/build/emulator-test:$FREEJ2ME_CLASSES:$FREEJ2ME_RESOURCES" CrawlerSmoke "$ROOT/dist/PointOfReference.jar" "$ROOT/build/emulator-data/"

CHAPTER_DATA=$(mktemp -d "$ROOT/build/chapter-data.XXXXXX")
trap 'rm -rf "$CHAPTER_DATA"' EXIT
"$JAVA_HOME/bin/java" -Djava.awt.headless=true -Dfile.encoding=ISO_8859_1 -cp "$ROOT/build/emulator-test:$FREEJ2ME_CLASSES:$FREEJ2ME_RESOURCES" ChapterSmoke "$ROOT/dist/PointOfReference.jar" "$CHAPTER_DATA/"

"$JAVA_HOME/bin/java" -Djava.awt.headless=true -Dfile.encoding=ISO_8859_1 -cp "$ROOT/build/emulator-test:$FREEJ2ME_CLASSES:$FREEJ2ME_RESOURCES" SideRoomSmoke "$ROOT/dist/PointOfReference.jar" "$ROOT/build/emulator-data/"
"$JAVA_HOME/bin/java" -Djava.awt.headless=true -Dfile.encoding=ISO_8859_1 -cp "$ROOT/build/emulator-test:$FREEJ2ME_CLASSES:$FREEJ2ME_RESOURCES" MetroSmoke "$ROOT/dist/PointOfReference.jar" "$ROOT/build/emulator-data/"
