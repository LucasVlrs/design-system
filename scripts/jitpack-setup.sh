#!/usr/bin/env bash
set -euo pipefail

sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$sdk_root" ]]; then
  echo "Android SDK not found." >&2
  exit 1
fi

if [[ -x "$sdk_root/cmdline-tools/latest/bin/sdkmanager" ]]; then
  sdkmanager="$sdk_root/cmdline-tools/latest/bin/sdkmanager"
elif command -v sdkmanager >/dev/null 2>&1; then
  sdkmanager="$(command -v sdkmanager)"
else
  echo "sdkmanager not found." >&2
  exit 1
fi

"$sdkmanager" "platforms;android-37.0" "build-tools;36.0.0"
