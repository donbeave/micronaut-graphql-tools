#!/usr/bin/env bash
# Runs the gradle-profiler scenarios of the generation task (#130) against the prepared copy of the generation-perf sample.
# Usage: run-generation.sh <gradle-profiler> <project-dir> <output-dir> <warmups> <iterations> <gradle-version>
set -euo pipefail

profiler="$1"
project="$2"
output="$3"
warmups="$4"
iterations="$5"
gradle_version="$6"
gradle_user_home="$(dirname "$project")/gradle-user-home"
scenarios="$(cd "$(dirname "$0")" && pwd)/generation.scenarios"

rm -rf "$output"
mkdir -p "$output"
export GENERATION_LOG="$output/generation-tasks.txt"
"$profiler" --benchmark --project-dir "$project" --scenario-file "$scenarios" --output-dir "$output" \
  --warmups "$warmups" --iterations "$iterations" --gradle-version "$gradle_version" --gradle-user-home "$gradle_user_home" \
  generate-cold generate-warm generate-cached noop sdl-edit java-edit sdl-edit-processor java-edit-processor
