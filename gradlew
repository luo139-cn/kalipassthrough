#!/bin/sh
# Gradle wrapper 占位脚本（无 wrapper jar 时的兜底）
exec gradle "$@"
