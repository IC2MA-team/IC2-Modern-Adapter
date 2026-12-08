#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
GENERATIONS="$ROOT/build-config/generations.properties"
TARGETS="$ROOT/build-config/targets.properties"
COMMON="$ROOT/build-config/common.properties"
OUT="$ROOT/build/libs"
property() {
    awk -v key="$2" 'index($0, key "=")==1 {print substr($0,length(key)+2); exit}' "$1"
}
case "${1:-build}" in
    build|buildAndCollect) COLLECTOR=buildAndCollect ;;
    assemble) COLLECTOR=assembleAndCollect ;;
    *) echo "Usage: $0 [build|assemble]" >&2; exit 2 ;;
esac
FAMILIES=$(property "$GENERATIONS" generations | tr ',' ' ')
TARGET_LIST=$(property "$TARGETS" targets | tr ',' ' ')
ARCHIVE_NAME=$(property "$COMMON" common.mod.archive_name)
MOD_VERSION=$(property "$COMMON" common.mod.version)
rm -rf "$OUT"
mkdir -p "$OUT"
for family in $FAMILIES; do
    family_dir="$ROOT/$(property "$GENERATIONS" "generation.$family.root")"
    rm -rf "$family_dir/build/libs"
    echo "==> Building $family family"
    (cd "$family_dir" && ./gradlew "$COLLECTOR" --no-daemon)
    for target in $TARGET_LIST; do
        [ "$(property "$TARGETS" "target.$target.build.generation")" = "$family" ] || continue
        artifact="$family_dir/build/libs/$ARCHIVE_NAME-$MOD_VERSION+$target.jar"
        [ -f "$artifact" ] || { echo "Missing release artifact: $artifact" >&2; exit 1; }
        cp "$artifact" "$OUT/"
    done
done
echo "==> Collected artifacts:"
for jar in "$OUT"/*.jar; do printf '    %s\n' "${jar##*/}"; done
