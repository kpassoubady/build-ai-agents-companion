#!/usr/bin/env bash
# Short wrapper for the two ClaimTrace runs. Works from any directory.
# Usage: ./run-claim-check.sh email|transcript
# Exit code 1 is expected for "email" (three LEAK lines). "transcript" exits 0.
set -u
cd "$(dirname "$0")" || exit 2
case "${1:-}" in
  email)
    java ClaimTrace.java source/incident-email-thread.txt claims/email-claims.md summaries/outlook-thread-summary.md sensitive-terms.txt ;;
  transcript)
    java ClaimTrace.java source/teams-transcript.txt claims/transcript-claims.md summaries/teams-recap.md sensitive-terms.txt ;;
  *)
    echo "usage: ./run-claim-check.sh email|transcript"; exit 2 ;;
esac
