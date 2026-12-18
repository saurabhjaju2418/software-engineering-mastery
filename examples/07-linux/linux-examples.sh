#!/usr/bin/env bash
# =============================================================================
# Linux & DevOps Foundations — 20 runnable examples
# Software Engineering Mastery (examples/07-linux/linux-examples.sh)
#
# SAFETY PROMISE — safe to run on a dev machine:
#   * All file demos happen inside a throwaway mktemp -d sandbox that is
#     deleted by a trap when the script exits.
#   * Nothing here needs or uses sudo. No system files, users, firewall,
#     cron tables or packages are created or changed. No network installs.
#   * Privileged / system-changing commands (useradd, apt, ufw, crontab,
#     systemctl, docker run, ...) are PRINTED as text for you to study,
#     clearly marked [print-only], and are never executed.
#   * Where a read-only equivalent is safe (id, ps, df, free, ss, ip),
#     it is run for real, guarded with `command -v` so missing tools
#     are skipped instead of failing the script.
#
# Run:   bash linux-examples.sh
# Read:  each numbered section matches the README Linux track, in order.
# =============================================================================

# -u: error on unset variables (catches typos).
# -o pipefail: a pipeline fails if ANY stage fails, not just the last one.
# Deliberately NO -e here: this is a teaching script and some demos fail
# on purpose (exit-code section); we handle those failures explicitly.
# Production scripts usually add -e as well — see section 4 and 13.
set -uo pipefail

# --- Sandbox: every file this script creates lives here, and only here. -----
SANDBOX="$(mktemp -d "${TMPDIR:-/tmp}/linux-examples.XXXXXX")"

MAIN_BASHPID="$BASHPID"
cleanup() {
  # Only the main shell may clean up. Background/subshell children inherit
  # traps in bash, and without this guard a signal to a child (section 6)
  # would run cleanup early and delete the sandbox mid-script.
  # ($$ is useless here: in a subshell it still reports the parent's PID;
  # $BASHPID is the real PID of the shell actually running.)
  [ "$BASHPID" -eq "$MAIN_BASHPID" ] || return 0
  # Refuse to delete anything that is not our own mktemp sandbox.
  case "$SANDBOX" in
    "${TMPDIR:-/tmp}"/linux-examples.*)
      rm -rf -- "$SANDBOX"
      ;;
    *)
      echo "cleanup: refusing to remove unexpected path: $SANDBOX" >&2
      ;;
  esac
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

section() {
  # $1 = number, $2 = exact README concept name, $3 = plain English,
  # $4 = real-life analogy (also written as a comment above each section).
  printf '\n============================================================\n'
  printf '%s. %s\n' "$1" "$2"
  printf 'Plain English: %s\n' "$3"
  printf 'Analogy: %s\n' "$4"
  printf -- '------------------------------------------------------------\n'
}

note() { printf '  -> %s\n' "$*"; }
print_only() { printf '[print-only: shown for study, NOT executed]\n'; }
have() { command -v "$1" >/dev/null 2>&1; }

echo "Linux examples sandbox: $SANDBOX (auto-deleted on exit)"
echo "Running as: $(id -un 2>/dev/null || echo unknown) — no sudo will be used."

# =============================================================================
# 1. Filesystem hierarchy & permissions
# Analogy: house rooms with keys — who may enter, read, or change things.
# =============================================================================
section 1 "Filesystem hierarchy & permissions" \
  "Linux is one tree starting at /; every file has owner/group/other rwx rights." \
  "House rooms with keys: who may enter, read, or change things."

cat <<'EOF'
Key directories (know these five and you can navigate any server):
  /etc    configuration files          /var    logs and changing data
  /home   user home directories        /tmp    throwaway temporary files
  /usr    installed programs/libraries /opt    optional third-party apps
  /proc   live kernel/process info (virtual, not real files on disk)
EOF

mkdir -p "$SANDBOX/perms"
echo "public readme"  > "$SANDBOX/perms/readme.txt"
echo "app config"     > "$SANDBOX/perms/app.conf"
echo "private secret" > "$SANDBOX/perms/secret.txt"
printf '#!/bin/sh\necho "hello from an executable script"\n' > "$SANDBOX/perms/run.sh"

# chmod numbers: read=4, write=2, execute=1, added per class (owner/group/other)
chmod 644 "$SANDBOX/perms/readme.txt"   # rw-r--r--  normal file
chmod 600 "$SANDBOX/perms/secret.txt"   # rw-------  private file (keys, secrets)
chmod 755 "$SANDBOX/perms/run.sh"       # rwxr-xr-x  program / directory
chmod 750 "$SANDBOX/perms"              # rwxr-x---  directory: x = may enter/traverse
ls -l "$SANDBOX/perms"
note "644 = owner writes, everyone reads. 600 = only owner. 755 = everyone runs."
note "For directories: r = list names, w = create/delete inside, x = enter."
"$SANDBOX/perms/run.sh"
if [ -r "$SANDBOX/perms/secret.txt" ]; then
  note "test -r says secret.txt is readable by you (you are the owner)."
fi
echo "Current umask (default permissions mask for new files): $(umask)"
print_only
cat <<'EOF'
  chown alice:developers app.conf   # change owner:group (needs privilege)
  chmod u+x,g-w,o-rwx deploy.sh     # symbolic form: user/group/other +/- rwx
  namei -l /home/alice/app.conf     # debug 'permission denied' path by path
EOF

# =============================================================================
# 2. Shell navigation & file operations
# Analogy: organizing files in cabinets quickly — and safely.
# =============================================================================
section 2 "Shell navigation & file operations" \
  "cd/ls/cp/mv/mkdir/find move you around and manage files; quoting protects spaces." \
  "Organizing files in cabinets quickly and safely."

mkdir -p "$SANDBOX/nav/project/src" "$SANDBOX/nav/project/docs"
echo "code v1" > "$SANDBOX/nav/project/src/app.txt"
echo "guide"   > "$SANDBOX/nav/project/docs/guide.txt"
echo "spaced"  > "$SANDBOX/nav/project/my notes.txt"   # filename WITH a space
head -c 4096 /dev/zero > "$SANDBOX/nav/project/big.bin"
touch -t 202001010000 "$SANDBOX/nav/project/old.log"   # pretend it is old

# Run navigation in a subshell ( ... ) so our own working directory never moves.
(
  cd "$SANDBOX/nav/project" || exit 1
  echo "pwd:  $(pwd)"
  echo "ls:   $(ls)"
  cp src/app.txt src/app-backup.txt          # copy
  mv docs/guide.txt docs/handbook.txt        # move = rename
  ln -s src/app.txt latest-link              # symlink: a shortcut, not a copy
  echo "after cp/mv/ln -s:"; ls -l
  echo "quoted filename works: $(cat 'my notes.txt')"
  echo "wildcard *.txt matches:"; ls *.txt
)
echo "find: files bigger than 1 KB:"
find "$SANDBOX/nav" -type f -size +1k -print
echo "find: files not modified in 30+ days:"
find "$SANDBOX/nav" -type f -mtime +30 -print
echo "find: all .txt files, newest first (via ls -t on the results):"
find "$SANDBOX/nav" -name '*.txt' -print | sort
# Safe-rm habit: only ever delete inside the sandbox, with the path quoted.
rm -- "$SANDBOX/nav/project/big.bin"
note "Deleted big.bin inside the sandbox only. Real habit: check pwd + path"
note "before rm, prefer trash/mv-to-archive, and never rm -rf an unquoted variable."

# =============================================================================
# 3. Text processing grep sed awk cut sort uniq
# Analogy: an assembly line — filter, extract, count, sort error codes.
# =============================================================================
section 3 "Text processing grep sed awk cut sort uniq" \
  "Small tools chained in pipelines turn raw logs into answers." \
  "Assembly line: filter, extract, count, sort error codes."

mkdir -p "$SANDBOX/text"
cat > "$SANDBOX/text/access.log" <<'EOF'
203.0.113.10 - - [18/Dec/2026:09:01:01 +0400] "GET /home HTTP/1.1" 200 5120
203.0.113.11 - - [18/Dec/2026:09:01:05 +0400] "GET /login HTTP/1.1" 200 2048
203.0.113.10 - - [18/Dec/2026:09:01:09 +0400] "POST /login HTTP/1.1" 302 512
198.51.100.7 - - [18/Dec/2026:09:01:12 +0400] "GET /admin HTTP/1.1" 403 256
203.0.113.10 - - [18/Dec/2026:09:01:15 +0400] "GET /missing HTTP/1.1" 404 128
198.51.100.7 - - [18/Dec/2026:09:01:20 +0400] "GET /admin HTTP/1.1" 403 256
203.0.113.12 - - [18/Dec/2026:09:01:25 +0400] "GET /home HTTP/1.1" 500 64
EOF
LOG="$SANDBOX/text/access.log"

echo "grep: only the 403 lines (-c would just count them):"
grep ' 403 ' "$LOG" || echo "(no matches)"
echo "grep -c: how many GET requests? $(grep -c '"GET' "$LOG")"
echo "cut: first field (client IP) of every line:"
cut -d' ' -f1 "$LOG" | sort | uniq -c | sort -nr
note "That pipeline = top client IPs. sort before uniq: uniq only merges neighbours."
echo "awk: count responses per status code (field 9):"
awk '{count[$9]++} END {for (code in count) print code, count[code]}' "$LOG" | sort
echo "awk: total bytes served (field 10):"
awk '{sum += $10} END {print sum " bytes"}' "$LOG"
echo "awk: 5xx errors with path (field 7) and status:"
awk '$9 >= 500 {print $7, $9}' "$LOG"
echo "sed: mask IPs before sharing a log (s/old/new/g):"
sed -E 's/[0-9]+\.[0-9]+\.[0-9]+\.[0-9]+/x.x.x.x/g' "$LOG" | head -n 2
echo "sed -n '2p': print only line 2:"
sed -n '2p' "$LOG"
note "Interview one-liner: awk '{print \$1}' access.log | sort | uniq -c | sort -nr | head"

# =============================================================================
# 4. Pipes, redirection & exit codes
# Analogy: water pipes between machines; the error bucket is separate.
# =============================================================================
section 4 "Pipes, redirection & exit codes" \
  "stdout is normal output, stderr is errors; every command reports success as exit 0." \
  "Water pipes between machines; error bucket separate."

mkdir -p "$SANDBOX/pipes"
echo "line one" >  "$SANDBOX/pipes/out.txt"    # >  overwrite
echo "line two" >> "$SANDBOX/pipes/out.txt"    # >> append
echo "out.txt now contains:"; cat "$SANDBOX/pipes/out.txt"
echo "input redirection < : word count of out.txt = $(wc -l < "$SANDBOX/pipes/out.txt") lines"

# Separate the two streams: normal output to one file, errors to another.
( echo "this is stdout"; echo "this is stderr" >&2 ) \
  > "$SANDBOX/pipes/stdout.txt" 2> "$SANDBOX/pipes/stderr.txt"
echo "stdout.txt: $(cat "$SANDBOX/pipes/stdout.txt")"
echo "stderr.txt: $(cat "$SANDBOX/pipes/stderr.txt")"
( echo "both streams"; echo "together" >&2 ) > "$SANDBOX/pipes/both.txt" 2>&1
echo "2>&1 merged file:"; cat "$SANDBOX/pipes/both.txt"
echo "tee: see it AND save it:"; echo "saved by tee" | tee "$SANDBOX/pipes/tee.txt" >/dev/null
cat "$SANDBOX/pipes/tee.txt"

true;  echo "true  -> exit code \$? = $?"
false; echo "false -> exit code \$? = $?  (non-zero means failure; handled, not fatal)"
# With pipefail, the pipeline reports the failing stage, not just the last one:
false | true; echo "false | true -> pipeline exit = $? , PIPESTATUS = ${PIPESTATUS[*]}"
grep -q 'not-present' "$SANDBOX/pipes/out.txt" || echo "grep found nothing -> exit 1, handled with ||"
note "Production scripts: set -euo pipefail = fail loudly instead of silently"
note "continuing. This teaching script omits -e so demos can fail on purpose."

# =============================================================================
# 5. Users, groups, sudo & SSH keys
# Analogy: separate keys per person; the master key only when needed.
# =============================================================================
section 5 "Users, groups, sudo & SSH keys" \
  "Least privilege: daily work as a normal user, admin rights only via sudo, login by key." \
  "Separate keys per person; master key only when needed."

echo "Read-only identity checks (safe anywhere):"
id
echo "user: $(id -un)   primary group: $(id -gn)   home: $HOME"
if have getent; then getent passwd "$(id -un)" || true; fi

# A throwaway SSH keypair inside the sandbox proves the idea with zero risk:
# the private key never leaves the sandbox and is deleted with it.
if have ssh-keygen; then
  ssh-keygen -q -t ed25519 -N '' -f "$SANDBOX/demo_key" -C "linux-examples-demo"
  chmod 600 "$SANDBOX/demo_key"
  ls -l "$SANDBOX/demo_key" "$SANDBOX/demo_key.pub"
  echo "Public key fingerprint (this half is safe to share):"
  ssh-keygen -lf "$SANDBOX/demo_key.pub"
  note "Private key (600) stays secret; public key goes in server ~/.ssh/authorized_keys."
else
  note "ssh-keygen not installed here; skipping the throwaway-key demo."
fi

print_only
cat <<'EOF'
  useradd -m -s /bin/bash alice        # create user with home dir + shell
  usermod -aG developers alice         # add to a group (-a = append, keep others)
  passwd -l alice                      # lock password: key-only login
  visudo                               # ALWAYS edit sudoers via visudo (syntax check)
    alice ALL=(ALL) /usr/bin/systemctl restart myapp   # narrow sudo, not full root
  ssh-copy-id alice@server             # install your public key on the server
  # ~/.ssh/config — named hosts instead of memorising IPs:
    Host prod
      HostName 203.0.113.20
      User alice
      IdentityFile ~/.ssh/id_ed25519
  # /etc/ssh/sshd_config hardening: PermitRootLogin no
  #                                 PasswordAuthentication no
EOF

# =============================================================================
# 6. Processes, signals & systemd
# Analogy: factory workers, and a supervisor restarting a crashed machine.
# =============================================================================
section 6 "Processes, signals & systemd" \
  "Every running program is a process with a PID; signals ask or force it to stop." \
  "Factory workers and supervisor restarting crashed machine."

echo "This script is PID $$, parent PID $PPID."
ps -o pid,ppid,stat,comm -p "$$" 2>/dev/null || ps -p "$$" || true
echo "Top processes right now (read-only, first 6 lines):"
ps aux 2>/dev/null | head -n 6 || ps -ef | head -n 6

# Signal demo on OUR OWN child process only — never signal anyone else's.
# The child inherits this script's traps, which is exactly why cleanup()
# checks $BASHPID at the top of this file: the SIGTERM below must stop
# only the sleep, never run the sandbox cleanup early.
sleep 30 &
child_pid=$!
echo "Started demo child 'sleep 30' as PID $child_pid; sending SIGTERM (polite stop)..."
kill -TERM "$child_pid"
wait "$child_pid" 2>/dev/null
echo "Child exited with status $? (143 = 128 + signal 15 SIGTERM). Nothing left running."
note "SIGTERM (15) = please stop, clean up. SIGKILL (9) = force, no cleanup,"
note "use last. SIGHUP (1) often = reload config. SIGINT (2) = Ctrl+C."

print_only
cat <<'EOF'
  # /etc/systemd/system/myapp.service — systemd supervises your app:
  [Unit]
  Description=My Java App
  After=network.target

  [Service]
  User=myapp
  ExecStart=/usr/bin/java -jar /opt/myapp/app.jar
  Restart=on-failure
  RestartSec=5
  Environment=SPRING_PROFILES_ACTIVE=prod

  [Install]
  WantedBy=multi-user.target

  systemctl daemon-reload        # after editing a unit file
  systemctl enable --now myapp   # start now + on every boot
  systemctl status myapp         # is it running? recent log lines?
  journalctl -u myapp -f         # follow this service's logs live
EOF
if have systemctl; then
  echo "systemctl present: $(systemctl --version 2>/dev/null | head -n 1)"
fi

# =============================================================================
# 7. Package management & repositories
# Analogy: an app store for the OS, with verified packages and versions.
# =============================================================================
section 7 "Package management & repositories" \
  "apt/dnf install software plus its dependencies from signed repositories." \
  "App store for OS with verified packages and versions."

for tool in apt apt-get dnf yum apk brew; do
  if have "$tool"; then echo "Package manager found on this machine: $tool ($(command -v "$tool"))"; fi
done
note "This script installs nothing and needs no network."
print_only
cat <<'EOF'
  # Debian/Ubuntu (apt):
  apt update                     # refresh package lists (not the packages)
  apt upgrade                    # install available updates
  apt install -y nginx           # install + dependencies
  apt search redis               # find packages
  apt-cache policy nginx         # which versions exist / are installed
  apt-mark hold nginx            # pin: do not upgrade this one yet
  apt changelog nginx            # read what changed before upgrading

  # RHEL/Fedora (dnf) equivalents:
  dnf check-update && dnf upgrade
  dnf install -y nginx
  dnf history                    # audit / undo past transactions

  Rules: update lists before installing; prefer distro repos over random
  curl | bash installers; test upgrades on staging; reboot if kernel/glibc
  updated (check /var/run/reboot-required on Ubuntu).
EOF

# =============================================================================
# 8. Disk, mounts & storage df du lsblk
# Analogy: cupboard full — or too many small items (inodes)?
# =============================================================================
section 8 "Disk, mounts & storage df du lsblk" \
  "df shows filesystem space, du shows folder sizes, inodes count files not bytes." \
  "Cupboard full vs too many small items (inodes)."

echo "df -h . (space on the filesystem holding the sandbox):"
df -h . 2>/dev/null || df .
echo "df -i . (inode usage — 'disk full' can mean out of inodes):"
df -i . 2>/dev/null || note "df -i not supported here."
echo "du -sh sandbox (how big is our demo folder?):"
du -sh "$SANDBOX" 2>/dev/null || du -s "$SANDBOX"
echo "du: biggest items inside the sandbox:"
du -h "$SANDBOX" 2>/dev/null | sort -hr | head -n 5
if have lsblk; then
  echo "lsblk (block devices / disks and partitions, read-only):"
  lsblk 2>/dev/null | head -n 12 || note "lsblk needs more access here; skipping."
fi
print_only
cat <<'EOF'
  Disk-full triage, in order:
    df -h            # which filesystem is full?
    df -i            # or is it inodes (millions of tiny files)?
    du -xh / 2>/dev/null | sort -hr | head   # biggest folders, one filesystem
    lsof +L1         # deleted-but-still-open files hogging space (restart holder)
    journalctl --disk-usage   # logs are a classic silent filler
  mount / umount attach filesystems; /etc/fstab makes mounts survive reboot.
  LVM idea: physical disk -> volume group (pool) -> logical volumes you can
  resize online, instead of fixed partitions.
EOF

# =============================================================================
# 9. Memory, CPU & performance top vmstat iostat
# Analogy: a kitchen — cooks busy, or waiting for ingredient deliveries?
# =============================================================================
section 9 "Memory, CPU & performance top vmstat iostat" \
  "Load average vs core count tells you if work is queued; swap and IO-wait explain slowness." \
  "Kitchen: cooks busy vs waiting for ingredients delivery."

if have nproc; then echo "CPU cores (nproc): $(nproc)"; fi
if have uptime; then echo "uptime (load averages = runnable+waiting tasks, 1/5/15 min):"; uptime; fi
if [ -r /proc/loadavg ]; then echo "/proc/loadavg: $(cat /proc/loadavg)"; fi
note "Load 8 on 4 cores = twice as much work as cores: queueing, latency rises."
note "Load includes tasks stuck in IO wait (D state), not only CPU-busy ones."
if have free; then
  echo "free -h (RAM and swap; 'available' is the number that matters):"
  free -h
elif [ -r /proc/meminfo ]; then
  grep -E 'MemTotal|MemAvailable|SwapTotal|SwapFree' /proc/meminfo
else
  note "No free//proc/meminfo here; skipping memory readout."
fi
if have vmstat; then
  echo "vmstat 1 2 (r=run queue, wa=IO wait %, si/so=swap in/out):"
  vmstat 1 2 2>/dev/null | tail -n 3 || note "vmstat sample unavailable."
fi
echo "Most memory-hungry processes (read-only):"
ps aux 2>/dev/null | head -n 1
ps aux 2>/dev/null | sort -k4 -nr | head -n 4 || true
print_only
cat <<'EOF'
  top / htop        # live view: %CPU, %MEM, load, per-process
  vmstat 1          # r, b, swap si/so, io bi/bo, cpu us/sy/wa — watch wa & so
  iostat -xz 1      # per-disk utilisation; %util ~100 + high await = disk bound
  Diagnosis order: load vs cores -> CPU us/sy/wa -> memory available/swap
  -> disk %util. Fix the saturated resource, not the loudest symptom.
EOF

# =============================================================================
# 10. Networking tools ip ss curl dig tcpdump
# Analogy: check your address, open doors, phonebook, listen on the line.
# =============================================================================
section 10 "Networking tools ip ss curl dig tcpdump" \
  "Debug in layers: address/route, listening ports, DNS, then the HTTP request itself." \
  "Check address, open doors, phonebook, listen on line."

echo "Hostname: $(hostname 2>/dev/null || echo unknown)"
if have ip; then
  echo "ip -brief address (interfaces and IPs):"
  ip -brief address 2>/dev/null | head -n 8 || ip address 2>/dev/null | head -n 12 || true
  echo "ip route (default gateway = door to the internet):"
  ip route 2>/dev/null | head -n 5 || true
else
  note "ip not installed here; skipping interface readout."
fi
if have ss; then
  echo "ss -tln (TCP ports LISTENING on this machine, read-only):"
  ss -tln 2>/dev/null | head -n 10 || note "ss readout unavailable here."
else
  note "ss not installed here (older equivalent: netstat -tln)."
fi
note "No network traffic is generated by this script."
print_only
cat <<'EOF'
  dig example.com              # DNS: name -> IP? check A/AAAA, TTL, resolver
  dig +trace example.com       # follow delegation from the root down
  curl -v https://example.com  # DNS, TCP, TLS, HTTP — see which layer fails
  curl -I https://example.com  # headers only: status, redirects, cache
  ping -c3 203.0.113.1         # reachability + latency (ICMP may be blocked)
  traceroute example.com       # path hops; where does it stop?
  tcpdump -i eth0 port 443     # packet capture (privileged; last resort)

  Failure decoder:
    "Could not resolve host"  -> DNS problem (dig, /etc/resolv.conf)
    "Connection refused"      -> host reachable, nothing listening / firewall REJECT
    "Connection timed out"    -> packets dropped: firewall, routing, host down
    TLS certificate error     -> expiry, wrong hostname, broken chain (curl -v)
EOF

# =============================================================================
# 11. Logs & journald log rotation
# Analogy: CCTV recordings kept 30 days, older ones overwritten.
# =============================================================================
section 11 "Logs & journald log rotation" \
  "Logs are the black-box recorder; journald centralises them, rotation bounds their size." \
  "CCTV recordings kept 30 days, older overwritten."

mkdir -p "$SANDBOX/logs"
cat > "$SANDBOX/logs/app.log" <<'EOF'
2026-12-18T09:00:01 INFO  app started on port 8080
2026-12-18T09:00:04 INFO  connected to database
2026-12-18T09:02:11 WARN  cache miss rate above 20%
2026-12-18T09:03:47 ERROR payment gateway timeout after 3000ms
2026-12-18T09:03:48 ERROR retry 1 failed: connection reset
2026-12-18T09:04:02 INFO  payment gateway recovered
EOF
echo "Errors only (grep ERROR):"
grep 'ERROR' "$SANDBOX/logs/app.log" || echo "(none)"
echo "Errors + warnings with line numbers (grep -nE):"
grep -nE 'WARN|ERROR' "$SANDBOX/logs/app.log" || echo "(none)"
echo "Last 2 lines (tail — the 'what just happened' view):"
tail -n 2 "$SANDBOX/logs/app.log"
note "tail -f follows a log live; grep -i is case-insensitive; -A2/-B2 add context."
print_only
cat <<'EOF'
  journalctl -u myapp --since "1 hour ago"   # one service, recent window
  journalctl -p err -b                       # errors only, since this boot
  journalctl --disk-usage                    # how much space journals use
  ls /var/log                                # auth.log, syslog, nginx/, ...

  # /etc/logrotate.d/myapp — rotate daily, keep 14, compress old ones:
  /var/log/myapp/*.log {
      daily
      rotate 14
      compress
      missingok
      notifempty
      copytruncate
  }
  Rule: an app that logs forever will fill the disk (see section 8).
EOF

# =============================================================================
# 12. Cron & timers scheduling
# Analogy: an alarm clock for backups/reports — avoid overlapping runs.
# =============================================================================
section 12 "Cron & timers scheduling" \
  "Cron runs commands on a schedule; flock stops two runs overlapping." \
  "Alarm clock for backups/reports; avoid overlapping runs."

note "This script does not read or change any crontab."
print_only
cat <<'EOF'
  Crontab fields:  minute hour day-of-month month day-of-week  command
                     0-59   0-23    1-31        1-12   0-7 (Sun=0/7)

  # Nightly backup at 02:30, locked so a slow run cannot overlap the next,
  # with output appended to a log (cron mail is easy to miss):
  30 2 * * * /usr/bin/flock -n /tmp/backup.lock /opt/scripts/backup.sh >> /var/log/backup.log 2>&1
  */15 * * * * /opt/scripts/healthcheck.sh     # every 15 minutes
  0 9 * * 1 /opt/scripts/weekly-report.sh      # Mondays 09:00

  crontab -e     # edit YOUR crontab        crontab -l   # list it
  Gotchas: cron has a tiny PATH and no shell profile — use absolute paths;
  % means newline in crontab; test the exact command by hand first.

  systemd timer alternative (better logging + dependencies):
  # backup.timer:  OnCalendar=*-*-* 02:30:00   Persistent=true
  # backup.service: ExecStart=/opt/scripts/backup.sh
  # systemctl enable --now backup.timer ; systemctl list-timers
EOF
if have flock; then
  echo "flock is available here ($(command -v flock)) — the overlap guard above would work."
fi

# =============================================================================
# 13. Bash scripting functions & error handling
# Analogy: a recipe with steps, checks, and cleanup if interrupted.
# =============================================================================
section 13 "Bash scripting functions & error handling" \
  "Functions, quoting, traps and explicit checks make scripts safe to rerun." \
  "Recipe with steps, checks, cleanup if interrupted."

greet() {
  local name="$1"                 # local: does not leak outside the function
  echo "Hello, $name"
}
greet "Jazz"

is_positive() { [ "$1" -gt 0 ]; } # return code IS the answer: 0 = yes
if is_positive 5; then echo "is_positive 5  -> yes"; fi
if is_positive -3; then echo "unexpected"; else echo "is_positive -3 -> no (handled)"; fi

# Arrays + loop + case: the three shapes most scripts need.
services=(api worker scheduler)
for svc in "${services[@]}"; do
  case "$svc" in
    api)       echo "$svc: public HTTP service" ;;
    worker)    echo "$svc: background jobs" ;;
    scheduler) echo "$svc: timed tasks" ;;
    *)         echo "$svc: unknown" ;;
  esac
done

# Dry-run pattern: print destructive commands instead of running them.
DRY_RUN=1
run_cmd() {
  if [ "$DRY_RUN" -eq 1 ]; then echo "[dry-run] $*"; else "$@"; fi
}
run_cmd rm -rf "/some/path/that/is/never/touched"

# Validate input early and fail with a useful message (to stderr).
require_nonempty() {
  if [ -z "${1:-}" ]; then
    echo "error: argument must not be empty" >&2
    return 1
  fi
  echo "ok: '$1'"
}
require_nonempty "config.yaml"
require_nonempty "" || echo "(empty input correctly rejected, exit $?)"
note "This script's own trap cleans the sandbox on EXIT/INT/TERM — same pattern."
note "Trap gotcha: children inherit traps, so cleanup checks \$BASHPID to run"
note "only in the main shell (see top of this file) — otherwise signalling a"
note "background child in section 6 would delete the sandbox mid-script."
note "Quote every variable: \"\$file\" survives spaces; \$file splits and globs."
print_only
cat <<'EOF'
  Production script header:
    #!/usr/bin/env bash
    set -euo pipefail        # fail on error / unset var / pipeline failure
    trap 'cleanup' EXIT      # always clean temp files, even on failure
  Check with: bash -n script.sh (syntax) and shellcheck script.sh (lint).
EOF

# =============================================================================
# 14. Environment variables & PATH
# Analogy: name tags visible to child processes; PATH = streets searched.
# =============================================================================
section 14 "Environment variables & PATH" \
  "Exported variables are inherited by child processes; PATH is where commands are found." \
  "Name tags visible to child processes; PATH = search streets."

DEMO_LOCAL="only-in-this-shell"
export DEMO_EXPORTED="visible-to-children"
echo "In this shell:       DEMO_LOCAL=$DEMO_LOCAL  DEMO_EXPORTED=$DEMO_EXPORTED"
bash -c 'echo "In a child shell:    DEMO_LOCAL=${DEMO_LOCAL:-<not visible>}  DEMO_EXPORTED=${DEMO_EXPORTED:-<not visible>}"'
unset DEMO_LOCAL DEMO_EXPORTED
note "export = put it in the environment children inherit. No export = shell-only."

echo "PATH entries (searched left to right for every command):"
printf '%s\n' "$PATH" | tr ':' '\n' | head -n 8
echo "Where does 'ls' come from? command -v ls -> $(command -v ls)"

# Prove PATH lookup with a tool that exists only inside the sandbox.
mkdir -p "$SANDBOX/bin"
printf '#!/bin/sh\necho "hello-tool ran (found via PATH)"\n' > "$SANDBOX/bin/hello-tool"
chmod 755 "$SANDBOX/bin/hello-tool"
(
  PATH="$SANDBOX/bin:$PATH"
  export PATH
  hello-tool
  echo "command -v hello-tool -> $(command -v hello-tool)"
)
note "'command not found' usually = not installed, or its dir is not on PATH."
print_only
cat <<'EOF'
  ~/.bashrc    read by interactive shells (aliases, prompt, PATH tweaks)
  ~/.profile   read by login shells (environment for the whole session)
  export JAVA_HOME=/usr/lib/jvm/java-21
  export PATH="$JAVA_HOME/bin:$PATH"     # prepend: your version wins
  Secrets: never commit them, never echo them into logs; inject via the
  service manager / secret store, and remember env vars are visible in
  /proc/<pid>/environ to the same user — not a vault.
EOF

# =============================================================================
# 15. Archives, compression & rsync
# Analogy: packing a suitcase compressed; sync only the changed clothes.
# =============================================================================
section 15 "Archives, compression & rsync" \
  "tar bundles files, gzip/zstd shrink them, rsync copies only what changed." \
  "Packing suitcase compressed; sync only changed clothes."

mkdir -p "$SANDBOX/archive/project"
echo "readme content" > "$SANDBOX/archive/project/README.txt"
echo "source code"    > "$SANDBOX/archive/project/Main.java"
tar -czf "$SANDBOX/archive/project.tar.gz" -C "$SANDBOX/archive" project
echo "Created archive:"; ls -l "$SANDBOX/archive/project.tar.gz"
echo "tar -tzf lists contents WITHOUT extracting (always look first):"
tar -tzf "$SANDBOX/archive/project.tar.gz"
mkdir -p "$SANDBOX/archive/restored"
tar -xzf "$SANDBOX/archive/project.tar.gz" -C "$SANDBOX/archive/restored"
echo "Extracted to restored/:"; find "$SANDBOX/archive/restored" -type f | sort
note "Flags: c=create x=extract t=list, z=gzip, f=file, -C=change dir first."
note "zstd (-I zstd / .tar.zst) is faster than gzip on modern systems."

if have rsync; then
  mkdir -p "$SANDBOX/archive/sync-target"
  echo "rsync --dry-run first (shows what WOULD copy, copies nothing):"
  rsync -av --dry-run "$SANDBOX/archive/project/" "$SANDBOX/archive/sync-target/"
  echo "Real rsync (trailing slash = copy CONTENTS of project/):"
  rsync -av "$SANDBOX/archive/project/" "$SANDBOX/archive/sync-target/"
  echo "Second run copies nothing — only changes travel:"
  rsync -av "$SANDBOX/archive/project/" "$SANDBOX/archive/sync-target/"
else
  note "rsync not installed here; printed form: rsync -av --dry-run src/ dst/"
  note "Remote form: rsync -avz -e ssh ./project/ user@server:/srv/project/"
fi
if have sha256sum; then
  echo "Checksum proves the copy is identical:"
  sha256sum "$SANDBOX/archive/project/README.txt" "$SANDBOX/archive/sync-target/README.txt" 2>/dev/null \
    || sha256sum "$SANDBOX/archive/project/README.txt"
fi

# =============================================================================
# 16. Git on Linux daily workflow
# Analogy: track changes in a shared notebook, with branches.
# =============================================================================
section 16 "Git on Linux daily workflow" \
  "Branch, commit small, merge back; history is your undo button and audit trail." \
  "Track changes in a shared notebook with branches."

if have git; then
  REPO="$SANDBOX/repo"
  mkdir -p "$REPO"
  git -C "$REPO" init -q
  # Identity is set LOCALLY in this throwaway repo only — your real
  # global git config is never touched.
  git -C "$REPO" config user.name "Linux Examples"
  git -C "$REPO" config user.email "linux-examples@example.invalid"
  git -C "$REPO" config commit.gpgsign false
  main_branch="$(git -C "$REPO" branch --show-current 2>/dev/null || echo main)"
  [ -n "$main_branch" ] || main_branch="main"

  echo "# Demo project" > "$REPO/README.md"
  git -C "$REPO" add README.md
  git -C "$REPO" commit -q -m "docs: initial readme"
  echo "Committed on $main_branch. Status:"; git -C "$REPO" status --short --branch

  git -C "$REPO" checkout -q -b feature/greeting
  echo "Hello from the feature branch" > "$REPO/greeting.txt"
  git -C "$REPO" add greeting.txt
  git -C "$REPO" commit -q -m "feat: add greeting"
  git -C "$REPO" checkout -q "$main_branch"
  git -C "$REPO" merge -q --no-edit feature/greeting
  echo "Merged feature/greeting back into $main_branch. History:"
  git -C "$REPO" log --oneline --graph --all | head -n 6

  echo "work in progress" >> "$REPO/README.md"
  git -C "$REPO" stash push -q -m "wip demo"
  echo "Stashed unfinished work; tree is clean: $(git -C "$REPO" status --porcelain | wc -l) changed file(s)"
  git -C "$REPO" stash pop -q
  echo "Stash popped; change is back. Discarding it inside the sandbox repo:"
  git -C "$REPO" checkout -- README.md
  git -C "$REPO" status --short --branch
else
  note "git not installed here; skipping the live repo demo."
fi
print_only
cat <<'EOF'
  Daily loop:  git pull --rebase   # update, keep history linear
               git checkout -b fix/login-timeout
               git add -p          # stage hunks, review what you commit
               git commit -m "fix: login timeout on slow networks"
               git push -u origin fix/login-timeout   # then open a PR
  Merge conflict: edit the <<<<<<< ======= >>>>>>> block to the correct
  result, git add the file, git commit. Never force-push shared branches;
  use --force-with-lease on your own branch after a rebase.
EOF

# =============================================================================
# 17. Docker basics images containers volumes
# Analogy: a standard tiffin box runs the same meal anywhere; volume = fridge.
# =============================================================================
section 17 "Docker basics images containers volumes" \
  "An image is the recipe+ingredients; a container is one running serving of it." \
  "Standard tiffin box runs same meal anywhere; volume = fridge."

if have docker; then
  echo "Docker CLI present: $(docker --version 2>/dev/null || echo 'version unavailable')"
  note "Version check only — this script builds and runs no containers."
else
  note "Docker not installed here; the examples below are print-only anyway."
fi
print_only
cat <<'EOF'
  # Dockerfile — each instruction is a cached layer; order matters.
  FROM eclipse-temurin:21-jre
  WORKDIR /app
  COPY target/app.jar app.jar
  EXPOSE 8080
  USER nobody
  ENTRYPOINT ["java", "-jar", "app.jar"]

  docker build -t myapp:1.0 .                 # build image from Dockerfile
  docker run -d --name myapp -p 8080:8080 \   # host:container port mapping
      -e SPRING_PROFILES_ACTIVE=prod \
      -v myapp-data:/app/data \               # named volume: data survives
      myapp:1.0                               #   container deletion
  docker ps            # running containers     docker logs -f myapp
  docker exec -it myapp sh                      # shell inside (debugging)
  docker stop myapp && docker rm myapp          # container is disposable

  # compose.yaml — app + database together, with a healthcheck:
  services:
    app:
      build: .
      ports: ["8080:8080"]
      depends_on:
        db: { condition: service_healthy }
    db:
      image: postgres:16
      environment: { POSTGRES_PASSWORD_FILE: /run/secrets/db_password }
      volumes: ["db-data:/var/lib/postgresql/data"]
      healthcheck:
        test: ["CMD-SHELL", "pg_isready -U postgres"]
        interval: 5s
        retries: 10
  volumes: { db-data: {} }
  # docker compose up -d   /   docker compose logs -f   /   docker compose down
EOF
note "Image = immutable template. Container = running instance. Volume ="
note "persistent data. Bind mount (-v /host/path:/app) shares a host folder."

# =============================================================================
# 18. Firewall & hardening ufw/fail2ban
# Analogy: lock all doors, open only reception; ban repeated wrong keys.
# =============================================================================
section 18 "Firewall & hardening ufw/fail2ban" \
  "Default-deny inbound, allow only needed ports, patch, and ban brute-force logins." \
  "Lock all doors, open only reception; ban repeated wrong keys."

note "No firewall rules are read or changed by this script."
if have ss; then
  echo "Your current listening ports are the doors to audit (ss -tln):"
  ss -tln 2>/dev/null | head -n 8 || note "ss readout unavailable here."
fi
print_only
cat <<'EOF'
  # ufw (Ubuntu) — order matters: allow SSH BEFORE enabling, or lock yourself out.
  ufw default deny incoming
  ufw default allow outgoing
  ufw allow OpenSSH            # or: ufw allow 22/tcp
  ufw allow 80,443/tcp         # web traffic only
  ufw enable
  ufw status verbose           # verify the rules you think you set

  # fail2ban — ban IPs after repeated failed logins (/etc/fail2ban/jail.local):
  [sshd]
  enabled  = true
  maxretry = 5
  bantime  = 1h

  Fresh-VPS hardening checklist:
    [ ] key-only SSH, root login disabled (section 5)
    [ ] firewall default-deny, only needed ports open
    [ ] automatic security updates enabled
    [ ] fail2ban watching SSH
    [ ] non-root deploy user with narrow sudo
    [ ] verify from outside: nmap -Pn your-own-host  (only scan hosts you own)
EOF

# =============================================================================
# 19. Monitoring & alerting basics
# Analogy: a watchman plus an alarm — only when action is needed, not noise.
# =============================================================================
section 19 "Monitoring & alerting basics" \
  "Watch the few signals that predict user pain, alert with a runbook attached." \
  "Watchman + alarm only when action needed, not noise."

# A real threshold check, evaluated on this machine, read-only.
disk_pct="$(df -P . 2>/dev/null | awk 'NR==2 {gsub(/%/,"",$5); print $5}')"
check_threshold() {
  # $1 = label, $2 = current %, $3 = warn threshold %
  if [ -z "${2:-}" ]; then
    echo "$1: value unavailable (skipped)"
  elif [ "$2" -ge "$3" ]; then
    echo "$1: ${2}% >= ${3}%  -> ALERT: investigate now (runbook: section 8 triage)"
  else
    echo "$1: ${2}% < ${3}%   -> OK"
  fi
}
check_threshold "Disk usage (.)" "${disk_pct:-}" 85
if have uptime; then echo "Load right now: $(uptime)"; fi
note "Alert on symptoms users feel (error rate, p95 latency, disk-full ETA),"
note "not every blip. Every alert needs: what, how bad, first action (runbook)."
print_only
cat <<'EOF'
  Golden signals: latency, traffic, errors, saturation (CPU/mem/disk/IO).
  Simple stack: node_exporter (host metrics) -> Prometheus (scrape+store)
  -> Grafana (dashboards) -> Alertmanager (route to email/chat/on-call).
  External uptime check (separate network) catches 'whole server down'.
  Example rule: disk > 85% for 10m -> warn; > 95% -> page. Tune thresholds
  from real incidents; delete alerts nobody acts on.
EOF

# =============================================================================
# 20. Backup, restore & disaster recovery
# Analogy: copies at home, bank locker, cloud — and practice opening the locker.
# =============================================================================
section 20 "Backup, restore & disaster recovery" \
  "3-2-1 copies, tested restores, and known RPO/RTO turn disasters into incidents." \
  "Copies at home, bank locker, cloud; practice opening locker."

mkdir -p "$SANDBOX/dr/data" "$SANDBOX/dr/backup" "$SANDBOX/dr/restore"
echo "critical record 1" > "$SANDBOX/dr/data/records.txt"
echo "critical record 2" >> "$SANDBOX/dr/data/records.txt"

# Backup: archive + checksum, exactly like a real nightly job would.
tar -czf "$SANDBOX/dr/backup/data-backup.tar.gz" -C "$SANDBOX/dr" data
if have sha256sum; then
  ( cd "$SANDBOX/dr/backup" && sha256sum data-backup.tar.gz > data-backup.tar.gz.sha256 \
      && sha256sum -c data-backup.tar.gz.sha256 )
fi
ls -l "$SANDBOX/dr/backup"

# Restore drill: a backup you have never restored is a hope, not a backup.
start_epoch="$(date +%s)"
tar -xzf "$SANDBOX/dr/backup/data-backup.tar.gz" -C "$SANDBOX/dr/restore"
end_epoch="$(date +%s)"
echo "Restored contents:"; cat "$SANDBOX/dr/restore/data/records.txt"
if cmp -s "$SANDBOX/dr/data/records.txt" "$SANDBOX/dr/restore/data/records.txt"; then
  echo "Restore verified: restored file is byte-identical to the original."
else
  echo "Restore verification FAILED — this is why we drill." >&2
fi
echo "Restore drill took $((end_epoch - start_epoch))s (that measurement is your RTO evidence)."
cat <<'EOF'
  3-2-1 rule: 3 copies, on 2 different media, 1 off-site/offline.
  RPO = how much data you can afford to lose (backup frequency).
  RTO = how long restore may take (drill it, time it, write it down).
  Protect backups from the same failure: ransomware and rm -rf must not
  reach every copy. Encrypt off-site backups; test restores on a schedule.
EOF

printf '\n============================================================\n'
echo "All 20 Linux sections completed."
echo "Sandbox $SANDBOX will now be deleted by the exit trap."
echo "Nothing outside the sandbox was created, changed, or installed."
exit 0
