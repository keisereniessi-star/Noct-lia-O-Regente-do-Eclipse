"""Original procedural + hand-drawn pixel art."""
import random, math
from PIL import Image, ImageDraw
from lib import path

def rgb(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

def shade(c, f):
    return (max(0, min(255, int(c[0]*f))), max(0, min(255, int(c[1]*f))), max(0, min(255, int(c[2]*f))), c[3])

def save(img, rel):
    img.save(path('assets/noctelia/textures/%s.png' % rel), optimize=True)

def outline(img, col=(20, 10, 34, 255)):
    w, h = img.size
    src = img.load()
    out = img.copy(); px = out.load()
    for y in range(h):
        for x in range(w):
            if src[x, y][3] == 0:
                for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)):
                    nx, ny = x+dx, y+dy
                    if 0 <= nx < w and 0 <= ny < h and src[nx, ny][3] > 0:
                        px[x, y] = col; break
    return out

def art(rows, pal, outl=True):
    """rows: list of strings (<=16x16). '.' transparent."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    h = len(rows); w = max(len(r) for r in rows)
    ox, oy = (16 - w)//2, (16 - h)//2
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((ox+x, oy+y), rgb(pal[ch]))
    return outline(img) if outl else img

# ------------------------------------------------------------------ item art
GEM = ["....ll....",
       "...lwwm...",
       "..lwwmmm..",
       ".lwwmmmmm.",
       "lwwmmmmmdd",
       "lmmmmmmddd",
       ".mmmmmddd.",
       "..mmmddd..",
       "...mddd...",
       "....dd...."]
INGOT = ["......llll..",
         "....llwwwwm.",
         "..llwwwwwmmd",
         "llwwwwwmmmdd",
         "lmmmmmmmmdd.",
         "mmmmmmmddd..",
         ".dddddddd..."]
STARSHARD = [".......w......",
             "......wl......",
             "......ll......",
             ".....llm......",
             "wllllmmmmlllw.",
             "..lmmmmmmmm...",
             "....mmmmmd....",
             "....mmddmm....",
             "...mmd..dmm...",
             "...md....dm...",
             "..d.......d..."]
CRYSTAL = [".....w......",
           "....wlm.....",
           "....wlm..w..",
           "..w.llm.wlm.",
           ".wlmllm.llm.",
           ".llmllm.llm.",
           ".llmllmdllm.",
           "..lmllmmlm..",
           "...dmmmmd...",
           "....dddd...."]
ANTLER = ["w......w......",
          "lw....wl...w..",
          ".l.w..l...wl..",
          ".lwl..l..wl...",
          "..lm..lmwl....",
          "...lm..lm.....",
          "....lmmm......",
          "......mm......",
          ".......md.....",
          "........md....",
          ".........dd..."]
DUST = ["......w.......",
        "..w.......l...",
        "......ll......",
        ".....lwwl..w..",
        "...llwwmmm....",
        "..lwwmmmmmm...",
        ".lmmmmwmmmmm..",
        "lmmmmmmmmmdmm.",
        "ddmmddmmmddddd"]
SILK = ["..llllll....",
        ".lwwwwwwl...",
        "lwmlmlmlwl..",
        "lmwmwmwmwl..",
        ".lmlmlmlwwl.",
        "..lwwwwwlml.",
        "...llllll.ml",
        "...........m"]
SHADE = [".....mm.....",
         "....mllm....",
         "...mlwlmm...",
         "...mlwlmmd..",
         "..mmlllmmd..",
         "..dmmlmmmdd.",
         ".d.dmmmmd.d.",
         "....dmmd....",
         "...d.dd.....",
         "......d....."]
CORE = ["...dddddd...",
        "..dmmmmmmd..",
        ".dmmlwwlmmd.",
        "dmmlwwwwlmmd",
        "dmmwwllwwmmd",
        "dmmwwllwwmmd",
        "dmmlwwwwlmmd",
        ".dmmlwwlmmd.",
        "..dmmmmmmd..",
        "...dddddd..."]
SPORE = ["....llll....",
         "..llwwllml..",
         ".lwwlllllml.",
         ".llllwwllml.",
         "lmmlllllmmmd",
         ".ddddddddd..",
         "....sss.....",
         "....ssz.....",
         "...ssz......",
         "...sszz....."]
SEAL = ["....mmmm....",
        "..mmllllmm..",
        ".mllrrrrllm.",
        ".mlrrwwrrlm.",
        "mlrrwrrwrrlm",
        "mlrrwrrwrrlm",
        ".mlrrwwrrlm.",
        ".mllrrrrllm.",
        "..mmllllmm..",
        "....mmmm...."]
HEART = ["..mm...mm...",
         ".mllm.mllm..",
         "mlwwlmlllmm.",
         "mlwllllllmm.",
         "mlllkkkllmm.",
         ".mlkkkkklm..",
         "..mlkkklm...",
         "...mlklm....",
         "....mlm.....",
         ".....m......"]
BERRY = [".......ss.....",
         "......s.......",
         "..mm..s..mm...",
         ".mwlm.s.mwlm..",
         ".mlmm.smmlmm..",
         "..mm.mwlmmm...",
         ".....mlmm.....",
         "......mm......"]
MEAT = ["....mmmm......",
        "..mmllllmm....",
        ".mllwlllllm...",
        ".mlwllmmlllm..",
        ".mllllmmmllm..",
        "..mllllllllm..",
        "...mmlllllm...",
        ".....mmmmm.bb.",
        "..........bbbb",
        "..........bb.."]
BREAD = ["......llll....",
         "....llwllmm...",
         "..llwlllwlmm..",
         ".lwlllwlllmmd.",
         "llllwllllmmdd.",
         "lmlllllmmmdd..",
         ".mmmmmmmddd...",
         "...ddddd......"]
STEW = ["..............",
        "....l..w......",
        "..mlmmwmmlm...",
        ".bmmwmmmlmmb..",
        "bbbmmlmmmmbbb.",
        "bbbbbbbbbbbbb.",
        ".bbbbbbbbbbb..",
        "..bbbbbbbbb...",
        "....ddddd....."]
PIE = ["..............",
       "....cccccc....",
       "..ccmmwmmmcc..",
       ".cmmmmmmwmmmc.",
       ".cwmmwmmmmmmc.",
       "cccccccccccccc",
       "bcbbcbbcbbcbbb",
       ".bbbbbbbbbbbb."]
NECTAR = [".....ss.....",
          "....gssg....",
          ".....gg.....",
          "....g..g....",
          "...g.wm.g...",
          "..g.wmmm.g..",
          "..gwmmmmmg..",
          "..gmmmmmdg..",
          "..gdmmmddg..",
          "...gggggg..."]
SWORD = [".............ww.",
         "............wlm.",
         "...........wlmm.",
         "..........wlmm..",
         ".........wlmm...",
         "........wlmm....",
         ".......wlmm.....",
         "..g...wlmm......",
         "..gg.wlmm.......",
         "...gwlmm........",
         "....gmm.........",
         "...hhgg.........",
         "..hh..gg........",
         ".hh.....g.......",
         "kk..............",
         "k..............."]
HAMMER = [".......llll.....",
          "......lwwmmm....",
          ".....lwwmmmmm...",
          "....lwmmmmmmmm..",
          "....mmmmmmmmmdd.",
          ".....mmmmmmmddd.",
          "......mmmmmddd..",
          ".......hhmddd...",
          "......hh..d.....",
          ".....hh.........",
          "....hh..........",
          "...hh...........",
          "..hh............",
          ".gg.............",
          "gg.............."]
PICK = ["....lllllll.....",
        "...lwwwwwwmmm...",
        "....mmmmmmmwmm..",
        "..........hhwmm.",
        ".........hhh.wm.",
        "........hhh..wm.",
        ".......hhh...mm.",
        "......hhh.....m.",
        ".....hhh.......",
        "....hhh........",
        "...hhh.........",
        "..hhh..........",
        ".ggh...........",
        "gg............."]
SCEPTER = ["..........mmm..",
           ".........mllwm.",
           "........mlkkkwm",
           "........mlkkklm",
           "........gmlklm.",
           "......gg.gmmm..",
           ".......gggg....",
           "......hhg.g....",
           ".....hhh.......",
           "....hhh........",
           "...hhh.........",
           "..hhh..........",
           ".ghh...........",
           "mgg............",
           "mm............."]
CODEX = ["..mmmmmmmmm...",
         ".mllllllllmp..",
         ".mlggggggglmp.",
         ".mlglllllglmp.",
         ".mlgllwllglmp.",
         ".mlglwwwlglmp.",
         ".mlgllwllglmp.",
         ".mlglllllglmp.",
         ".mlggggggglmp.",
         ".mllllllllmmp.",
         ".mmmmmmmmmmpp.",
         "..pppppppppp.."]
DEED = ["..pppppppppp..",
        ".pwwwwwwwwwwp.",
        ".pwwwwrrwwwwp.",
        ".pwwwrrrrwwwp.",
        ".pwwrrrrrrwwp.",
        ".pwwwhhhhwwwp.",
        ".pwwwhkkhwwwp.",
        ".pwwwhkkhwwwp.",
        ".pwwwwwwwwwwp.",
        ".pwdddddddwwp.",
        ".pwwwwwwwwwsp.",
        "..ppppppppss.."]
KEY = ["..........mmm.",
       ".........mwlmm",
       ".........ml.lm",
       ".........mllmm",
       "........lmmmm.",
       ".......lm.....",
       "......lm......",
       ".....lm.......",
       "....lm........",
       "..m.lm........",
       "...lm.m.......",
       "..lm.mm.......",
       ".mm..........."]
CHALICE = ["mmmmmmmmmmmm",
           "mkkkkkkkkkkm",
           ".mlkkkkkklm.",
           ".mllwllllmm.",
           "..mlwlllmm..",
           "...mllllm...",
           ".....lm.....",
           ".....lm.....",
           "....mllm....",
           "...mllllm...",
           "..mmmmmmmm.."]
HELMET = ["...llllllll...",
          "..lwwwwwwwwm..",
          ".lwwmmmmmmmmm.",
          ".lwmmmggmmmmm.",
          ".lmmmmmmmmmmd.",
          ".lmm......mmd.",
          ".lmm......mmd.",
          ".ldd......ddd."]
CHEST = ["lll.....lll..",
         "lwml...lmmmm.",
         "lwmmllllmmmm.",
         ".mmwwmmmmmm..",
         "..mwmmggmm...",
         "..mwmmggmm...",
         "..mmmmmmmd...",
         "..lmmmmmmd...",
         "..lmmmmmdd...",
         "..ddddddd...."]
LEGS = ["llllllllll",
        "lwwwwggmmd",
        "lwmmmmmmmd",
        "lwmm..mmmd",
        "lmm....mmd",
        "lmm....mmd",
        "lmm....mmd",
        "lmm....mmd",
        "ddd....ddd"]
BOOTS = ["..............",
         ".lll......lll.",
         ".lwm......lwm.",
         ".lwm......lwm.",
         ".lgg......ggm.",
         "lwmm......lmmm",
         "lmmd......lmmd",
         "dddd......dddd"]
WINGS = ["wl..........lw",
         "llm........mll",
         "lmmm......mmml",
         "lwmmm.gg.mmmwl",
         ".lmmmmggmmmml.",
         ".mwmmmggmmmwm.",
         "..lmmmggmmml..",
         "..mmmm..mmmm..",
         "...mm....mm...",
         "...d......d..."]

def P(l, m, d, w='#ffffff', **extra):
    p = dict(l=l, m=m, d=d, w=w)
    p.update(extra)
    return p

ITEM_ART = {
    'lunita':        (GEM, P('#b9d8ff', '#6f9bea', '#3e5fb0', '#eef6ff')),
    'umbrio':        (INGOT, P('#9a6fd0', '#5e3f91', '#34214f', '#c9a8f0')),
    'astralita':     (STARSHARD, P('#ffd98a', '#f08fb0', '#a8467d', '#fff6d8')),
    'lumen_shard':   (CRYSTAL, P('#9ff7ee', '#3fcfc8', '#1d7f8c', '#eafffd')),
    'antler':        (ANTLER, P('#cfeee0', '#86b9a4', '#4f7263', '#f5fffa')),
    'glimmer_dust':  (DUST, P('#fff0a0', '#e8c84a', '#9a7a1f', '#fffde0')),
    'abyss_silk':    (SILK, P('#b7b0d8', '#6c6494', '#3a345a', '#e8e4ff')),
    'shade_fragment':(SHADE, P('#6b5a8c', '#382a52', '#190f2b', '#b79bff')),
    'geode_core':    (CORE, P('#c79bf2', '#7a55b0', '#3b2a55', '#f6e8ff')),
    'radiant_spore': (SPORE, P('#ffb27a', '#e3703f', '#8f3b22', '#ffe2c4', s='#e8ddc8', z='#a99c84')),
    'herald_seal':   (SEAL, P('#e3c466', '#8c6b22', '#4a3810', '#fff2bd', r='#8f1f4a')),
    'eclipse_heart': (HEART, P('#ff6a3d', '#a81f4f', '#4a0c25', '#ffd27a', k='#140014')),
    'lumen_berry':   (BERRY, P('#63e6d2', '#2aa79c', '#146b64', '#e6fffb', s='#3f7d45')),
    'stag_meat':     (MEAT, P('#d96a75', '#a83f55', '#6d2336', '#f5c0c0', b='#efe6d2')),
    'stag_roast':    (MEAT, P('#c07a42', '#7d4a22', '#4a2a10', '#f0c080', b='#efe6d2')),
    'star_bread':    (BREAD, P('#e9b960', '#b9812f', '#74481a', '#fff2b0')),
    'spore_stew':    (STEW, P('#ffb27a', '#d8672f', '#3a2413', '#ffe6c8', b='#6b4526')),
    'twilight_pie':  (PIE, P('#9a6fd0', '#6a3fa0', '#40245f', '#d9bfff', c='#e0ad63', b='#a8712f')),
    'eclipse_nectar':(NECTAR, P('#ffb347', '#e0487a', '#7a1b55', '#fff0c0', g='#b8d8e8', s='#8a5a2a')),
    'moon_blade':    (SWORD, P('#cfe4ff', '#86acf0', '#4a68b8', '#ffffff', g='#e7c46a', h='#3b2a55', k='#e7c46a')),
    'umbrite_hammer':(HAMMER, P('#9a6fd0', '#5e3f91', '#34214f', '#c9a8f0', h='#6a4a34', g='#e7c46a')),
    'astral_pickaxe':(PICK, P('#ffd98a', '#f08fb0', '#a8467d', '#fff6d8', h='#3b2a55', g='#e7c46a')),
    'eclipse_scepter':(SCEPTER, P('#ff8a3d', '#c22a5c', '#5a0f2e', '#ffe29a', k='#12000f', g='#e7c46a', h='#2b1d40')),
    'codex':         (CODEX, P('#5b3f8c', '#2e1d52', '#1a0f30', '#fff2a8', g='#e7c46a', p='#e9dfc6')),
    'house_deed':    (DEED, P('#e9dfc6', '#c9b98e', '#8a7a55', '#f7f0dc', p='#a89462', r='#b5433c', h='#8a5a2a', k='#3b2a1a', s='#d04040')),
    'dusk_key':      (KEY, P('#ffd37a', '#c8842f', '#7a4a10', '#fff1c0')),
    'eclipse_chalice':(CHALICE, P('#e3c466', '#9a7424', '#4a3810', '#fff2bd', k='#3a0a3a')),
    'eclipse_wings': (WINGS, P('#ff8a3d', '#8c1f5a', '#3a0a2a', '#ffe29a', g='#e7c46a')),
}

ARMOR_SETS = {
    'lunita':    dict(l='#b9d8ff', m='#6f9bea', d='#3e5fb0', w='#eef6ff', g='#e7eefc'),
    'umbrio':    dict(l='#8d62c4', m='#4e327c', d='#2b1a44', w='#c9a8f0', g='#63e6d2'),
    'astralita': dict(l='#ffd1a0', m='#d46a98', d='#80305f', w='#fff6d8', g='#fff07a'),
}

def item_textures():
    for name, (rows, pal) in ITEM_ART.items():
        save(art(rows, pal), 'item/' + name)
    for s, pal in ARMOR_SETS.items():
        for piece, rows in (('helmet', HELMET), ('chestplate', CHEST), ('leggings', LEGS), ('boots', BOOTS)):
            save(art(rows, pal), 'item/%s_%s' % (s, piece))
    bow_textures()
    compass_textures('structure_compass', '#e7c46a', '#5b3f8c', '#ff5a5a')
    compass_textures('biome_compass', '#86d98a', '#1f5a46', '#fff07a')

def bow_textures():
    for stage in range(4):
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        limb, lite = rgb('#8c4fa8'), rgb('#ffd98a')
        pts = [(3, 2), (7, 2), (10, 3), (12, 5), (13, 8), (13, 12)]
        d.line(pts, fill=limb, width=2)
        d.point([(3, 2), (13, 12), (10, 3), (12, 5)], fill=lite)
        pull = [0, 1, 2, 3][stage]
        mid = (8 - pull, 7 + pull)
        d.line([(3, 2), mid, (13, 12)], fill=rgb('#f4ecff'))
        if stage:
            d.line([mid, (mid[0]+7, mid[1]-7)], fill=rgb('#e7c46a'))
            d.point([(mid[0]+7, mid[1]-7), (mid[0]+6, mid[1]-7), (mid[0]+7, mid[1]-6)], fill=rgb('#fff07a'))
        name = 'star_bow' if stage == 0 else 'star_bow_pulling_%d' % (stage-1)
        save(outline(img), 'item/' + name)

def compass_textures(name, rim, face, needle):
    for i in range(32):
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.ellipse([1, 1, 14, 14], fill=rgb(rim), outline=rgb('#1a0f30'))
        d.ellipse([3, 3, 12, 12], fill=rgb(face), outline=shade(rgb(rim), 0.6))
        for p in [(7, 3), (8, 3), (7, 12), (8, 12), (3, 7), (3, 8), (12, 7), (12, 8)]:
            img.putpixel(p, shade(rgb(face), 1.6))
        a = (i / 32.0) * 2 * math.pi   # frame 0 down, 16 up, clockwise (vanilla layout)
        dx, dy = -math.sin(a), math.cos(a)
        d.line([(7.5, 7.5), (7.5 + dx*4.2, 7.5 + dy*4.2)], fill=rgb(needle), width=1)
        d.line([(7.5, 7.5), (7.5 - dx*3.0, 7.5 - dy*3.0)], fill=rgb('#e8e8f0'), width=1)
        img.putpixel((7, 7), rgb('#fff2bd'))
        save(img, 'item/%s_%02d' % (name, i))

# ------------------------------------------------------------------ armor layers (64x32)
def _box(d, u, v, sx, sy, sz):
    """faces of a vanilla-layout box: returns rects dict"""
    return {'top': (u+sz, v, sx, sz), 'bottom': (u+sz+sx, v, sx, sz),
            'right': (u, v+sz, sz, sy), 'front': (u+sz, v+sz, sx, sy),
            'left': (u+sz+sx, v+sz, sz, sy), 'back': (u+sz+sx+sz, v+sz, sx, sy)}

def _paint(img, rect, pal, rows=None, seed=0):
    x, y, w, h = rect
    r = random.Random(seed*977 + x*31 + y)
    for j in range(h):
        if rows and not rows(j, h):
            continue
        for i in range(w):
            c = rgb(pal['m'])
            if j == 0 or i == 0:
                c = rgb(pal['l'])
            if j == h-1 or i == w-1:
                c = rgb(pal['d'])
            c = shade(c, r.uniform(0.93, 1.07))
            img.putpixel((x+i, y+j), c)

def armor_textures():
    for s, pal in ARMOR_SETS.items():
        outer = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
        head = _box(None, 0, 0, 8, 8, 8)
        for k, rc in head.items():
            if k == 'bottom':
                continue
            if k == 'front':
                _paint(outer, rc, pal, rows=lambda j, h: j < 3)
                x, y, w, h = rc
                for j in range(3, 7):
                    for i in (0, w-1):
                        outer.putpixel((x+i, y+j), rgb(pal['m']))
            else:
                _paint(outer, rc, pal, rows=(None if k == 'top' else (lambda j, h: j < h-1)))
        fx, fy = head['front'][0], head['front'][1]
        for i in (3, 4):
            outer.putpixel((fx+i, fy+1), rgb(pal['g']))
        body = _box(None, 16, 16, 8, 12, 4)
        for k, rc in body.items():
            _paint(outer, rc, pal)
        bx, by = body['front'][0], body['front'][1]
        for (i, j) in ((3, 3), (4, 3), (3, 4), (4, 4), (2, 3), (5, 4)):
            outer.putpixel((bx+i, by+j), rgb(pal['g']))
        arm = _box(None, 40, 16, 4, 12, 4)
        for k, rc in arm.items():
            if k == 'bottom':
                continue
            _paint(outer, rc, pal, rows=(None if k == 'top' else (lambda j, h: j < 7)))
        boot = _box(None, 0, 16, 4, 12, 4)
        for k, rc in boot.items():
            if k == 'top':
                continue
            _paint(outer, rc, pal, rows=(None if k == 'bottom' else (lambda j, h: j >= 7)))
        save(outer, 'entity/equipment/humanoid/' + s)
        inner = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
        for k, rc in body.items():
            if k in ('top', 'bottom'):
                continue
            _paint(inner, rc, pal, rows=lambda j, h: j >= 7)
        leg = _box(None, 0, 16, 4, 12, 4)
        for k, rc in leg.items():
            if k == 'bottom':
                continue
            _paint(inner, rc, pal, rows=(None if k == 'top' else (lambda j, h: j < 10)))
        for k in ('front',):
            x, y, w, h = body[k]
            for i in range(w):
                inner.putpixel((x+i, y+8), rgb(pal['g']))
        save(inner, 'entity/equipment/humanoid_leggings/' + s)
    # eclipse wings on the elytra layout
    wings = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(wings)
    # elytra box: u=22 v=0, 10x20x2
    for x, y, w, h in [(24, 0, 10, 2), (34, 0, 10, 2), (22, 2, 2, 20), (24, 2, 10, 20), (34, 2, 2, 20), (36, 2, 10, 20)]:
        for j in range(h):
            for i in range(w):
                t = j / max(1, h-1)
                c = (int(255 - 150*t), int(120 - 100*t), int(60 + 40*t), 255)
                if w >= 10 and j > 12 and (i + j) % 4 == 0:
                    continue
                if w >= 10 and (i in (0, w-1) or j == 0):
                    c = rgb('#e7c46a')
                wings.putpixel((x+i, y+j), c)
    save(wings, 'entity/equipment/wings/eclipse')

# ------------------------------------------------------------------ materials for blocks & mobs
def noise_tex(base, var=0.12, seed=1, size=16, speck=None, speck_n=0):
    r = random.Random(seed)
    img = Image.new('RGBA', (size, size))
    base = rgb(base)
    for y in range(size):
        for x in range(size):
            img.putpixel((x, y), shade(base, 1 + r.uniform(-var, var)))
    for _ in range(speck_n):
        x, y = r.randrange(size), r.randrange(size)
        img.putpixel((x, y), rgb(speck))
        if r.random() < 0.5:
            img.putpixel(((x+1) % size, y), shade(rgb(speck), 0.8))
    return img

def ore_texture(name, stone, gem_l, gem_m, gem_d, seed):
    img = noise_tex(stone, 0.10, seed)
    r = random.Random(seed + 5)
    for _ in range(7):
        x, y = r.randrange(16), r.randrange(16)
        for d in range(r.randrange(4, 8)):
            px, py = x % 16, y % 16
            img.putpixel((px, py), rgb(gem_m))
            img.putpixel((px, (py+1) % 16), rgb(gem_d))
            if d == 0:
                img.putpixel((px, py), rgb(gem_l))
            x += r.choice([-1, 0, 1]); y += r.choice([-1, 0, 1])
    save(img, 'block/' + name)

def mob_texture(name, base, var=0.10, seed=3, speck=None, speck_n=0, stripes=None):
    img = noise_tex(base, var, seed, 16, speck, speck_n)
    if stripes:
        for y in range(1, 16, 4):
            for x in range(16):
                img.putpixel((x, y), shade(rgb(stripes), 1 + ((x*7+y) % 3)*0.05))
    save(img, 'item/mob/' + name)

def face_texture(name, base, eye, mouth=None, seed=9, brow=False, third=False):
    img = noise_tex(base, 0.08, seed)
    for ex in (3, 10):
        for i in range(3):
            for j in range(2):
                img.putpixel((ex+i, 6+j), rgb(eye))
        img.putpixel((ex+1, 6), rgb('#ffffff'))
        if brow:
            for i in range(4):
                img.putpixel((ex-1+i if ex == 3 else ex+i, 4 + (i//2 if ex == 3 else (3-i)//2)), shade(rgb(base), 0.4))
    if third:
        for p in ((7, 2), (8, 2), (7, 3), (8, 3)):
            img.putpixel(p, rgb(eye))
    if mouth:
        for x in range(5, 11):
            img.putpixel((x, 11), rgb(mouth))
        for x in (5, 7, 9):
            img.putpixel((x, 12), rgb('#e8e0f0'))
    save(img, 'item/mob/' + name)

def pack_icon():
    img = Image.new('RGBA', (128, 128), rgb('#1a0b2e'))
    d = ImageDraw.Draw(img)
    r = random.Random(4)
    for _ in range(90):
        x, y = r.randrange(128), r.randrange(90)
        d.point((x, y), fill=rgb('#fff2d0', r.randrange(90, 255)))
    for i in range(14, 0, -1):
        d.ellipse([64-30-i, 52-30-i, 64+30+i, 52+30+i], outline=(255, 120, 60, 18*(15-i)//2))
    d.ellipse([34, 22, 94, 82], fill=rgb('#ffb347'))
    d.ellipse([40, 24, 96, 80], fill=rgb('#12031f'))
    d.polygon([(0, 128), (0, 100), (28, 78), (48, 104), (64, 88), (86, 108), (104, 74), (128, 98), (128, 128)], fill=rgb('#2e1650'))
    d.polygon([(0, 128), (0, 116), (30, 104), (70, 118), (100, 102), (128, 116), (128, 128)], fill=rgb('#0e0618'))
    img.save(path('pack.png'))
