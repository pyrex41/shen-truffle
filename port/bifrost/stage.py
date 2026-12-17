"""Prepare verified upstream inputs in the temporary Bifrost checkout."""
import os
from pathlib import Path

v = os.environ["SHEN_KERNEL"]
src = Path(os.environ["BIFROST_KERNEL"])
sha = os.environ["BIFROST_SHA256"]
if (src / "VERSION").read_text().strip() != v:
    raise SystemExit("kernel version mismatch")

def edit(name, old, new):
    path = Path(name)
    text = path.read_text()
    if text.count(old) != 1:
        raise SystemExit(f"review changed anchor in {name}: {old}")
    path.write_text(text.replace(old, new))

tests, extensions = map(int, os.environ["SHEN_SUITE_COUNTS"].split())
if min(tests, extensions) <= 0:
    raise SystemExit("review kernel and extension counts")

import shutil
bare = int(os.environ["SHEN_BARE_COUNT"])
if not 0 < bare <= tests:
    raise SystemExit("review bare suite count")
anchor = 'SUPPORTED = List.of('
edit("src/main/java/com/github/ragnard/shen/Kernels.java", anchor, anchor + f'"{v}", ')
import json
previous = json.loads(Path("bifrost-upgrade.json").read_text())["baseline"]
anchor = f'    {previous}) echo'
edit("scripts/fetch-kernel.sh", anchor, f"    {v}) echo {sha} ;;\n" + anchor)
root = Path("src/main/resources")
shutil.copytree(src / "klambda", root / "klambda" / v)
lib = root / "stlib" / v
shutil.copytree(src / "lib/stlib", lib)
for name in ("LICENSE", "README.txt"):
    shutil.copy2(src / "lib" / name, lib)
dest = Path("src/test/resources/kernel-tests") / v
shutil.copytree(src / "tests", dest)
for name, value in [("VERSION", v), ("EXPECTED_PASSES", tests), ("EXPECTED_PASSES_BARE", bare)]:
    (dest / name).write_text(f"{value}\n")
anchor = "CERTIFIED = List.of("
edit("src/main/java/com/github/ragnard/shen/tools/YggdrasilBuilder.java", anchor, anchor + f'"{v}", ')
