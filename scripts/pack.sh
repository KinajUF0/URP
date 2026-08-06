#!/usr/bin/env bash
# Builds every plugin in src/ and lays it out the way CounterStrikeSharp expects:
#   dist/addons/counterstrikesharp/plugins/<PluginName>/<PluginName>.dll
# The resulting dist/ folder can be copied straight into the server's game/csgo directory.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CONFIGURATION="${1:-Release}"
OUT="$ROOT/dist/addons/counterstrikesharp/plugins"

rm -rf "$ROOT/dist"
mkdir -p "$OUT"

for project in "$ROOT"/src/*/*.csproj; do
    name="$(basename "$(dirname "$project")")"
    echo "==> building $name ($CONFIGURATION)"
    dotnet publish "$project" -c "$CONFIGURATION" -o "$OUT/$name" --nologo
    rm -f "$OUT/$name"/*.pdb
done

cd "$ROOT/dist"
zip -qr "$ROOT/dist/urp-plugins.zip" addons
echo "==> $ROOT/dist/urp-plugins.zip"
