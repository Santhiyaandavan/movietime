#!/usr/bin/env bash
#
# Compiles the project together with the JUnit 5 suite in test/, runs it and writes a JaCoCo
# coverage report.
#
# The project is a NetBeans Ant project with no test dependencies checked in, so this script
# downloads the JUnit console launcher and JaCoCo into a cache directory on first use. The Swing
# forms need a display, so the suite runs under Xvfb when one is not already exported.
#
# Usage: tools/run-tests.sh [additional junit console launcher arguments]
# Output: build/junit/coverage/{index.html,jacoco.xml,jacoco.csv}
set -euo pipefail

JUNIT_VERSION=1.10.2
JACOCO_VERSION=0.8.12

repo_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
lib_dir=${MOVIETIME_TEST_LIBS:-${XDG_CACHE_HOME:-$HOME/.cache}/movietime-test-libs}
out_dir="$repo_root/build/junit"
stub_classes="$out_dir/stub-classes"
main_classes="$out_dir/main-classes"
test_classes="$out_dir/test-classes"
coverage_dir="$out_dir/coverage"

junit_jar="$lib_dir/junit-platform-console-standalone-$JUNIT_VERSION.jar"
jacoco_agent="$lib_dir/jacoco/lib/jacocoagent.jar"
jacoco_cli="$lib_dir/jacoco/lib/jacococli.jar"

# Maven Central rate limits aggressively from shared IPs; the Google mirror serves the same bytes.
fetch() {
  local path=$1 dest=$2
  [ -f "$dest" ] && return 0
  mkdir -p "$(dirname "$dest")"
  for base in https://repo1.maven.org/maven2 https://maven-central.storage-download.googleapis.com/maven2; do
    if curl -fsSL -o "$dest" "$base/$path"; then
      return 0
    fi
  done
  echo "failed to download $path" >&2
  return 1
}

fetch "org/junit/platform/junit-platform-console-standalone/$JUNIT_VERSION/junit-platform-console-standalone-$JUNIT_VERSION.jar" "$junit_jar"
if [ ! -f "$jacoco_cli" ]; then
  fetch "org/jacoco/jacoco/$JACOCO_VERSION/jacoco-$JACOCO_VERSION.zip" "$lib_dir/jacoco.zip"
  rm -rf "$lib_dir/jacoco"
  unzip -q "$lib_dir/jacoco.zip" -d "$lib_dir/jacoco"
fi

rm -rf "$out_dir"
mkdir -p "$stub_classes" "$main_classes" "$test_classes" "$coverage_dir"

# The application sources compile against rs2xml, which is not published anywhere; test/ carries a
# minimal stand-in for it. It is compiled apart from the tests so that it stays out of the coverage
# report.
echo "==> compiling the rs2xml stand-in"
javac -nowarn -encoding UTF-8 -d "$stub_classes" "$repo_root/test/net/proteanit/sql/DbUtils.java"

echo "==> compiling application sources"
find "$repo_root/src" -name '*.java' >"$out_dir/main-sources.txt"
javac -nowarn -encoding UTF-8 -d "$main_classes" -cp "$stub_classes" \
  @"$out_dir/main-sources.txt"

echo "==> compiling tests"
find "$repo_root/test" -name '*.java' -not -path '*/net/proteanit/*' >"$out_dir/test-sources.txt"
javac -nowarn -encoding UTF-8 -d "$test_classes" \
  -cp "$main_classes:$stub_classes:$junit_jar" \
  @"$out_dir/test-sources.txt"

runner=(java "-javaagent:$jacoco_agent=destfile=$out_dir/jacoco.exec" -Dfile.encoding=UTF-8
  -jar "$junit_jar" execute
  -cp "$main_classes:$stub_classes:$test_classes"
  --scan-classpath="$test_classes"
  --details=tree
  --reports-dir="$out_dir/reports")

echo "==> running tests"
if [ -n "${DISPLAY:-}" ]; then
  "${runner[@]}" "$@"
elif command -v xvfb-run >/dev/null; then
  xvfb-run -a "${runner[@]}" "$@"
else
  echo "no DISPLAY and no xvfb-run: the Swing form tests would be skipped" >&2
  exit 1
fi

echo "==> coverage report"
java -jar "$jacoco_cli" report "$out_dir/jacoco.exec" \
  --classfiles "$main_classes" \
  --sourcefiles "$repo_root/src" \
  --html "$coverage_dir" \
  --xml "$coverage_dir/jacoco.xml" \
  --csv "$coverage_dir/jacoco.csv" \
  --quiet

# Fold the generated anonymous listener classes ("home.new ActionListener() {...}") into the screen
# they belong to, so the summary lists one line per source file.
awk -F, 'NR>1 {
    split($3, parts, "\\.new ");
    c = parts[1];
    miss[c] += $4; cov[c] += $5; tmiss += $4; tcov += $5
  }
  END {
    for (c in miss) {
      total = miss[c] + cov[c];
      printf "%7.1f%%  %s\n", (total ? 100 * cov[c] / total : 0), c;
    }
    total = tmiss + tcov;
    printf "%7.1f%%  %s\n", (total ? 100 * tcov / total : 0), "TOTAL (instructions)";
  }' "$coverage_dir/jacoco.csv" | sort -n

echo "full report: build/junit/coverage/index.html"
