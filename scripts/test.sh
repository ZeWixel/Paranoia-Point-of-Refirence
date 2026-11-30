#!/bin/sh
set -eu
: "${JAVA_HOME:?Set JAVA_HOME to a JDK}"
ROOT=$(CDPATH= cd -- "$(dirname "$0")/.." && pwd)
cd "$ROOT"
mkdir -p build/tests
"$JAVA_HOME/bin/javac" -encoding UTF-8 -d build/tests tests/java/javax/microedition/rms/RecordStore.java src/com/HUDInfo.java src/com/CampaignSave.java tests/java/com/CampaignSaveTest.java src/com/PickupRules.java src/com/Magazine.java tests/java/com/PickupRulesTest.java src/com/FrameClock.java tests/java/com/FrameClockTest.java src/com/Scenario.java tests/java/com/ScenarioTest.java src/com/ExitGate.java tests/java/com/ExitGateTest.java src/com/DoorMotion.java tests/java/com/DoorMotionTest.java src/com/ShotGeometry.java tests/java/com/ShotGeometryTest.java src/com/DialogueQueue.java tests/java/com/DialogueQueueTest.java src/com/TextLayout.java tests/java/com/TextLayoutTest.java src/com/MessageLayout.java tests/java/com/MessageLayoutTest.java src/com/EnemySpawn.java tests/java/com/EnemySpawnTest.java
"$JAVA_HOME/bin/java" -cp build/tests com.CampaignSaveTest
"$JAVA_HOME/bin/java" -cp build/tests com.PickupRulesTest
"$JAVA_HOME/bin/java" -cp build/tests com.FrameClockTest
"$JAVA_HOME/bin/java" -cp build/tests com.ScenarioTest
"$JAVA_HOME/bin/java" -cp build/tests com.ExitGateTest
"$JAVA_HOME/bin/java" -cp build/tests com.DoorMotionTest
"$JAVA_HOME/bin/java" -cp build/tests com.ShotGeometryTest
"$JAVA_HOME/bin/java" -cp build/tests com.DialogueQueueTest
"$JAVA_HOME/bin/java" -cp build/tests com.TextLayoutTest
"$JAVA_HOME/bin/java" -cp build/tests com.MessageLayoutTest
"$JAVA_HOME/bin/java" -cp build/tests com.EnemySpawnTest
python3 tests/check_story.py
python3 tests/check_triggers.py
python3 tests/check_test_room.py

python3 tests/check_crawler.py

python3 tests/check_lab_entry.py
python3 tests/check_metro_level.py

python3 tests/check_thin_zombie.py

python3 tests/check_classic_zombie.py
