"""Fuji Remote's app icon, in Nova 2's app icon family (Nova_Visuals' tools/app_icon.py, copied beside this file as
assets/app_icon.py): on black, a rangefinder camera drawn in one light grey line (its body, its lens, the shutter
button), its viewfinder window in clay, and the light's small bright point at its top right corner.

Writes, run from the repository root (needs numpy and Pillow):
  app/src/main/res/mipmap-*dpi/ic_launcher_{background,foreground}.webp   the adaptive icon's layers
  app/src/main/res/drawable/ic_launcher_monochrome.xml                    the themed-icon silhouette
  assets/icon.png                                                         the icon for the README

    python3 assets/make_icon.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import app_icon as A  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def main():
    A.write_res('fuji', os.path.join(ROOT, 'app/src/main/res'))
    A.render('fuji', 512, A.LEGACY, shape=0.22).save(os.path.join(ROOT, 'assets/icon.png'))


if __name__ == '__main__':
    main()
