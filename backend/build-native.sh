#!/usr/bin/env bash
# Week 3: ahead-of-time compile the backend into a standalone binary.
# Needs a GraalVM JDK 21 that has the native-image tool (check: native-image --version).
set -euo pipefail
mvn -Pnative -DskipTests native:compile
echo "Binary: target/polyglotmesh-backend"
