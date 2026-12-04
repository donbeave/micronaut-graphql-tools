#!/usr/bin/env bash
# Runs the gradle-profiler scenarios of the compile-time checks (#418) against the prepared copies of the samples.
# Usage: run.sh <gradle-profiler> <projects-dir> <output-dir> <warmups> <iterations> <gradle-version>
set -euo pipefail

profiler="$1"
projects="$2"
output="$3"
warmups="$4"
iterations="$5"
gradle_version="$6"
profiler_work_dir="$(dirname "$projects")"
gradle_user_home="$profiler_work_dir/gradle-user-home"
retry_attempt=${COMPILE_TIME_PROFILE_RETRY_ATTEMPT:-}
if [ -n "$retry_attempt" ]; then
  if [[ ! "$retry_attempt" =~ ^[0-9]+$ ]] || ((10#$retry_attempt < 2)); then
    echo "Invalid compile-time profiler retry attempt: $retry_attempt" >&2
    exit 2
  fi
  gradle_user_home="$(mktemp -d "$profiler_work_dir/gradle-user-home-retry-${retry_attempt}.XXXXXX")"
fi
scenarios="$(cd "$(dirname "$0")" && pwd)/compile-time.scenarios"

rm -rf "$output"
mkdir -p "$output"
for project in "$projects"/*/; do
  name="$(basename "$project")"
  mkdir -p "$output/$name"
  # the client samples edit their client document, the others their schema (the same rule as CompileTimeBudget.edits)
  case "$name" in *client*) edit=document ;; *) edit=schema ;; esac
  export COMPILE_TIME_LOG="$output/$name/compile-tasks.txt"
  "$profiler" --benchmark --project-dir "$project" --scenario-file "$scenarios" --output-dir "$output/$name" \
    --warmups "$warmups" --iterations "$iterations" --gradle-version "$gradle_version" --gradle-user-home "$gradle_user_home" \
    "$name-clean-on" "$name-clean-off" "$name-body-on" "$name-body-off" "$name-$edit-on" "$name-$edit-off"
done
