"""Shared helpers for the Noctelia generator."""
import json, os, shutil, re, sys
sys.path.insert(0, os.path.dirname(__file__))
import nbt
from nbt import Byte, Short, Long, Float, Double

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'src', 'main', 'resources')
NS = 'noctelia'
VERSION = '2.0.0'
DATA_VERSION = 5141
VANILLA = os.environ.get('NOC_VANILLA', '/home/claude/vanilla')

LANG_PT, LANG_EN = {}, {}
FUNCTIONS = {}

def reset():
    if os.path.isdir(OUT):
        shutil.rmtree(OUT)
    os.makedirs(OUT)

def path(rel):
    p = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p

def wj(rel, obj):
    with open(path(rel), 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, indent=1)

def data(rel, obj, ns=NS):
    wj('data/%s/%s.json' % (ns, rel), obj)

def asset(rel, obj, ns=NS):
    wj('assets/%s/%s.json' % (ns, rel), obj)

def vanilla_json(rel):
    with open(os.path.join(VANILLA, 'data-json', 'data', 'minecraft', rel)) as f:
        return json.load(f)

def fn(name, lines):
    """Register a function. `lines` is a str block or list."""
    if isinstance(lines, str):
        lines = lines.split('\n')
    out = [l.strip() for l in lines]
    out = [l for l in out if l]
    assert name not in FUNCTIONS, 'duplicate function ' + name
    FUNCTIONS[name] = out

def flush_functions():
    for name, lines in FUNCTIONS.items():
        with open(path('data/%s/function/%s.mcfunction' % (NS, name)), 'w', encoding='utf-8') as f:
            f.write('\n'.join(lines) + '\n')

# ---------------------------------------------------------------- text
def T(key, pt, en, **style):
    """Translatable component with Portuguese fallback (works without the resource pack)."""
    full = NS + '.' + key
    if full in LANG_PT and LANG_PT[full] != pt:
        raise ValueError('lang key collision %s: %r vs %r' % (full, LANG_PT[full], pt))
    LANG_PT[full] = pt
    LANG_EN[full] = en
    c = {'translate': full, 'fallback': pt}
    c.update(style)
    return c

def L(text, **style):
    c = {'text': text}
    c.update(style)
    return c

_BARE = re.compile(r'^[A-Za-z0-9_\-.+]+$')

def snbt(v):
    if isinstance(v, bool):
        return 'true' if v else 'false'
    if isinstance(v, Byte):
        return '%db' % v
    if isinstance(v, Short):
        return '%ds' % v
    if isinstance(v, Long):
        return '%dL' % v
    if isinstance(v, Float):
        return '%sf' % _num(v)
    if isinstance(v, int):
        return str(int(v))
    if isinstance(v, float):
        return '%sd' % _num(v)
    if isinstance(v, str):
        return '"' + v.replace('\\', '\\\\').replace('"', '\\"').replace('\n', '\\n') + '"'
    if isinstance(v, (list, tuple)):
        return '[' + ','.join(snbt(x) for x in v) + ']'
    if isinstance(v, dict):
        return '{' + ','.join((k if _BARE.match(k) else snbt(k)) + ':' + snbt(x) for k, x in v.items()) + '}'
    raise TypeError(type(v))

def _num(v):
    r = repr(float(v))
    if 'e' in r:
        r = ('%.8f' % float(v)).rstrip('0') + '0'
    return r

# ---------------------------------------------------------------- menu actions (players without op may only /trigger)
MENU = []

def menu_cmd(func):
    """Command string a dialog button can run to call noctelia function `func` as the player."""
    if func not in MENU:
        MENU.append(func)
    return 'trigger noc.menu set %d' % (MENU.index(func) + 1)

def button(label, func=None, dialog=None, cmd=None, width=None, tooltip=None):
    b = {'label': label}
    if tooltip:
        b['tooltip'] = tooltip
    if width:
        b['width'] = width
    if func:
        b['action'] = {'type': 'minecraft:run_command', 'command': menu_cmd(func)}
    elif dialog:
        b['action'] = {'type': 'minecraft:show_dialog', 'dialog': dialog}
    elif cmd:
        b['action'] = {'type': 'minecraft:run_command', 'command': cmd}
    return b
