"""Lists the game classes and prints member signatures (javap) for the names in classes.txt."""
import os, re, subprocess, zipfile, pathlib

root = pathlib.Path(__file__).resolve().parent.parent
out = root / 'probe-out'
(out / 'api').mkdir(parents=True, exist_ok=True)

jars = []
for base in [root / 'build', pathlib.Path.home() / '.gradle', pathlib.Path.home() / '.neoforge']:
    if base.exists():
        for p in base.rglob('*.jar'):
            if p.stat().st_size > 5_000_000:
                try:
                    with zipfile.ZipFile(p) as z:
                        z.getinfo('net/minecraft/world/entity/Mob.class')
                    jars.append(p)
                except (KeyError, zipfile.BadZipFile):
                    pass
jars.sort(key=lambda p: ('patched' not in p.name, 'build' not in str(p), -p.stat().st_mtime))
print('\n'.join(map(str, jars)))
jar = jars[0]
names = []
with zipfile.ZipFile(jar) as z:
    for n in z.namelist():
        if n.endswith('.class') and (n.startswith('net/minecraft/') or n.startswith('com/mojang/')):
            names.append(n[:-6])
(out / 'classlist.txt').write_text('\n'.join(sorted(n for n in names if not re.search(r'\$\d', n))) + '\n')

by_simple = {}
for n in names:
    by_simple.setdefault(n.rsplit('/', 1)[-1], []).append(n)

wanted = (root / 'probe' / 'classes.txt').read_text().split()
missing = []
for w in wanted:
    hits = by_simple.get(w) or ([w.replace('.', '/')] if w.replace('.', '/') in names else [])
    if not hits:
        missing.append(w)
        continue
    cp = os.pathsep.join(map(str, jars))
    res = subprocess.run(['javap', '-protected', '-constants', '-classpath', cp] + [h.replace('/', '.') for h in hits],
                         capture_output=True, text=True)
    (out / 'api' / (w.replace('$', '_') + '.txt')).write_text(res.stdout + res.stderr)
(out / 'missing.txt').write_text('\n'.join(missing) + '\n')
(out / 'jars.txt').write_text('\n'.join(map(str, jars)) + '\n')
