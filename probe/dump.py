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

# Full signature dump of the game and NeoForge classes, gzipped.
import gzip
neo = []
for base in [pathlib.Path.home() / '.gradle', root / 'build']:
    for p in base.rglob('*.jar'):
        try:
            with zipfile.ZipFile(p) as z:
                if any(n.startswith(('net/neoforged/neoforge/', 'net/neoforged/api/', 'net/neoforged/bus/', 'net/neoforged/fml/')) and n.endswith('.class') for n in z.namelist()):
                    neo.append(p)
        except zipfile.BadZipFile:
            pass
cp = os.pathsep.join(map(str, jars + neo))
todo = sorted(set(n for n in names if not re.search(r'\$\d', n)))
for p in neo:
    with zipfile.ZipFile(p) as z:
        todo += [n[:-6] for n in z.namelist() if n.startswith('net/neoforged/') and n.endswith('.class') and not re.search(r'\$\d', n)]
todo = sorted(set(todo))
with gzip.open(out / 'signatures.txt.gz', 'wt') as fh:
    for i in range(0, len(todo), 400):
        res = subprocess.run(['javap', '-protected', '-constants', '-classpath', cp] + [t.replace('/', '.') for t in todo[i:i + 400]],
                             capture_output=True, text=True)
        fh.write(res.stdout)
(out / 'jars.txt').write_text('\n'.join(map(str, jars + neo)) + '\n')
print(len(todo), 'classes')
