#!/usr/bin/env python3
"""
check_proofs.py - run every proof checks.md names, as the project runs it, and write proofs.md.

The mechanical half of verification: did each named test run, and pass, at HEAD; do the build,
type check and lint on checks.md's `Build:` line pass; does each screen check have its picture and
a `matches` row in screens.md; is each walk logged. A model doing this by hand spends most of the
Verifier's time on it and gets it less right than a script, so the Verifier reads proofs.md and
spends its time on judgement.

It knows no test runner. A proof is the project's own command, run as written:

  Run unit: `npx vitest run src/billing --reporter=verbose`   one command, run once
  Proof: run unit | ✓ failed charge suspends                  the line the run must print
  Proof: `bin/rails test test/billing/dunning_test.rb`         run alone, judged by its exit code

A `run` proof passes when every word after `|` appears, in that order, on one line of the run's
output. The words carry the runner's pass marker, so a filter that selects nothing, or a test that
was renamed, reads `no test ran` instead of a green exit code. Commands run one at a time, each
once, with no timeout: a run's own parallelism is whatever the project configured for it. On
Windows they run in Git for Windows' bash, because proofs are written for a POSIX shell.

Two things make a lone Maven proof cheaper without proving less, and both stay inside the same
rule (a selected test that is not seen passing is `no test ran` or `fail`, never a pass):

  - Fresh reports. A lone `mvnw test -Dtest=...` or `mvnw verify -Dit.test=...` proof (`Class`,
    `Class#method`, `Class#m1+m2`, comma lists; no wildcards, no `-pl`/`-f`) is first looked up in
    the JUnit XML the build already left in `<module>/target/surefire-reports` (`failsafe-reports`
    for `verify`). A report counts only when the git tree is clean and the report file is newer than
    every tracked file of the module (`git ls-files`, `target/` excluded), so an edit or a branch
    switch voids it. Every selected test must be there and passed: the row reads `pass (report)`;
    a failed one reads `fail (report)`; a test the reports do not have is run, not assumed.
  - Grouped runs. The proofs left over that are such Maven selections, with the same directory,
    environment, goal and flags, run in one invocation with the union of their selections; each is
    then judged from the reports that run wrote. When that run left no report for a proof and
    exited non-zero (a build failure), the proof runs alone, so one broken test hides no other.
  Anything else (not Maven, not parseable) runs alone, as written.

Usage:
  python3 <skill-dir>/scripts/check_proofs.py <feature> [--root DIR]

Writes .specs/features/<feature>/proofs.md. Exit 0 every proof passed on a clean tree, 1 otherwise,
2 usage error.
"""

import argparse
import os
import re
import shlex
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET

from lean_config import RUN_PROOF_RE, RUN_RE, checks_file

CHECK_RE = re.compile(r"^\**\s*(C\d+)\s*\**\s*[-–—:]\s*(.+)$")
PROOF_RE = re.compile(r"^\**\s*Proof\s*\**\s*:\s*(.+)$", re.IGNORECASE)
BUILD_RE = re.compile(r"^\**\s*Build\s*\**\s*:\s*(.+)$", re.IGNORECASE)
PICTURE_RE = re.compile(r"`?([\w./-]+\.running\.png)`?")
ANSI_RE = re.compile(r"\x1b\[[0-9;?]*[ -/]*[@-~]")
TAIL = 15


def _unquote(text):
    return text.strip().strip("`").strip()


def read_checks(path):
    """(checks [(id, [proof])], runs {name: command}, build commands, walked) outside fenced blocks."""
    checks, runs, build, walked = [], {}, None, False
    current, in_fence = None, False
    with open(path, encoding="utf-8") as f:
        lines = f.readlines()
    for raw in lines:
        line = raw.strip()
        if line.startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        walked = walked or "**Walked:**" in line
        m = CHECK_RE.match(line)
        if m:
            current = (m.group(1), [])
            checks.append(current)
            continue
        r = RUN_RE.match(line)
        if r:
            runs[r.group(1)] = _unquote(r.group(2))
            continue
        b = BUILD_RE.match(line)
        if b and build is None:
            text = b.group(1).strip()
            build = [] if text.lower().startswith("none") else [_unquote(c) for c in text.split(";") if _unquote(c)]
            continue
        p = PROOF_RE.match(line)
        if p and current:
            current[1].append(_unquote(p.group(1)))
    return checks, runs, build or [], walked


def find_bash():
    """Git for Windows' bash.exe, or None. The `bash` on PATH may be WSL's launcher, which runs the
    proof inside Linux against other paths, so the one beside git comes first."""
    try:
        p = subprocess.run(["git", "--exec-path"], capture_output=True, encoding="utf-8", errors="replace")
        if p.returncode == 0:
            # <git>/mingw64/libexec/git-core -> <git>/bin/bash.exe
            bash = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(p.stdout.strip()))), "bin", "bash.exe")
            if os.path.isfile(bash):
                return bash
    except OSError:
        pass
    bash = shutil.which("bash")
    if bash and "\\system32\\" not in bash.lower() and "windowsapps" not in bash.lower():
        return bash
    return None


def shell_of():
    """(bash path or None, label for proofs.md). POSIX keeps /bin/sh; Windows prefers Git Bash."""
    if os.name != "nt":
        return None, "/bin/sh"
    bash = find_bash()
    if bash:
        return bash, bash
    print("check_proofs: WARN - no Git for Windows bash found; proofs run in cmd.exe, which does not "
          "read POSIX shell syntax", file=sys.stderr)
    return None, "cmd.exe (no Git Bash found)"


def run(root, cmd, bash):
    """(exit code, output with ANSI codes stripped)."""
    argv = [bash, "-c", cmd] if bash else cmd
    p = subprocess.run(argv, shell=bash is None, cwd=root, capture_output=True, encoding="utf-8", errors="replace")
    return p.returncode, ANSI_RE.sub("", p.stdout + p.stderr)


def sees(output, expected):
    """Every word of `expected` on one line of `output`, in order, anything between them."""
    words = expected.split()
    if not words:
        return False
    rx = re.compile(".*?".join(re.escape(w) for w in words))
    return any(rx.search(line) for line in output.splitlines())


def screens_verdicts(fdir):
    path = os.path.join(fdir, "screens.md")
    rows = {}
    if os.path.exists(path):
        with open(path, encoding="utf-8") as f:
            lines = f.readlines()
        for line in lines:
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            if len(cells) >= 3 and ".running.png" in cells[0]:
                rows[os.path.basename(cells[0].strip("`"))] = cells[2].lower()
    return rows


def dirty_paths(root):
    """Uncommitted paths outside .specs/: the proofs ran on the working tree, not on HEAD."""
    p = subprocess.run(["git", "status", "--porcelain"], cwd=root, capture_output=True, text=True)
    if p.returncode != 0:
        return []
    return [ln[3:] for ln in p.stdout.splitlines() if ln[3:] and not ln[3:].startswith(".specs/")]


def git_head(root):
    p = subprocess.run(["git", "rev-parse", "--short", "HEAD"], cwd=root, capture_output=True, text=True)
    return p.stdout.strip() if p.returncode == 0 else "unknown"


def tail(output):
    # a fence inside the output would close the block proofs.md puts it in
    return [ln.replace("```", "'''") for ln in output.strip().splitlines()[-TAIL:]] or ["(no output)"]


def cell(text, width=110):
    return text.replace("|", "/").replace("`", "")[:width]


# ---- Maven selections judged from JUnit XML reports -------------------------------------------

MVN_RE = re.compile(r"^(?:cd\s+(\S+)\s*&&\s*)?((?:[A-Za-z_]\w*=\S+\s+)*)((?:\./)?mvnw?)\s+(.+)$")
SELECT_FLAG = {"test": "-Dtest=", "verify": "-Dit.test="}
REPORT_DIR = {"test": "surefire-reports", "verify": "failsafe-reports"}
UNSUPPORTED_FLAGS = ("-pl", "--projects", "-f", "--file", "-rf", "-am", "-amd", "-T")


def parse_selection(value):
    """{class: set of methods, or None for the whole class} from `A,B#m1+m2`, or None if it uses
    anything else (wildcards, exclusions, packages as paths, parameter indexes)."""
    sel = {}
    for item in value.split(","):
        cls, _, methods = item.strip().partition("#")
        if not re.fullmatch(r"[A-Za-z_][\w$.]*", cls) or cls.endswith(".java"):
            return None
        ms = [m for m in methods.split("+") if m] if methods else None
        if methods and (not ms or any(not re.fullmatch(r"[A-Za-z_]\w*", m) for m in ms)):
            return None
        if cls in sel and (sel[cls] is None or ms is None):
            sel[cls] = None
        else:
            sel[cls] = (sel.get(cls) or set()) | set(ms) if ms else None
    return sel or None


def parse_maven(proof):
    """A lone Maven `test`/`verify` selection as a dict, or None when it is anything else."""
    m = MVN_RE.match(proof)
    if not m:
        return None
    try:
        tokens = shlex.split(m.group(4))
    except ValueError:
        return None
    goals = [t for t in tokens if not t.startswith("-")]
    if len(goals) != 1 or goals[0] not in SELECT_FLAG or any(t in UNSUPPORTED_FLAGS for t in tokens):
        return None
    goal, flag = goals[0], SELECT_FLAG[goals[0]]
    at = [i for i, t in enumerate(tokens) if t.startswith(flag)]
    if len(at) != 1:
        return None
    sel = parse_selection(tokens[at[0]][len(flag):])
    if sel is None:
        return None
    rest = tuple(t for i, t in enumerate(tokens) if i != at[0])
    return {"dir": m.group(1) or ".", "env": m.group(2), "tool": m.group(3), "goal": goal,
            "rest": rest, "sel": sel, "flag": flag, "tokens": tokens, "at": at[0]}


def union_command(parsed, members):
    """One command running the union of the members' selections, flags and order as the first wrote them."""
    union = {}
    for sel in members:
        for cls, ms in sel.items():
            if cls in union and (union[cls] is None or ms is None):
                union[cls] = None
            else:
                union[cls] = (union.get(cls) or set()) | (ms or set()) if ms else None
    value = ",".join(c if ms is None else f"{c}#{'+'.join(sorted(ms))}" for c, ms in union.items())
    tokens = [parsed["flag"] + value if i == parsed["at"] else t for i, t in enumerate(parsed["tokens"])]
    cd = f"cd {parsed['dir']} && " if parsed["dir"] != "." else ""
    return f"{cd}{parsed['env']}{parsed['tool']} {shlex.join(tokens)}"


def newest_source(root, module, cache):
    """Newest mtime among the tracked files under `module`, `target/` excluded (None if unknown)."""
    if module not in cache:
        p = subprocess.run(["git", "ls-files", "-z", "--", module], cwd=root, capture_output=True)
        newest = None
        if p.returncode == 0:
            base = os.path.normpath(module)
            for rel in p.stdout.decode("utf-8", "replace").split("\0"):
                inside = os.path.relpath(rel, base) if rel else ""
                if not rel or inside.split(os.sep)[0] == "target":
                    continue
                try:
                    t = os.path.getmtime(os.path.join(root, rel))
                except OSError:
                    continue
                newest = t if newest is None else max(newest, t)
        cache[module] = newest
    return cache[module]


def read_reports(directory):
    """[(path, mtime, [(classname, name, status)])] for each TEST-*.xml in `directory`."""
    out = []
    if not os.path.isdir(directory):
        return out
    for name in sorted(os.listdir(directory)):
        if not (name.startswith("TEST-") and name.endswith(".xml")):
            continue
        path = os.path.join(directory, name)
        try:
            tree = ET.parse(path)
            mtime = os.path.getmtime(path)
        except (ET.ParseError, OSError):
            continue
        cases = []
        for tc in tree.getroot().iter("testcase"):
            status = "passed"
            if tc.find("failure") is not None or tc.find("error") is not None:
                status = "failed"
            elif tc.find("skipped") is not None:
                status = "skipped"
            cases.append((tc.get("classname") or "", tc.get("name") or "", status))
        out.append((path, mtime, cases))
    return out


def class_matches(classname, wanted):
    if "." in wanted:
        return classname == wanted or classname.startswith(wanted + "$")
    return classname.split(".")[-1].split("$")[0] == wanted


def method_matches(name, method):
    return name == method or name.startswith((method + "(", method + "["))


def judge_reports(parsed, root, cache):
    """'pass', 'fail', or None (cannot be judged from fresh reports: missing, stale or unseen)."""
    newest = newest_source(root, parsed["dir"], cache)
    if newest is None:
        return None
    reports = read_reports(os.path.join(root, parsed["dir"], "target", REPORT_DIR[parsed["goal"]]))
    verdict = "pass"
    for cls, methods in parsed["sel"].items():
        seen = []
        for path, mtime, cases in reports:
            hit = [c for c in cases if class_matches(c[0], cls)]
            if methods is not None:
                hit = [c for c in hit if any(method_matches(c[1], m) for m in methods)]
            if hit:
                if mtime <= newest:
                    return None  # a report this proof relies on is older than the sources
                seen += hit
        if methods is not None:
            for m in methods:
                if not any(method_matches(c[1], m) for c in seen):
                    return None
        if not any(c[2] != "skipped" for c in seen):
            return None
        if any(c[2] == "failed" for c in seen):
            verdict = "fail"
    return verdict


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[1])
    ap.add_argument("feature")
    ap.add_argument("--root", default=".")
    a = ap.parse_args(argv)
    root = os.path.abspath(a.root)
    fdir = os.path.join(root, ".specs", "features", a.feature)
    checks_path = checks_file(fdir)
    if not os.path.exists(checks_path):
        print(f"check_proofs: no checks.md (or tasks.md) under {fdir}", file=sys.stderr)
        return 2
    checks, runs, build, walked = read_checks(checks_path)
    screens = screens_verdicts(fdir)
    bash, shell_label = shell_of()

    used_runs, lone = [], []
    for _, proofs in checks:
        for proof in proofs:
            m = RUN_PROOF_RE.match(proof)
            if m and m.group(1) in runs and m.group(1) not in used_runs:
                used_runs.append(m.group(1))
            elif not m and proof and not proof.lower().startswith(("browser", "walk")) and proof not in lone:
                lone.append(proof)
    results = {}  # command -> (exit code, output), for every command that ran
    ran = []      # lone commands in the order they ran, for the Output section
    verdicts = {}  # lone proof -> result text, when it was judged from reports
    for name in used_runs:
        results.setdefault(runs[name], run(root, runs[name], bash))

    parsed = {p: parse_maven(p) for p in lone}
    parsed = {p: v for p, v in parsed.items() if v}
    clean, cache = not dirty_paths(root), {}
    pending = []
    for proof in lone:
        v = judge_reports(parsed[proof], root, cache) if clean and proof in parsed else None
        if v:
            verdicts[proof] = "pass (report)" if v == "pass" else "**fail** (report)"
        else:
            pending.append(proof)
    def shape(proof):
        q = parsed[proof]
        return (q["dir"], q["env"], q["tool"], q["goal"], q["rest"])

    groups = {}
    for proof in pending:
        if proof in parsed:
            groups.setdefault(shape(proof), []).append(proof)
    alone = [p for p in pending if p not in parsed or len(groups[shape(p)]) < 2]
    for members in groups.values():
        if len(members) < 2:
            continue
        cmd = union_command(parsed[members[0]], [parsed[p]["sel"] for p in members])
        results[cmd] = run(root, cmd, bash)
        ran.append(cmd)
        for proof in members:
            v = judge_reports(parsed[proof], root, cache)
            if v:
                verdicts[proof] = "pass" if v == "pass" else "**fail**"
            elif results[cmd][0] == 0:
                verdicts[proof] = "**no test ran**"
            else:
                alone.append(proof)  # the grouped run left nothing for it: run it by itself
    for proof in alone:
        results[proof] = run(root, proof, bash)
        ran.append(proof)
        verdicts[proof] = "**fail**" if results[proof][0] else "pass"

    rows = []
    for cid, proofs in checks:
        for proof in proofs or [""]:
            low = proof.lower()
            m = RUN_PROOF_RE.match(proof)
            result = "pass"
            if not proof:
                result, proof = "**no proof**", "(none)"
            elif low.startswith("browser"):
                pic = PICTURE_RE.search(proof)
                pic = os.path.basename(pic.group(1)) if pic else None
                on_disk = pic and any(pic in fs for _, _, fs in os.walk(fdir))
                verdict = screens.get(pic or "", "")
                if not on_disk:
                    result = "**no picture**"
                elif not verdict.startswith("matches"):
                    result = f"**{verdict or 'not judged'}** (screens.md)"
            elif low.startswith("walk"):
                result = "pass (Walked)" if walked else "**no Walked line**"
            elif m:
                if m.group(1) not in runs:
                    result = f"**no such run** - no `Run {m.group(1)}:` line"
                else:
                    code, output = results[runs[m.group(1)]]
                    if not sees(output, _unquote(m.group(2))):
                        result = "**fail**" if code else "**no test ran**"
            else:
                result = verdicts[proof]
            rows.append((cid, proof, result))

    for name in used_runs:
        code, _ = results[runs[name]]
        if code:
            rows.append((f"Run {name}", runs[name], f"**fail** - exit {code}"))
    for cmd in build:
        code, output = run(root, cmd, bash)
        lines = output.strip().splitlines()
        error = next((ln for ln in lines if "error" in ln.lower()), lines[-1] if lines else "")
        rows.append(("Build", cmd, "pass" if code == 0 else f"**fail** - {cell(error.strip(), 100)}"))
    failed = sum(1 for _, _, res in rows if not res.startswith("pass"))

    dirty = dirty_paths(root)
    out = [f"# {a.feature} proofs", "",
           f"**HEAD**: {git_head(root)}",
           f"**Tree**: {'clean' if not dirty else 'dirty - ' + ', '.join(dirty[:5])}",
           f"**Shell**: {shell_label}",
           f"**Result**: {len(rows) - failed} pass, {failed} fail", "",
           "| Check | Proof | Result |", "| --- | --- | --- |"]
    out += [f"| {c} | `{cell(p)}` | {res} |" for c, p, res in rows]
    if results:
        out += ["", "## Output", ""]
        for name in used_runs:
            code, output = results[runs[name]]
            out += [f"`Run {name}` - exit {code}", "", "```", *tail(output), "```", ""]
        for proof in ran:
            code, output = results[proof]
            out += [f"`{cell(proof)}` - exit {code}", "", "```", *tail(output), "```", ""]
    with open(os.path.join(fdir, "proofs.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(out).rstrip() + "\n")
    print("\n".join(out[2:6]))
    for c, p, res in rows:
        if not res.startswith("pass"):
            print(f"  {c}: {res} - {p[:80]}")
    return 0 if failed == 0 and not dirty else 1


if __name__ == "__main__":
    sys.exit(main())
