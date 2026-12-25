#!/bin/bash
# usage: render.sh "<src>\t<out>"
IFS=$'\t' read -r src out <<< "$1"
rsvg-convert --keep-aspect-ratio -w 120 -h 120 -f png -o "$out" "$src" 2>/dev/null || echo "FAIL $src" >&2
