#!/usr/bin/env python3
"""Emit a text file as bounded GitHub Actions error annotations."""

from __future__ import annotations

import sys
from pathlib import Path

# GitHub truncates individual annotations to about 4 KiB.
CHUNK_SIZE = 3000
MAX_CHUNKS = 20


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: dump_text.py FILE")
    path = Path(sys.argv[1])
    text = path.read_text(errors="replace") if path.is_file() else "File not found: " + str(path)
    chunks = [text[i : i + CHUNK_SIZE] for i in range(0, len(text), CHUNK_SIZE)] or [""]
    for index, chunk in enumerate(chunks[:MAX_CHUNKS], 1):
        message = f"{path} chunk {index}/{len(chunks)}\n{chunk}"
        message = message.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
        print("::error::" + message[:CHUNK_SIZE + 100])


if __name__ == "__main__":
    main()
