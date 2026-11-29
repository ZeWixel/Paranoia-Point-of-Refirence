#!/bin/sh
set -eu
# Point JAVA_HOME to a JDK 8 and J2ME_SUITE to the checkout of LLM-J2ME-SUITE.
: "${JAVA_HOME:?Set JAVA_HOME to a JDK 8 directory}"
: "${J2ME_SUITE:?Set J2ME_SUITE to LLM-J2ME-SUITE}"
ROOT=$(CDPATH= cd -- "$(dirname "$0")/.." && pwd)
cd "$ROOT"
LIB="$J2ME_SUITE/uei"
CP="$LIB/cldc11.jar:$LIB/midp21.jar:$LIB/jsr184.jar:$LIB/jsr135.jar"
rm -rf build dist
mkdir -p build/classes dist
find src -name '*.java' | sort > build/sources.txt
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 1.3 -target 1.3 -bootclasspath "$CP" -d build/classes @build/sources.txt
cat > build/proguard.pro <<PRO
-injars $ROOT/build/classes
-outjars $ROOT/build/verified.jar
-libraryjars $LIB/cldc11.jar
-libraryjars $LIB/midp21.jar
-libraryjars $LIB/jsr184.jar
-libraryjars $LIB/jsr135.jar
-dontshrink
-dontoptimize
-dontobfuscate
-microedition
-dontnote
-keep public class home.Main { *; }
PRO
"$JAVA_HOME/bin/java" -jar "$J2ME_SUITE/libs/proguard.jar" @build/proguard.pro
(cd build/classes && "$JAVA_HOME/bin/jar" xf ../verified.jar)
cat > build/MANIFEST.MF <<MANIFEST
Manifest-Version: 1.0
MIDlet-Name: Paranoia Point of Reference
MIDlet-Version: 0.1.0
MIDlet-Vendor: Community
MIDlet-1: Point of Reference, /icon.png, home.Main
MicroEdition-Configuration: CLDC-1.1
MicroEdition-Profile: MIDP-2.0
MANIFEST
"$JAVA_HOME/bin/jar" cfm dist/PointOfReference.jar build/MANIFEST.MF -C build/classes . -C res .
SIZE=$(wc -c < dist/PointOfReference.jar | tr -d ' ')
cat > dist/PointOfReference.jad <<JAD
MIDlet-Name: Paranoia Point of Reference
MIDlet-Version: 0.1.0
MIDlet-Vendor: Community
MIDlet-1: Point of Reference, /icon.png, home.Main
MIDlet-Jar-URL: PointOfReference.jar
MIDlet-Jar-Size: $SIZE
MicroEdition-Configuration: CLDC-1.1
MicroEdition-Profile: MIDP-2.0
JAD
printf 'Built dist/PointOfReference.jar and .jad\n'
