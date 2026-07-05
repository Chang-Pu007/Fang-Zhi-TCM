#!/bin/sh
# 优先使用本地 Gradle，否则回退到 wrapper 下载
GRADLE_HOME=/workspace/tools/gradle8
if [ -x "$GRADLE_HOME/bin/gradle" ]; then
    exec "$GRADLE_HOME/bin/gradle" "$@"
else
    echo "本地 Gradle 未找到，请运行 ./gradlew.sh 或配置 GRADLE_HOME"
    exit 1
fi
