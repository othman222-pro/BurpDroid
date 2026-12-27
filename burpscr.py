#!/usr/bin/env python3
"""
BurpDroid batch file installer.

Usage:
    python3 burpscr.py <batch_file> [--overwrite]
"""

import sys
import os
from pathlib import Path

FILE_MARKER = "### FILE:"
DEL_MARKER = "### DELETE:"
CONTENT_START = "<<BURPDROID>>"
CONTENT_END = "<</BURPDROID>>"


def parse_batch(batch_path):
    with open(batch_path, "r", encoding="utf-8") as f:
        lines = f.readlines()

    operations = []
    i = 0
    while i < len(lines):
        line = lines[i].rstrip("\n")

        if line.startswith(FILE_MARKER):
            path = line[len(FILE_MARKER):].strip()
            i += 1
            while i < len(lines) and lines[i].strip() != CONTENT_START:
                i += 1
            i += 1
            content_lines = []
            while i < len(lines) and lines[i].strip() != CONTENT_END:
                content_lines.append(lines[i])
                i += 1
            operations.append({"action": "write", "path": path,
                               "content": "".join(content_lines)})
        elif line.startswith(DEL_MARKER):
            path = line[len(DEL_MARKER):].strip()
            operations.append({"action": "delete", "path": path})
        i += 1

    return operations


def execute_operations(operations, overwrite=False):
    created = updated = skipped = deleted = failed = 0

    for op in operations:
        try:
            if op["action"] == "write":
                path = Path(op["path"])
                exists = path.exists()

                if exists and not overwrite:
                    print(f"⚠️  SKIP (exists): {path}")
                    skipped += 1
                    continue

                path.parent.mkdir(parents=True, exist_ok=True)
                with open(path, "w", encoding="utf-8") as f:
                    f.write(op["content"])

                if exists:
                    print(f"♻️  UPDATED: {path}")
                    updated += 1
                else:
                    print(f"✅ CREATED: {path}")
                    created += 1

            elif op["action"] == "delete":
                path = Path(op["path"])
                if path.exists():
                    path.unlink()
                    print(f"🗑️  DELETED: {path}")
                    deleted += 1
                else:
                    print(f"⚠️  NOT FOUND: {path}")
                    skipped += 1

        except Exception as e:
            print(f"❌ FAILED: {op['path']} — {e}")
            failed += 1

    print("\n" + "=" * 60)
    print(f"Created:  {created}")
    print(f"Updated:  {updated}")
    print(f"Skipped:  {skipped}")
    print(f"Deleted:  {deleted}")
    print(f"Failed:   {failed}")
    print("=" * 60)
    return failed == 0


def main():
    if len(sys.argv) < 2:
        print("Usage: python3 burpscr.py <batch_file> [--overwrite]")
        sys.exit(1)

    batch_path = sys.argv[1]
    overwrite = "--overwrite" in sys.argv

    if not os.path.exists(batch_path):
        print(f"❌ File not found: {batch_path}")
        sys.exit(1)

    operations = parse_batch(batch_path)
    print(f"📦 Parsed {len(operations)} operations from {batch_path}\n")

    ok = execute_operations(operations, overwrite)
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
