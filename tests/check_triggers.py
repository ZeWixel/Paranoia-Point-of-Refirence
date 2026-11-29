#!/usr/bin/env python3
"""Validate authored trigger definitions and their translations."""
from pathlib import Path

languages = {}
for lang in ('english', 'russian', 'germany', 'polish'):
    lines = (Path('res') / (lang + '.txt')).read_bytes().decode('utf-8').splitlines()
    languages[lang] = dict(line.split('=', 1) for line in lines if '=' in line)

for level in range(1, 7):
    lines = (Path('res') / ('level%d.txt' % level)).read_text().splitlines()
    triggers = dict(line.split('=', 1) for line in lines if '=' in line)['TRIGGERS']
    ids = set()
    for record in filter(None, triggers.split(';')):
        coords = [int(part.strip()) for part in record.split(',')]
        assert len(coords) == 4 and coords[3] > 0, (level, record)
        assert coords[3] not in ids, (level, record, 'duplicate id')
        ids.add(coords[3])
        key = 'RADIO_%d_%d' % (level, coords[3])
        for language, values in languages.items():
            assert values.get(key), (level, key, language)
print('Scenario resources validated')

# Short dialogue pages must use available bitmap glyphs and fit narrow screens.
for language, values in languages.items():
    font_name = 'ru' if language == 'russian' else 'en'
    config = dict(line.split('=', 1) for line in (Path('res') / (font_name + '_font.txt')).read_text(encoding='utf-8').splitlines() if '=' in line)
    glyphs, coords = config['CHARS'], [int(x) for x in config['COORDS'].split(',')]
    widths = {glyph: coords[i+1] - coords[i] for i, glyph in enumerate(glyphs)}
    widths[' '] = int(config['SPACE'])
    if font_name == 'ru': widths['Й'], widths['Ё'] = widths['И'], widths['Е']
    for key, script in values.items():
        if not key.startswith('RADIO_'): continue
        for page in script.split('|'):
            assert page.strip(), (language, key, 'empty dialogue page')
            for line in page.split('*'):
                assert all(ch in widths for ch in line), (language, key, 'unsupported glyph')
                # Conservative bound for 128px screens: no individual word may overflow.
                for word in line.split():
                    assert sum(widths[ch] for ch in word) <= 118, (language, key, word)
print('Radio dialogue glyphs and narrow-screen word widths validated')
