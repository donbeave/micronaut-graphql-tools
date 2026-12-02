#!/usr/bin/env bash
# Stub test of retry-on-download-failure.sh: no network, no Gradle. Run by the actionlint job.
set -uo pipefail
script="$(cd "$(dirname "$0")" && pwd)/retry-on-download-failure.sh"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
export RETRY_WAIT_SECONDS=0
failures=0

# stub <name> <first-attempt output> <first-attempt exit code>: fails once with the output, then succeeds.
stub() {
  cat > "$work/$1" <<STUB
#!/usr/bin/env bash
count=\$(cat "$work/$1.count" 2>/dev/null || echo 0)
echo \$((count + 1)) > "$work/$1.count"
if [ "\$count" -eq 0 ]; then printf '%s\n' "$2"; exit $3; fi
echo recovered
STUB
  chmod +x "$work/$1"
}

# expect <name> <expected exit code> <expected runs> <expected output substring>
expect() {
  local out status runs
  out=$("$script" "$work/$1" 2>&1 | tee "$work/$1.out")
  status=${PIPESTATUS[0]}
  runs=$(cat "$work/$1.count")
  if [ "$status" -ne "$2" ] || [ "$runs" -ne "$3" ] || ! grep -qF "$4" <<<"$out"; then
    echo "FAIL $1: exit $status (want $2), runs $runs (want $3), output: $out"
    failures=$((failures + 1))
  else
    echo "ok   $1"
  fi
}

stub download "Could not GET 'https://repo.maven.apache.org/x'. Received status code 429" 3
expect download 0 2 recovered
stub plain "boom" 5
expect plain 5 1 boom
stub transport "java.io.IOException: Connection reset" 4
expect transport 4 1 "Connection reset"
stub mixed "Could not GET 'x'.
There were failing tests" 1
expect mixed 1 1 "failing tests"
stub failedtask "Execution failed for task ':test-suite-java:test'.
> Could not resolve com.example:x:1" 1
expect failedtask 1 1 "Execution failed"
for task in test compileTestJava check; do
  stub "resolution-$task" "* What went wrong:
Execution failed for task ':example:$task'.
> Could not resolve all files for configuration ':example:testRuntimeClasspath'.
   > Could not GET 'https://repo.maven.apache.org/x'. Received status code 429

* Try:" 1
  expect "resolution-$task" 0 2 recovered
done
stub variant "* What went wrong:
Execution failed for task ':example:test'.
> Could not resolve all files for configuration ':example:testRuntimeClasspath'.
   > No matching variant of com.example:library:1.0 was found.

* Try:" 1
expect variant 1 1 "No matching variant"
stub variantanddownload "* What went wrong:
Execution failed for task ':example:test'.
> Could not resolve all files for configuration ':example:testRuntimeClasspath'.
   > Could not GET 'https://repo.maven.apache.org/x'. Received status code 429
   > No matching variant of com.example:library:1.0 was found.

* Try:" 1
expect variantanddownload 1 1 "No matching variant"
stub nestedtest "* What went wrong:
Execution failed for task ':example:test'.
> Test execution failed.
   > Could not GET 'https://repo.maven.apache.org/x'. Received status code 429

* Try:" 1
expect nestedtest 1 1 "Test execution failed"
stub resolution404 "* What went wrong:
Execution failed for task ':example:test'.
> Could not resolve all files for configuration ':example:testRuntimeClasspath'.
   > Could not GET 'https://repo.maven.apache.org/x'. Received status code 404

* Try:" 1
expect resolution404 0 2 recovered
resolution_failure="1: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':test-suite-example:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Could not resolve all files for configuration ':test-suite-example:compileClasspath'.
   > Could not GET 'https://repo.maven.apache.org/x'. Received status code 429

* Try:
> Run with --stacktrace option to get the stack trace.
=============================================================================="
stub resolutiontasks "> Task :test-suite-example:compileJava FAILED
> Task :test-suite-example:inspectRuntimeClasspath FAILED

FAILURE: Build completed with 2 failures.

$resolution_failure

2: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':test-suite-example:inspectRuntimeClasspath'.
> Could not resolve all files for configuration ':test-suite-example:runtimeClasspath'.

* Try:
> Run with --stacktrace option to get the stack trace." 6
expect resolutiontasks 0 2 recovered
stub resolutionandcompile "> Task :test-suite-example:compileJava FAILED
> Task :test-suite-other:compileJava FAILED

FAILURE: Build completed with 2 failures.

$resolution_failure

2: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':test-suite-other:compileJava'.
> Compilation failed; see the compiler output below.
  Example.java:5: error: cannot find symbol
    missing(\"Could not resolve operation\");

* Try:
> Run with --info option to get more log output." 7
expect resolutionandcompile 7 1 "Compilation failed"
stub resolutionandcheck "FAILURE: Build completed with 2 failures.

$resolution_failure

2: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':example:checkRuntimeClasspath'.
> Dependency constraints were violated.

* Try:
> Run with --stacktrace option to get the stack trace." 8
expect resolutionandcheck 8 1 "Dependency constraints were violated"
stub resolutionandpomcheck "> Task :example:checkPom FAILED
POM example:x:1 declares a non-resolvable dependency: com.example:y:1
POM example:x:1 declares a SNAPSHOT dependency on com.example:z:1-SNAPSHOT

FAILURE: Build completed with 2 failures.

$resolution_failure

2: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':example:checkPom'.
> POM verification failed. See report in report-checkPom.txt

* Try:
> Run with --stacktrace option to get the stack trace." 9
expect resolutionandpomcheck 9 1 "declares a SNAPSHOT dependency"
stub japicmp "Could not determine the dependencies of task ':micronaut-graphql-tools:japiCmp'.
> Could not resolve all dependencies for configuration ':micronaut-graphql-tools:runtimeClasspath'.
   > Could not find any matches for com.graphql-java:graphql-java:[1.0,1000) as no versions of com.graphql-java:graphql-java are available." 1
expect japicmp 0 2 recovered
mkdir "$work/bin"
cat > "$work/bin/gradlew" <<STUB
#!/usr/bin/env bash
echo \$(( \$(cat "$work/gradlew.count" 2>/dev/null || echo 0) + 1 )) > "$work/gradlew.count"
if [ "\$(cat "$work/gradlew.count")" -eq 1 ]; then
  echo "Could not resolve all artifacts for configuration 'x'."
  echo "> Could not find micronaut-security-bom-4.18.2.toml (io.micronaut.security:micronaut-security-bom:4.18.2)."
  exit 1
fi
echo "retried with: \$*"
STUB
chmod +x "$work/bin/gradlew"
out=$("$script" "$work/bin/gradlew" build 2>&1)
if [ "$(cat "$work/gradlew.count")" -ne 2 ] || ! grep -qF "retried with: build --refresh-dependencies" <<<"$out"; then
  echo "FAIL missing: $out"
  failures=$((failures + 1))
else
  echo "ok   missing"
fi
cat > "$work/bin/gradlew" <<STUB
#!/usr/bin/env bash
echo \$(( \$(cat "$work/checkpom.count" 2>/dev/null || echo 0) + 1 )) > "$work/checkpom.count"
if [ "\$(cat "$work/checkpom.count")" -eq 1 ]; then
  echo "> Task :example:checkPom FAILED"
  echo "POM example:x:1 declares a non-resolvable dependency: com.example:y:1"
  echo "FAILURE: Build failed with an exception."
  echo "* What went wrong:"
  echo "Execution failed for task ':example:checkPom'."
  echo "> POM verification failed. See report in report-checkPom.txt"
  echo "* Try:"
  exit 1
fi
echo "retried with: \$*"
STUB
out=$("$script" "$work/bin/gradlew" build 2>&1)
if [ "$(cat "$work/checkpom.count")" -ne 2 ] || ! grep -qF "retried with: build --refresh-dependencies" <<<"$out"; then
  echo "FAIL checkpom: $out"
  failures=$((failures + 1))
else
  echo "ok   checkpom"
fi
stub checkpomtest "Execution failed for task ':x:test'.
> POM x.pom declares a non-resolvable dependency a:b:1" 1
expect checkpomtest 1 1 "Execution failed"
cat > "$work/always" <<STUB
#!/usr/bin/env bash
echo \$(( \$(cat "$work/always.count" 2>/dev/null || echo 0) + 1 )) > "$work/always.count"
echo "Could not resolve x"; exit 9
STUB
chmod +x "$work/always"
expect always 9 3 "Could not resolve"
exit "$failures"
