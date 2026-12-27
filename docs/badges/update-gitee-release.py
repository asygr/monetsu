#!/usr/bin/env python3
"""Refresh only the Gitee release badge, as in earlier releases."""
from release_badges import GITEE, update


if __name__ == "__main__":
    raise SystemExit(0 if update("Gitee", GITEE) else 1)
