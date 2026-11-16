"""Download a Material Symbols Rounded icon and save it as an Android vector drawable.

Usage: python3 tools/icon.py <icon_name> [filled]
Example: python3 tools/icon.py plumbing        -> res/drawable/ic_plumbing.xml
Icon names: https://fonts.google.com/icons (Material Symbols, Rounded)
"""
import re
import sys
import urllib.request
from pathlib import Path

name = sys.argv[1]
style = "fill1" if len(sys.argv) > 2 else "default"
url = f"https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsrounded/{name}/{style}/24px.svg"
svg = urllib.request.urlopen(url).read().decode()
paths = re.findall(r'<path d="([^"]+)"', svg)
assert paths, "no path found in " + url

# Material Symbols use the viewBox 0 -960 960 960, so the path is moved down by 960.
body = "\n".join(f'    <path android:fillColor="@android:color/white" android:pathData="{d}" />' for d in paths)
xml = f"""<?xml version="1.0" encoding="utf-8"?>
<!-- Material Symbols Rounded: {name} ({style}). Tint it in the layout with app:tint. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960">
  <group android:translateY="960">
{body}
  </group>
</vector>
"""
out = Path(__file__).parent.parent / "android/app/src/main/res/drawable" / f"ic_{name}{'_filled' if style == 'fill1' else ''}.xml"
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text(xml)
print("saved", out)
