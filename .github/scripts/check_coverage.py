"""Reads the JaCoCo XML report made by Gradle and fails the job when
line coverage is below the minimum (default 70%).

Usage: python3 .github/scripts/check_coverage.py 70
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

MINIMUM = float(sys.argv[1]) if len(sys.argv) > 1 else 70.0

reports = (glob.glob("app/build/reports/coverage/**/report.xml", recursive=True)
           or glob.glob("app/build/reports/coverage/**/*.xml", recursive=True))
if not reports:
    print("No JaCoCo XML report found under app/build/reports/coverage/")
    for folder, _, files in os.walk("app/build/reports"):
        for name in files:
            print(" -", os.path.join(folder, name))
    sys.exit(1)

root = ET.parse(reports[0]).getroot()
totals = {}
for counter in root.findall("counter"):  # report-level totals only
    missed = int(counter.get("missed"))
    covered = int(counter.get("covered"))
    totals[counter.get("type")] = (covered, missed)


def percent(kind):
    covered, missed = totals.get(kind, (0, 0))
    total = covered + missed
    return 100.0 * covered / total if total else 0.0


line = percent("LINE")
rows = [("Lines", percent("LINE")), ("Branches", percent("BRANCH")),
        ("Instructions", percent("INSTRUCTION")), ("Methods", percent("METHOD"))]

print(f"Report: {reports[0]}")
for name, value in rows:
    print(f"{name:<13} {value:6.2f}%")

status = "PASSED" if line >= MINIMUM else "FAILED"
summary = os.environ.get("GITHUB_STEP_SUMMARY")
if summary:
    with open(summary, "a", encoding="utf-8") as f:
        f.write(f"### Test coverage: {line:.1f}% of lines ({status}, minimum {MINIMUM:.0f}%)\n\n")
        f.write("| Counter | Coverage |\n|---|---|\n")
        for name, value in rows:
            f.write(f"| {name} | {value:.1f}% |\n")

if line < MINIMUM:
    print(f"Line coverage {line:.2f}% is below the minimum of {MINIMUM:.0f}%")
    sys.exit(1)
print(f"Line coverage {line:.2f}% meets the minimum of {MINIMUM:.0f}%")
