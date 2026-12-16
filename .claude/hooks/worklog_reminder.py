"""코드나 SQL이 바뀌었는데 오늘 작업 로그가 없으면 세션에 한 번만 알린다. 작업을 막지는 않는다."""
import datetime
import json
import os
import pathlib
import re
import subprocess
import sys

WATCHED = ["src", "sql", "compose.yaml", "build.gradle.kts"]


def git(root, *args):
    return subprocess.run(["git", "-C", str(root), *args], capture_output=True, text=True).stdout.strip()


def main():
    event = json.load(sys.stdin)
    root = pathlib.Path(os.environ.get("CLAUDE_PROJECT_DIR") or event.get("cwd") or ".")
    today = datetime.date.today()

    log = root / "docs" / "worklog" / f"{today:%Y-%m}.md"
    if log.exists() and re.search(rf"^## {today}\b", log.read_text(encoding="utf-8"), re.M):
        return

    changed = git(root, "status", "--porcelain", "--", *WATCHED) or git(
        root, "log", f"--since={today} 00:00", "--format=%h", "--", *WATCHED
    )
    if not changed:
        return

    session = re.sub(r"[^\w-]", "", event.get("session_id", "")) or "unknown"
    marker = root / ".git" / f"worklog-reminded-{session}-{today}"
    if marker.exists():
        return
    marker.touch()
    print(json.dumps({"systemMessage": f"코드가 바뀌었는데 {today} 작업 로그가 없어요. /session-wrap 으로 남겨 주세요."}, ensure_ascii=False))


if __name__ == "__main__":
    main()
