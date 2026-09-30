#!/usr/bin/env python3
"""Build the same distributable ZIPs into Android's generated assets."""
import json
import shutil
import subprocess
import sys
from pathlib import Path

root = Path(__file__).resolve().parents[2]
out = Path(sys.argv[1]) / 'bundles'
shutil.rmtree(out, ignore_errors=True)
out.mkdir(parents=True)
catalog = []
for manifest in sorted((root / 'bundles').glob('*/bundle.json')):
    bundle = json.loads(manifest.read_text())
    subprocess.run([sys.executable, str(root / 'tools/bundle-build/build.py'), bundle['id']], check=True)
    archive = f"{bundle['id']}-{bundle['version']}.zip"
    shutil.copyfile(root / 'build/bundles' / archive, out / archive)
    catalog.append({key: bundle[key] for key in ('id', 'name', 'version', 'summary')} | {'archive': archive})
(out / 'catalog.json').write_text(json.dumps(catalog))
