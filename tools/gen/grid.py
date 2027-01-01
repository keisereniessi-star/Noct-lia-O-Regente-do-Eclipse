"""Tiny voxel builder that writes Java structure templates."""
import re
from lib import *

def parse(spec):
    m = re.match(r'^([a-z0-9_:]+)(?:\[(.*)\])?$', spec)
    assert m, spec
    b = m.group(1)
    if ':' not in b:
        b = 'minecraft:' + b
    props = {}
    if m.group(2):
        for kv in m.group(2).split(','):
            k, v = kv.split('=')
            props[k.strip()] = v.strip()
    return b, props

NOT_SOLID = ('air', 'stairs', 'slab', 'door', 'lantern', 'torch', 'sign', 'carpet', 'bed', 'chain', 'ladder', 'water',
             'flower', 'potted', 'candle', 'campfire', 'cluster', 'button', 'pressure_plate', 'trapdoor', 'fence', 'pane',
             'wall', 'bars', 'rod', 'bud', 'vine', 'cake', 'lectern', 'brewing', 'cauldron', 'anvil', 'bell', 'skull', 'head',
             'poppy', 'dandelion', 'orchid', 'tulip', 'allium', 'bluet', 'daisy', 'wheat', 'carrots', 'potatoes', 'sapling',
             'grass_path', 'chest', 'enchanting', 'grindstone', 'stonecutter', 'short_grass', 'fern', 'azalea', 'rail')

class Grid:
    def __init__(self, sx, sy, sz):
        self.size = (sx, sy, sz)
        self.b = {}
        self.entities = []

    def set(self, x, y, z, spec, nbt_=None):
        sx, sy, sz = self.size
        assert 0 <= x < sx and 0 <= y < sy and 0 <= z < sz, ('outside', x, y, z, spec, self.size)
        bid, props = parse(spec)
        self.b[(x, y, z)] = (bid, props, nbt_)

    def get(self, x, y, z):
        v = self.b.get((x, y, z))
        return v[0] if v else None

    def fill(self, x0, y0, z0, x1, y1, z1, spec):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, spec)

    def walls(self, x0, y0, z0, x1, y1, z1, spec):
        self.fill(x0, y0, z0, x1, y1, z0, spec)
        self.fill(x0, y0, z1, x1, y1, z1, spec)
        self.fill(x0, y0, z0, x0, y1, z1, spec)
        self.fill(x1, y0, z0, x1, y1, z1, spec)

    def disk(self, cx, y, cz, r, spec, inner=-1.0):
        sx, _, sz = self.size
        for x in range(sx):
            for z in range(sz):
                d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
                if inner < d <= r:
                    self.set(x, y, z, spec)

    def door(self, x, y, z, kind, facing, hinge='left'):
        self.set(x, y, z, '%s_door[facing=%s,half=lower,hinge=%s]' % (kind, facing, hinge))
        self.set(x, y + 1, z, '%s_door[facing=%s,half=upper,hinge=%s]' % (kind, facing, hinge))

    def bed(self, x, y, z, color, facing):
        """(x,y,z) is the foot; the head lies one block towards `facing`."""
        dx, dz = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}[facing]
        self.set(x, y, z, '%s_bed[facing=%s,part=foot]' % (color, facing))
        self.set(x + dx, y, z + dz, '%s_bed[facing=%s,part=head]' % (color, facing))

    def chest(self, x, y, z, facing, loot=None, items=None):
        n = {'id': 'minecraft:chest'}
        if loot:
            n['LootTable'] = loot
        if items:
            n['Items'] = [dict(Slot=Byte(i), **it) for i, it in enumerate(items)]
        self.set(x, y, z, 'chest[facing=%s]' % facing, n)

    def barrel(self, x, y, z, facing, name=None, items=None):
        n = {'id': 'minecraft:barrel'}
        if name:
            n['CustomName'] = name
        if items:
            n['Items'] = [dict(Slot=Byte(i), **it) for i, it in enumerate(items)]
        self.set(x, y, z, 'barrel[facing=%s]' % facing, n)

    def sign(self, x, y, z, facing, lines, wood='oak', color='black', glow=False):
        msgs = list(lines) + [''] * (4 - len(lines))
        text = {'messages': msgs, 'color': color, 'has_glowing_text': glow}
        back = {'messages': ['', '', '', ''], 'color': color, 'has_glowing_text': False}
        self.set(x, y, z, '%s_wall_sign[facing=%s]' % (wood, facing),
                 {'id': 'minecraft:sign', 'front_text': text, 'back_text': back, 'is_waxed': True})

    def entity(self, x, y, z, nbt_):
        self.entities.append((float(x), float(y), float(z), nbt_))

    def marker(self, x, y, z, *tags):
        self.entity(x + 0.5, y + 0.0, z + 0.5, {'id': 'minecraft:marker', 'Tags': list(tags)})

    def fill_air(self):
        sx, sy, sz = self.size
        for x in range(sx):
            for y in range(sy):
                for z in range(sz):
                    self.b.setdefault((x, y, z), ('minecraft:air', {}, None))

    def connect(self):
        """fences, panes, bars and walls need their side properties filled in"""
        def solid(bid):
            if bid is None:
                return False
            name = bid.split(':')[1]
            return not any(k in name for k in NOT_SOLID) or name.endswith('_block') and 'grass' in name
        sides = (('north', 0, -1), ('south', 0, 1), ('west', -1, 0), ('east', 1, 0))
        for (x, y, z), (bid, props, n) in list(self.b.items()):
            name = bid.split(':')[1]
            fence = name.endswith('_fence')
            pane = name.endswith('_pane') or name.endswith('_bars')
            wall = name.endswith('_wall')
            if not (fence or pane or wall):
                continue
            conn = {}
            for side, dx, dz in sides:
                o = self.get(x + dx, y, z + dz)
                oname = o.split(':')[1] if o else ''
                c = (fence and oname.endswith('_fence')) or (pane and (oname.endswith('_pane') or oname.endswith('_bars') or oname.endswith('_wall'))) \
                    or (wall and (oname.endswith('_wall') or oname.endswith('_pane') or oname.endswith('_bars'))) or solid(o)
                conn[side] = c
            p = dict(props)
            for side, c in conn.items():
                p[side] = ('low' if c else 'none') if wall else ('true' if c else 'false')
            if wall:
                line = (conn['north'] and conn['south'] and not conn['east'] and not conn['west']) or \
                       (conn['east'] and conn['west'] and not conn['north'] and not conn['south'])
                p['up'] = 'false' if line and self.get(x, y + 1, z) in (None, 'minecraft:air') else 'true'
            self.b[(x, y, z)] = (bid, p, n)

    def save(self, name, air=False):
        if air:
            self.fill_air()
        self.connect()
        palette, index, blocks = [], {}, []
        for pos in sorted(self.b, key=lambda p: (p[1], p[0], p[2])):
            bid, props, n = self.b[pos]
            key = (bid, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                e = {'id': bid}
                if props:
                    e['properties'] = dict(props)
                palette.append(e)
            blk = {'pos': [int(v) for v in pos], 'state': index[key]}
            if n:
                blk['nbt'] = n
            blocks.append(blk)
        ents = [{'nbt': n, 'pos': [Double(x), Double(y), Double(z)], 'blockPos': [int(x // 1), int(y // 1), int(z // 1)]}
                for x, y, z, n in self.entities]
        nbt.write(path('data/%s/structure/%s.nbt' % (NS, name)),
                  {'DataVersion': DATA_VERSION, 'size': list(self.size), 'palette': palette, 'blocks': blocks, 'entities': ents})
