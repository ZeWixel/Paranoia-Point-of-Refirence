#!/usr/bin/env python3
"""Verify the simple story resources and bitmap-font coverage without a phone."""
from pathlib import Path

for language, prefix in [('en', 'story'), ('ru', 'story_ru')]:
    chars = (Path('res') / (language + '_font.txt')).read_bytes().decode('cp1251').split('CHARS=')[1].splitlines()[0]
    allowed = set(chars + ' *|\n\r')
    if language == 'ru':
        allowed.update('ЙЁ')  # Font substitutes И and Е for these missing glyphs.
    for level in range(1, 7):
        text = (Path('res') / (prefix + str(level) + '.txt')).read_bytes().decode('cp1251')
        assert all(page.strip() for page in text.split('|')), (language, level, 'empty page')
        missing = set(text) - allowed
        assert not missing, (language, level, missing)
print('Story resource checks passed')
