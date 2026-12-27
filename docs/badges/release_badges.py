"""Refresh release badges independently from the two official APIs. Keep the last valid SVG on failure."""
import json
import re
import subprocess
import sys
from pathlib import Path
from urllib.error import URLError
from urllib.request import Request, urlopen
from xml.sax.saxutils import escape

GITEE = (
    "https://api.gitee.com/api/v5/repos/monetcarlos/monetsu/releases/latest",
    "https://gitee.com/api/v5/repos/monetcarlos/monetsu/releases/latest",
)
GITHUB = ("https://api.github.com/repos/monetcarlos2026/MonetSU/releases/latest",)


def valid_tag(tag):
    return isinstance(tag, str) and re.fullmatch(r"[vV]?\d+(?:\.\d+){1,4}(?:[-+][A-Za-z0-9.-]{1,24})?", tag)


def read_latest(endpoints):
    # Prefer the authenticated GitHub CLI when available. Public requests
    # from shared networks can hit the anonymous API rate limit.
    if endpoints == GITHUB:
        try:
            tag = subprocess.check_output(
                ["gh", "api", "repos/monetcarlos2026/MonetSU/releases/latest", "--jq", ".tag_name"],
                text=True, stderr=subprocess.DEVNULL, timeout=15,
            ).strip()
            if valid_tag(tag):
                return tag
        except (OSError, subprocess.SubprocessError):
            pass
    for endpoint in endpoints:
        try:
            request = Request(endpoint, headers={"User-Agent": "MonetSU-release-badge/1.0", "Accept": "application/json"})
            with urlopen(request, timeout=15) as response:
                release = json.load(response)
            tag = release.get("tag_name", "")
            if valid_tag(tag):
                return tag
        except (URLError, TimeoutError, ValueError, AttributeError):
            continue
    raise RuntimeError("Latest release unavailable, keeping the existing badge")


def render(platform, tag):
    label_width, color = {"GitHub": (49, "#1855a5"), "Gitee": (39, "#aa403d")}[platform]
    center = label_width / 2 + 1
    text_width = max(41, round(len(tag) * 6.45))
    value_width = text_width + 10
    width = label_width + value_width
    value_center = label_width + value_width / 2
    tag = escape(tag)
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="20" viewBox="0 0 {width} 20" role="img" aria-label="{platform}: {tag}">
  <title>{platform}: {tag}</title>
  <defs>
    <clipPath id="clip"><rect width="{width}" height="20" rx="3"/></clipPath>
    <linearGradient id="shade" x2="0" y2="100%"><stop offset="0" stop-color="#bbb" stop-opacity=".1"/><stop offset="1" stop-opacity=".1"/></linearGradient>
  </defs>
  <g clip-path="url(#clip)">
    <rect width="{label_width}" height="20" fill="#343e50"/>
    <rect x="{label_width}" width="{value_width}" height="20" fill="{color}"/>
    <rect width="{width}" height="20" fill="url(#shade)"/>
  </g>
  <g font-family="Verdana,Geneva,DejaVu Sans,sans-serif" font-size="11" text-anchor="middle" fill="#fff">
    <g fill="#010101" opacity=".3"><text x="{center:g}" y="15">{platform}</text><text x="{value_center:g}" y="15">{tag}</text></g>
    <text x="{center:g}" y="14">{platform}</text><text x="{value_center:g}" y="14">{tag}</text>
  </g>
</svg>
'''


def update(platform, endpoints):
    target = Path(__file__).with_name(f"download-{platform.lower()}.svg")
    try:
        version = read_latest(endpoints)
    except RuntimeError as error:
        print(platform, error, file=sys.stderr)
        return False
    image = render(platform, version)
    if not target.exists() or target.read_text(encoding="utf-8") != image:
        target.write_text(image, encoding="utf-8")
    print(platform, version)
    return True


if __name__ == "__main__":
    results = [update("GitHub", GITHUB), update("Gitee", GITEE)]
    sys.exit(0 if all(results) else 1)
