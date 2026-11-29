#!/bin/sh
# Maven Wrapper script for SLRMS
set -e
MAVEN_CMD="$HOME/.m2/wrapper/dists/apache-maven-3.9.6/bin/mvn"

if [ ! -f "$MAVEN_CMD" ]; then
    echo "Downloading Maven 3.9.6..."
    mkdir -p "$HOME/.m2/wrapper/dists"
    curl -fsSL "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.tar.gz" -o /tmp/maven.tar.gz
    tar xzf /tmp/maven.tar.gz -C "$HOME/.m2/wrapper/dists/"
    rm /tmp/maven.tar.gz
fi

exec "$MAVEN_CMD" "$@"
