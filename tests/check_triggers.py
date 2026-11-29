#!/usr/bin/env python3
"""Validate authored trigger definitions and their translations."""
from pathlib import Path

languages = {}
for lang in ('english', 'russian', 'germany', 'polish'):
    lines = (Path('res') / (lang + '.txt')).read_bytes().decode('cp1251').splitlines()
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
