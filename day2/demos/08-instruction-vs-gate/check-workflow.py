"""
Demo - Does the workflow file really encode a merge gate?
Day 2 - Session 8

Goal: Parse a GitHub Actions workflow with a real YAML parser and print one line per gate property,
so the room sees what makes the job fail the pull request and what would silently weaken it.

This is a static check of the workflow file. It does not run GitHub Actions. The properties are the
course's gate rules for Lab 8.1: a job named test, checkout v7, setup-java v6 with Temurin 21,
the command mvn -B test, and no paths filter or if condition that could skip the required check.

No API key needed. Needs python3 and PyYAML (pip install pyyaml).

Run: python3 day2/demos/08-instruction-vs-gate/check-workflow.py [path/to/ci.yml]
"""

import sys
from pathlib import Path

try:
    import yaml
except ImportError:
    sys.exit("PyYAML is missing. Run: pip install pyyaml")

DEFAULT = Path(__file__).parent / "fixture" / ".github" / "workflows" / "ci.yml"


def load(path):
    with open(path, encoding="utf-8") as handle:
        return yaml.safe_load(handle)


def properties(doc):
    """Return (label, ok, note) tuples describing the gate."""
    # YAML 1.1 parses the bare key `on` as the boolean True.
    triggers = doc.get(True, doc.get("on")) or {}
    job = (doc.get("jobs") or {}).get("test") or {}
    steps = job.get("steps") or []
    uses = [step.get("uses", "") for step in steps]
    runs = [step.get("run", "").strip() for step in steps]
    java = next((s for s in steps if s.get("uses") == "actions/setup-java@v6"), {})
    java_with = java.get("with") or {}
    filtered = [name for name, cfg in triggers.items()
                if isinstance(cfg, dict) and ("paths" in cfg or "paths-ignore" in cfg)]
    return [
        ("Runs on pull_request", "pull_request" in triggers, "the gate must run on every pull request"),
        ("Job id is test", bool(job), "the required check is named after this job"),
        ("actions/checkout@v7", "actions/checkout@v7" in uses, "checks out the pull request code"),
        ("actions/setup-java@v6, Temurin 21",
         java_with.get("distribution") == "temurin" and str(java_with.get("java-version")) == "21",
         "the client pins Java 21"),
        ("Runs mvn -B test", "mvn -B test" in runs, "a non-zero exit code here turns the job red"),
        ("No paths filter", not filtered, "a filtered required check stays Pending and blocks merge"),
        ("No if condition on the job", not job.get("if"), "a skipped required check counts as passing"),
        ("Least privilege token", (doc.get("permissions") or {}).get("contents") == "read",
         "contents: read is enough to test"),
    ]


def main():
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT
    doc = load(path)
    print(f"Parsed {path.name}: top-level keys {sorted(str(k) for k in doc)}")
    failed = 0
    for label, ok, note in properties(doc):
        print(f"  {'ok  ' if ok else 'FAIL'}  {label}: {note}")
        failed += 0 if ok else 1
    print("Takeaway: the file is a gate only if every line is ok, and GitHub runs it, not the agent.")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
