#!/usr/bin/env zsh
# Build fat-jar and run the project using single entrypoint org.example.Main
# Usage:
#   ./run.sh           -> runs Main with no args (SchedulerApp on data/tasks.json)
#   ./run.sh batch     -> runs BatchRunner over data/
#   ./run.sh path/to/file.json -> runs SchedulerApp on provided JSON

set -euo pipefail

# Build
echo "Packaging project (this requires Maven) ..."
mvn -q package

JAR=target/assign4-1.0-SNAPSHOT.jar
if [[ ! -f $JAR ]]; then
  echo "Jar not found: $JAR"
  exit 1
fi

# Run with forwarded args
echo "Running: java -jar $JAR $@"
java -jar "$JAR" "$@"

