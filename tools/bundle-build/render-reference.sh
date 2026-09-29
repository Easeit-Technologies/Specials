#!/usr/bin/env bash
# Renders a bundle's web reference screen to bundles/<id>/reference/showcase.png.
# Reduced motion freezes the backdrop and skips the entrance, so the image is stable.
#   tools/bundle-build/render-reference.sh glassmorphism
set -euo pipefail
bundle="$(cd "$(dirname "$0")/../../bundles/$1" && pwd)"
google-chrome --headless=new --hide-scrollbars --force-prefers-reduced-motion \
  --force-device-scale-factor=2 --window-size=412,915 --virtual-time-budget=10000 \
  --screenshot="$bundle/reference/showcase.png" "file://$bundle/platforms/web/example.html"
