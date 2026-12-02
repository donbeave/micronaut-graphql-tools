#!/usr/bin/env bash
# Runs a command and runs it again, after a wait, when it failed on a dependency download or resolution error. Gradle and Maven
# report every such failure (HTTP 429 or 5xx, a timeout, a dropped connection) as "Could not GET/HEAD/download/transfer/resolve",
# so only that message counts: a bare "Connection reset" or "Read timed out" is also what a failing test prints.
# Gradle retries a 429 itself, but 3 times within a quarter of a second, which does not outlast a rate limit; this wrapper
# waits a minute or more. Any other failure (a test, a compile error, a dependency that does not
# exist) ends the run at once, and the exit code is always that of the last attempt, so a real failure is never masked.
# A run that also failed a test or a check (--continue lets one run fail on both) is never run again: the rerun would hide the
# test failure behind a green retry, so the test failure ends the run at once.
# The retries are bounded: at most 3 attempts, and none once RETRY_BUDGET_SECONDS (default 900) have passed since the start,
# so a long build that fails late is not run again. A Gradle run that failed on "Could not find <artifact>" is retried with
# --refresh-dependencies: Gradle remembers a missing artifact for 24 hours, so a transient 404 from Maven Central would otherwise
# fail every retry at once, and, written into master's Gradle cache, would fail every later run until the entry expires.
# The checkPom task reports a runner repository access failure as "declares a non-resolvable dependency" for an artifact that
# exists; that message is retried like a download failure, with --refresh-dependencies, and a failed checkPom task does not
# count as a failed test or check. Usage: retry-on-download-failure.sh <command> [args...]
set -o pipefail
attempts=3
budget=${RETRY_BUDGET_SECONDS:-900}
unit=${RETRY_WAIT_SECONDS:-60}
log=$(mktemp)
trap 'rm -f "$log"' EXIT
download_failure='Could not (GET|HEAD|download|transfer|resolve) |declares a non-resolvable dependency'
guarded_download_failure='Could not (GET|HEAD|download|transfer) |Could not resolve (host|name|proxy) '

only_download_failures() {
  # Gradle reports each failure separately under --continue. Each description must give a download cause.
  awk -F "'" -v download_failure="$download_failure" -v guarded_download_failure="$guarded_download_failure" '
    /^> Task / {
      split($0, banner, /[[:space:]]+/)
      pom_task = banner[3] ~ /:checkPom$/ && banner[4] == "FAILED" ? banner[3] : ""
    }
    pom_task && /^(POM|BOM) / {
      if (/declares a non-resolvable dependency/) unresolved_pom[pom_task] = 1
      else invalid_pom[pom_task] = 1
    }
    /^\* What went wrong:$/ {
      if (in_failure && (!download || deterministic_failure)) exit 1
      in_failure = 1
      download = 0
      deterministic_failure = 0
      failed_task = ""
      guarded_task = 0
      direct_cause = 0
      next
    }
    in_failure && /^\* (Try|Exception is):$|^=+$/ {
      if (!download || deterministic_failure) exit 1
      in_failure = 0
    }
    /There were failing tests|^.* > .* FAILED$|[0-9]+ tests completed, [0-9]+ failed/ { exit 1 }
    /^Execution failed for task / {
      failed_task = $2
      task_name = failed_task
      sub(/^.*:/, "", task_name)
      guarded_task = task_name != "checkPom" && task_name ~ /[Tt]est|check/
      if (guarded_task && !in_failure) exit 1
    }
    in_failure && guarded_task && /^> / {
      direct_cause = 1
      if ($0 !~ /^> Could not resolve all (files|artifacts|dependencies) for configuration /) exit 1
    }
    # checkPom emits diagnostics with its task output, then only a report path in its failure description.
    in_failure && /^> POM verification failed\./ && unresolved_pom[failed_task] && !invalid_pom[failed_task] { download = 1 }
    in_failure {
      cause = $0
      sub(/^[[:blank:]]*(>[[:blank:]]+)?/, "", cause)
      if (guarded_task && cause ~ /No matching variant/) deterministic_failure = 1
      if (cause ~ /^Compilation (failed|error)/) exit 1
      if ((!guarded_task || direct_cause) &&
        ((guarded_task && cause ~ "^(" guarded_download_failure ")") ||
          (!guarded_task && (cause ~ "^(" download_failure ")" || cause ~ /^POM .*declares a non-resolvable dependency/)))) download = 1
    }
    END { if (in_failure && (!download || deterministic_failure)) exit 1 }
  ' "$log"
}

start=$SECONDS
refresh=()
for attempt in $(seq 1 "$attempts"); do
  "$@" "${refresh[@]}" 2>&1 | tee -a "$log"
  status=$?
  if [ "$status" -eq 0 ]; then
    exit 0
  fi
  wait=$((unit * attempt))
  if [ "$attempt" -eq "$attempts" ] || [ $((SECONDS - start + wait)) -ge "$budget" ] || \
    ! grep -qE "$download_failure" "$log" || ! only_download_failures; then
    exit "$status"
  fi
  if [ "$(basename "$1")" = gradlew ] && grep -qE 'Could not find [^ ]+|declares a non-resolvable dependency' "$log"; then
    refresh=(--refresh-dependencies)
  fi
  echo "::warning title=dependency download failed::Attempt $attempt of $attempts failed on a download; retrying in ${wait}s."
  : > "$log"
  sleep "$wait"
done
