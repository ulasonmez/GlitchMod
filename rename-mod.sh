#!/usr/bin/env bash
# rename-mod.sh — Renames the BaseForgeMod template to a new mod project.
#
# Usage (run from the project root):
#   ./rename-mod.sh GiantItems
#
# The script derives everything from the one argument:
#   GiantItems  →  id: giantitems  |  name: Giant Items  |  pkg: co.blumeplugins.giantitems
#
# Author stays: blumeplugins

set -euo pipefail

# ── Argument validation ───────────────────────────────────────────────────────
if [[ -z "${1:-}" ]]; then
  echo "Usage: $0 <PascalCaseName>  e.g.  $0 GiantItems"
  exit 1
fi

# Must be run from project root (where gradle.properties lives)
if [[ ! -f "gradle.properties" ]]; then
  echo "ERROR: Run this script from the project root directory."
  exit 1
fi

# ── Derive names ──────────────────────────────────────────────────────────────
NEW_CLASS="$1"                                                         # GiantItems
NEW_ID="$(echo "$NEW_CLASS" | tr '[:upper:]' '[:lower:]')"             # giantitems
NEW_NAME="$(echo "$NEW_CLASS" | sed 's/\([A-Z]\)/ \1/g' | sed 's/^ //')"  # Giant Items
NEW_PKG="co.blumeplugins.${NEW_ID}"                                    # co.blumeplugins.giantitems

OLD_CLASS="BaseForgeMod"
OLD_ID="baseforgemod"
OLD_NAME="Base Forge Mod"
OLD_PKG="co.blumeplugins.${OLD_ID}"

JAVA_SRC="src/main/java"
OLD_SRC="${JAVA_SRC}/co/blumeplugins/${OLD_ID}"
NEW_SRC="${JAVA_SRC}/co/blumeplugins/${NEW_ID}"

echo "==> Renaming: ${OLD_CLASS} -> ${NEW_CLASS}"
echo "    mod_id   : ${OLD_ID} -> ${NEW_ID}"
echo "    mod_name : ${OLD_NAME} -> ${NEW_NAME}"
echo "    package  : ${OLD_PKG} -> ${NEW_PKG}"
echo ""

# ── 1. gradle.properties ─────────────────────────────────────────────────────
echo "[1/6] Updating gradle.properties..."
sed -i \
  -e "s|^mod_id=${OLD_ID}|mod_id=${NEW_ID}|" \
  -e "s|^mod_name=${OLD_NAME}|mod_name=${NEW_NAME}|" \
  -e "s|^mod_group_id=${OLD_PKG}|mod_group_id=${NEW_PKG}|" \
  -e "s|^mod_description=.*|mod_description=${NEW_NAME} mod by blumeplugins.|" \
  gradle.properties

# ── 2. Move Java source directory ────────────────────────────────────────────
echo "[2/6] Moving Java source tree..."
if [[ ! -d "$OLD_SRC" ]]; then
  echo "ERROR: Expected source directory not found: $OLD_SRC"
  exit 1
fi
mv "$OLD_SRC" "$NEW_SRC"

# ── 3. Rename main class file ─────────────────────────────────────────────────
echo "[3/6] Renaming main class file..."
OLD_MAIN="${NEW_SRC}/${OLD_CLASS}.java"
NEW_MAIN="${NEW_SRC}/${NEW_CLASS}.java"
[[ -f "$OLD_MAIN" ]] && mv "$OLD_MAIN" "$NEW_MAIN"

# ── 4. Update all Java source files ──────────────────────────────────────────
echo "[4/6] Patching Java sources..."
find "$NEW_SRC" -name "*.java" | while IFS= read -r f; do
  sed -i \
    -e "s|${OLD_PKG}|${NEW_PKG}|g" \
    -e "s|\b${OLD_CLASS}\b|${NEW_CLASS}|g" \
    -e "s|\"${OLD_ID}\"|\"${NEW_ID}\"|g" \
    "$f"
done

# ── 5. Rename asset / data resource folders ───────────────────────────────────
echo "[5/6] Renaming resource folders..."
for dir in \
    "src/main/resources/assets" \
    "src/main/resources/data" \
    "src/generated/resources/assets" \
    "src/generated/resources/data"; do
  if [[ -d "${dir}/${OLD_ID}" ]]; then
    mv "${dir}/${OLD_ID}" "${dir}/${NEW_ID}"
  fi
done

# ── 6. Patch mod ID inside JSON resource files ────────────────────────────────
echo "[6/6] Patching JSON resource files..."
for res_root in "src/main/resources" "src/generated/resources"; do
  if [[ -d "$res_root" ]]; then
    find "$res_root" -name "*.json" | while IFS= read -r f; do
      sed -i "s|${OLD_ID}|${NEW_ID}|g" "$f"
    done
  fi
done

echo ""
echo "==> Done!  Project is now '${NEW_NAME}' (id: ${NEW_ID})"
echo ""
echo "    Next steps:"
echo "    1. Reimport / sync the Gradle project in your IDE."
echo "    2. Add textures at:"
echo "       src/main/resources/assets/${NEW_ID}/textures/item/<item>.png"
echo "       src/main/resources/assets/${NEW_ID}/textures/block/<block>.png"
echo "    3. Run datagen when ready:  ./gradlew runData"
