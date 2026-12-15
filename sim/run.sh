#!/usr/bin/env bash
# Builds the virtual_robot simulator with this repo's TeamCode and opens it.
#
#   sim/run.sh                           open the simulator window
#   sim/run.sh screenshots               save pictures of the UI to doc/media/sim/
#   sim/run.sh screenshots PARK GREED    same, for only the OpModes named
#
# Needs git, curl and a JDK 17 or newer (the repo pins Java 21 in .tool-versions).
set -euo pipefail

SIM_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_DIR="$(dirname "$SIM_DIR")"
BUILD_DIR="$SIM_DIR/build"
VR_DIR="$BUILD_DIR/virtual_robot"
VR_REPO="https://github.com/Beta8397/virtual_robot.git"
VR_COMMIT="168a8a32028f7b1e51a3a767329f193c18b6a911"
JAVAFX_VERSION="21.0.5"
SCREENSHOT_OPMODES="RedOpMode BlueOpMode SoloOpMode PARK RED_SHOOT_GARDEN_DETECT"

cd "$REPO_DIR"

# 1. virtual_robot, pinned to a commit that is known to work with this code.
if [ ! -d "$VR_DIR/.git" ]; then
    git clone --quiet --filter=blob:none "$VR_REPO" "$VR_DIR"
fi
if [ "$(git -C "$VR_DIR" rev-parse HEAD)" != "$VR_COMMIT" ]; then
    git -C "$VR_DIR" fetch --quiet origin
    git -C "$VR_DIR" checkout --quiet "$VR_COMMIT"
fi

# 2. JavaFX (virtual_robot's window toolkit) for this computer.
case "$(uname -s)-$(uname -m)" in
    Linux-aarch64) FX_PLATFORM="linux-aarch64" ;;
    Linux-*) FX_PLATFORM="linux" ;;
    Darwin-arm64) FX_PLATFORM="mac-aarch64" ;;
    Darwin-*) FX_PLATFORM="mac" ;;
    *) echo "sim/run.sh supports Linux and macOS. On Windows, run it in WSL." >&2; exit 1 ;;
esac
FX_DIR="$BUILD_DIR/javafx-$JAVAFX_VERSION-$FX_PLATFORM"
mkdir -p "$FX_DIR"
for module in base graphics controls fxml swing; do
    jar="$FX_DIR/javafx-$module-$JAVAFX_VERSION-$FX_PLATFORM.jar"
    if [ ! -f "$jar" ]; then
        curl -sSfL -o "$jar" \
            "https://repo1.maven.org/maven2/org/openjfx/javafx-$module/$JAVAFX_VERSION/javafx-$module-$JAVAFX_VERSION-$FX_PLATFORM.jar"
    fi
done

# 3. Sources: the simulator, then our TeamCode, then our simulator add-ons (sim/src).
# The stock Pedro tuners are left out because the simulator's Pedro library has no tuning package.
SRC_DIR="$BUILD_DIR/src"
rm -rf "$SRC_DIR" "$BUILD_DIR/classes"
mkdir -p "$SRC_DIR" "$BUILD_DIR/classes"
cp -r "$VR_DIR/Controller/src/." "$SRC_DIR/"
cp -r TeamCode/src/main/java/. "$SRC_DIR/"
rm -rf "$SRC_DIR/org/firstinspires/ftc/teamcode/pedro/procedures" \
       "$SRC_DIR/org/firstinspires/ftc/teamcode/pedro/Tuning.java"
cp -r "$SIM_DIR/src/." "$SRC_DIR/"

# 4. Compile.
CLASSPATH="$(find "$VR_DIR/lib" -name '*.jar' ! -name '*-sources.jar' | tr '\n' ':')"
MODULE_PATH="$(find "$FX_DIR" -name '*.jar' | tr '\n' ':')"
FX_MODULES="javafx.controls,javafx.fxml,javafx.swing"
find "$SRC_DIR" -name '*.java' > "$BUILD_DIR/sources.txt"
javac -nowarn -encoding UTF-8 -d "$BUILD_DIR/classes" \
    -cp "$CLASSPATH" --module-path "$MODULE_PATH" --add-modules "$FX_MODULES" \
    @"$BUILD_DIR/sources.txt" 2>&1 | grep -v '^Note: ' || true
if [ ! -f "$BUILD_DIR/classes/virtual_robot/controller/VirtualRobotApplication.class" ]; then
    echo "Build failed." >&2
    exit 1
fi
(cd "$SRC_DIR" && tar cf - --exclude='*.java' .) | (cd "$BUILD_DIR/classes" && tar xf -)

# 5. Run.
JAVA_RUN=(java -cp "$BUILD_DIR/classes:$CLASSPATH" --module-path "$MODULE_PATH" --add-modules "$FX_MODULES")
if [ "${1:-}" = "screenshots" ]; then
    OUT_DIR="$REPO_DIR/doc/media/sim"
    if [ "$#" -gt 1 ]; then
        SCREENSHOT_OPMODES="${*:2}"
    fi
    # Without a screen (for example on a build server) run inside a virtual X display.
    WRAP=()
    if [ -z "${DISPLAY:-}" ] && [ "$(uname -s)" = "Linux" ]; then
        WRAP=(xvfb-run -a -s "-screen 0 1600x1200x24")
    fi
    # shellcheck disable=SC2086
    ${WRAP[@]+"${WRAP[@]}"} "${JAVA_RUN[@]}" -Dprism.order=sw \
        virtual_robot.screenshot.ScreenshotRunner "$OUT_DIR" $SCREENSHOT_OPMODES
else
    "${JAVA_RUN[@]}" virtual_robot.controller.VirtualRobotApplication
fi
