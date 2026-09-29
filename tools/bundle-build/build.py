#!/usr/bin/env python3
"""
Assembles a style bundle into build/bundles/<id>/ and a zip next to it.

    python3 tools/bundle-build/build.py <id> [--package com.example.ui.mystyle]

The Compose files are copied from the app itself (listed in bundle.json), so the
code in a bundle is always the code the app runs. Packages are flattened into one
target package that the user renames.
"""
import argparse
import json
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DOCS = ["SKILL.md", "tokens.json", "motion.json", "anti-patterns.md", "checklist.md"]
DIRS = ["components", "reference", "platforms/web"]


def strip_frontmatter(markdown: str) -> tuple[dict, str]:
    match = re.match(r"^---\n(.*?)\n---\n", markdown, re.S)
    if not match:
        return {}, markdown
    meta = dict(line.split(": ", 1) for line in match.group(1).splitlines() if ": " in line)
    return meta, markdown[match.end():]


def adapters(out: Path, bundle: dict, skill: str) -> None:
    """The same instructions, shaped for each AI tool's convention."""
    meta, body = strip_frontmatter(skill)
    where = f"design/{bundle['id']}"
    preface = (
        f"<!-- Generated from {bundle['id']} SKILL.md v{bundle['version']}. "
        f"The full bundle lives in `{where}/`; paths below are relative to it. -->\n"
    )
    adapters_dir = out / "adapters"

    agents = adapters_dir / "AGENTS.md"
    agents.parent.mkdir(parents=True, exist_ok=True)
    agents.write_text(f"# UI style: {bundle['name']}\n\n{preface}\n{body}")

    cursor = adapters_dir / "cursor" / f"{bundle['id']}.mdc"
    cursor.parent.mkdir(parents=True, exist_ok=True)
    cursor.write_text(
        f"---\ndescription: {meta.get('description', bundle['summary'])}\nglobs:\nalwaysApply: false\n---\n{preface}\n{body}"
    )

    copilot = adapters_dir / "copilot-instructions.md"
    copilot.write_text(f"{preface}\n{body}")


def compose_sources(out: Path, bundle: dict, package: str) -> None:
    source_package = bundle["compose"]["sourcePackage"]
    target = out / "platforms" / "compose"
    target.mkdir(parents=True, exist_ok=True)
    import_pattern = re.compile(rf"^import {re.escape(source_package)}\.[\w.]+\.(\w+)$", re.M)
    for relative in bundle["compose"]["sources"]:
        source = ROOT / relative
        text = source.read_text()
        text = re.sub(r"^package [\w.]+$", f"package {package}", text, count=1, flags=re.M)
        # Everything lands in one package, so imports between bundle files disappear.
        text = import_pattern.sub("", text)
        text = re.sub(r"\n{3,}", "\n\n", text)
        if source_package in text:
            sys.exit(f"{relative}: still references {source_package} after flattening")
        (target / source.name).write_text(text)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("id")
    parser.add_argument("--package", help="Kotlin package for the Compose files (default: bundle.json targetPackage)")
    args = parser.parse_args()

    source = ROOT / "bundles" / args.id
    bundle = json.loads((source / "bundle.json").read_text())
    out = ROOT / "build" / "bundles" / args.id
    shutil.rmtree(out, ignore_errors=True)
    out.mkdir(parents=True)

    for name in DOCS:
        shutil.copy(source / name, out / name)
    for name in DIRS:
        if (source / name).exists():
            shutil.copytree(source / name, out / name, dirs_exist_ok=True)

    references = list((out / "reference").glob("*.png"))
    if not references:
        print(f"warning: no reference screenshots. Run tools/bundle-build/render-reference.sh {args.id}", file=sys.stderr)

    compose_sources(out, bundle, args.package or bundle["compose"]["targetPackage"])
    adapters(out, bundle, (source / "SKILL.md").read_text())
    shutil.copy(source / "INSTALL.md", out / "INSTALL.md")

    archive = shutil.make_archive(str(out.parent / f"{args.id}-{bundle['version']}"), "zip", out.parent, args.id)
    files = sum(1 for f in out.rglob("*") if f.is_file())
    print(f"{bundle['name']} {bundle['version']}: {files} files -> {Path(archive).relative_to(ROOT)}")


if __name__ == "__main__":
    main()
