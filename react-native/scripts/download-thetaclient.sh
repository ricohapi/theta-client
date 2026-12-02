#!/bin/bash
# Download THETAClient.xcframework.zip released on GitHub, which is the same file as the binary target
# in Package.swift (Swift Package Manager), and extract it to react-native/frameworks.
# The extracted THETAClient.xcframework is bundled in the npm package and used by vendored_frameworks
# in theta-client-react-native.podspec, so that apps need no additional setup for THETAClient.
set -e

CURRENT=$(cd "$(dirname "$0")"; pwd)
RN_ROOT=$(cd "$CURRENT/.."; pwd)
PACKAGE_SWIFT="$RN_ROOT/../Package.swift"
DEST="$RN_ROOT/frameworks"
STAMP="$DEST/.checksum"

if [ ! -f "$PACKAGE_SWIFT" ]; then
    echo "Package.swift not found: $PACKAGE_SWIFT"
    exit 1
fi

URL=$(sed -n 's/.*url: "\(https:[^"]*THETAClient\.xcframework\.zip\)".*/\1/p' "$PACKAGE_SWIFT")
CHECKSUM=$(sed -n 's/.*checksum: "\([0-9a-f]\{64\}\)".*/\1/p' "$PACKAGE_SWIFT")
if [ -z "$URL" ] || [ -z "$CHECKSUM" ]; then
    echo "url or checksum of THETAClient.xcframework.zip is not set in Package.swift"
    exit 1
fi

if [ -d "$DEST/THETAClient.xcframework" ] && [ "$(cat "$STAMP" 2>/dev/null)" = "$CHECKSUM" ]; then
    echo "THETAClient.xcframework is up to date"
    exit 0
fi

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
ZIP="$TMP/THETAClient.xcframework.zip"

echo "download $URL"
curl -fsSL -o "$ZIP" "$URL"

if command -v shasum >/dev/null 2>&1; then
    ACTUAL=$(shasum -a 256 "$ZIP" | cut -d ' ' -f 1)
else
    ACTUAL=$(sha256sum "$ZIP" | cut -d ' ' -f 1)
fi
if [ "$ACTUAL" != "$CHECKSUM" ]; then
    echo "checksum mismatch: expected $CHECKSUM, actual $ACTUAL"
    exit 1
fi

rm -rf "$DEST"
mkdir -p "$DEST"
unzip -q "$ZIP" -d "$DEST"
echo "$CHECKSUM" > "$STAMP"

echo "extracted to $DEST/THETAClient.xcframework"
