#!/usr/bin/env sh
# Minimal Gradle wrapper bootstrapper using gradle/gradle-build-action or system gradle
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
echo "Gradle CLI not found; ensure gradle/gradle-build-action is enabled in GitHub Actions." >&2
exit 1
