#!/system/bin/sh
# SuperCode IDE — Non-Root Android Linux Shell Log Pipeline (awk / sed / grep)
# Docs: https://supercode-ide.github.io/run-sh-shell-scripts-android-noroot.html

echo "=== SuperCode Non-Root Android Shell Pipeline ==="
SAMPLE_LOG="$(cat <<'EOF'
2026-11-29 08:01:10 INFO  /python-ide 200 18ms
2026-11-29 08:01:12 ERROR /compile    503 142ms
2026-11-29 08:01:15 INFO  /sql-ide    200 11ms
2026-11-29 08:01:19 ERROR /sftp-sync  504 310ms
2026-11-29 08:01:22 INFO  /cpp-ide    200 24ms
EOF
)"

echo "Total lines : $(printf '%s\n' "$SAMPLE_LOG" | wc -l)"
echo "Error lines :"
printf '%s\n' "$SAMPLE_LOG" | grep 'ERROR' | awk '{printf "  -> [%s] route=%s status=%s latency=%s\n", $2, $4, $5, $6}'
