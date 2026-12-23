#!/usr/bin/env bash
# Prints the files a release attaches for one Minecraft version, one path per line, as the build writes them:
#
#   tools/release/release-files.sh 1.21.1     the NeoForge and Fabric jars and the API jar with its sources
#   tools/release/release-files.sh 1.20.1     the Forge and Fabric jars and the 1.20.1 API jar with its sources
#
# The mod jars are mcheli-revived-<mod_version>-<jar_classifier_prefix><loader>.jar and the API jars
# <api_artifact_id>-<api_version>[-sources].jar, with mod_version and api_version from gradle.properties and the
# rest from versions/<mc>.properties. 1.21.1 keeps the names of its first releases (-neoforge, -fabric): addon builds
# download them by file name (docs/RELEASING.md). With --check it fails, naming them, when any is missing.
# MOD_VERSION overrides mod_version (nightly builds).
set -euo pipefail

root=$(cd "$(dirname "$0")/../.." && pwd)
check=false
if [ "${1:-}" = "--check" ]; then
  check=true
  shift
fi
mc=${1:?usage: release-files.sh [--check] <minecraft version>}
versions="$root/versions/$mc.properties"
[ -f "$versions" ] || { echo "release-files.sh: there is no versions/$mc.properties" >&2; exit 1; }

prop() { grep "^$1=" "$2" | head -n 1 | cut -d= -f2- | tr -d '\r'; }
mod_version=${MOD_VERSION:-$(prop mod_version "$root/gradle.properties")}
api_version=$(prop api_version "$root/gradle.properties")
prefix=$(prop jar_classifier_prefix "$versions")
api_artifact=$(prop api_artifact_id "$versions")
loaders=$(prop loaders "$versions")

files=()
IFS=',' read -ra names <<< "$loaders"
for loader in "${names[@]}"; do
  loader=$(echo "$loader" | tr -d ' ')
  files+=("$loader/build/$mc/libs/mcheli-revived-$mod_version-$prefix$loader.jar")
done
files+=("api/build/$mc/libs/$api_artifact-$api_version.jar" "api/build/$mc/libs/$api_artifact-$api_version-sources.jar")

missing=0
for file in "${files[@]}"; do
  if $check && [ ! -f "$root/$file" ]; then
    echo "Missing release file: $file" >&2
    missing=1
  fi
  echo "$file"
done
exit "$missing"
