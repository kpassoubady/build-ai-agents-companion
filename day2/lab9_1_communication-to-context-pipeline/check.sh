#!/usr/bin/env bash
# Lab 9.1 acceptance checks for a verified development brief and a context-placement table.
#
# Run from this folder:
#   bash check.sh start      (your work, expected to FAIL until you finish)
#   bash check.sh solution   (the answer key, expected to PASS)
#
# The check validates structure and traceability: line references exist, quotes are on those lines,
# the brief cites checked claims, and sensitive terms are placed nowhere. It cannot tell whether a claim
# is true. You decide that. Needs JDK 21 and no network. Do not edit this script to get a pass.

set -u

TARGET="${1:-start}"

if ! command -v java >/dev/null 2>&1; then
  echo "FAIL  java not found. Install JDK 21 and rerun."
  exit 2
fi

if [ ! -d "$TARGET" ]; then
  echo "FAIL  no such folder: $TARGET (run from the lab folder: bash check.sh start)"
  exit 2
fi

java CheckPipeline.java "$TARGET"
