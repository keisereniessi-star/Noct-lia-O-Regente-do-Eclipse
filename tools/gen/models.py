"""Turns the box models into Java layer definitions plus painted texture atlases."""
import math, os
from PIL import Image
import textures as tx
import models_data as md
from lib import path, ROOT

JAVA = os.path.join(ROOT, 'src/main/java/io/github/keisereniessi/noctelia/client/model/MobModels.java')

TEX, EYES = {}, {}

def _capture():
    real_save, real_face = tx.save, tx.face_texture

    def save(img, rel):
        if rel.startswith('item/mob/'):
            TEX[rel.rsplit('/', 1)[1]] = img.convert('RGBA')
        else:
            real_save(img, rel)

    def face(name, base, eye, mouth=None, seed=9, brow=False, third=False):
        EYES[name] = tx.rgb(eye)
        real_face(name, base, eye, mouth, seed, brow, third)

    tx.save, tx.face_texture = save, face
    md.textures()
    md.boss_textures()
    tx.save, tx.face_texture = real_save, real_face

def tile(tex, w, h, factor=1.0):
    img = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            r, g, b, a = tex.getpixel((x % 16, y % 16))
            img.putpixel((x, y), (min(255, int(r * factor)), min(255, int(g * factor)), min(255, int(b * factor)), a))
    return img

def bevel(img):
    w, h = img.size
    if w < 3 or h < 3:
        return img
    for y in range(h):
        for x in range(w):
            if x in (0, w - 1) or y in (0, h - 1):
                r, g, b, a = img.getpixel((x, y))
                k = 0.82 if (y == h - 1 or x == w - 1) else 1.08
                img.putpixel((x, y), (min(255, int(r * k)), min(255, int(g * k)), min(255, int(b * k)), a))
    return img

def pack(cells, width):
    """shelf packing; returns positions and used height"""
    order = sorted(range(len(cells)), key=lambda i: (-cells[i][1], -cells[i][0]))
    pos, x, y, row = [None] * len(cells), 0, 0, 0
    for i in order:
        w, h = cells[i]
        if x + w > width:
            x, y, row = 0, y + row, 0
        pos[i] = (x, y)
        x += w
        row = max(row, h)
    return pos, y + row

def ceil(v):
    return int(math.ceil(v - 1e-6))

def build_mob(name, parts):
    boxes = []
    for p in parts:
        for b in p.boxes:
            x0, y0, z0, x1, y1, z1, tex, front = b
            w, h, d = x1 - x0, y1 - y0, z1 - z0
            boxes.append((p, b, w, h, d))
    cells = [(2 * ceil(d) + 2 * ceil(w) + 2, ceil(d) + ceil(h) + 2) for _, _, w, h, d in boxes]
    for size in (64, 128, 256, 512):
        width = size
        if max(c[0] for c in cells) > width:
            continue
        pos, used = pack(cells, width)
        if used <= width:
            break
    atlas = Image.new('RGBA', (width, width))
    glow = Image.new('RGBA', (width, width))
    any_glow = False
    uvs = {}
    for i, (p, b, w, h, d) in enumerate(boxes):
        x0, y0, z0, x1, y1, z1, tex, front = b
        u, v = pos[i]
        uvs[i] = (u, v)
        W, H, D = ceil(w), ceil(h), ceil(d)
        material = TEX[tex]
        region = Image.new('RGBA', (2 * D + 2 * W, D + H))

        def face(x, y, fw, fh, factor=1.0, t=None):
            if fw <= 0 or fh <= 0:
                return
            if t is not None:
                img = t.resize((fw, fh), Image.NEAREST) if (fw, fh) != (16, 16) else t.copy()
            else:
                img = bevel(tile(material, fw, fh, factor))
            region.paste(img, (x, y))

        fd, fw = int(d), int(w)
        face(fd, 0, W, D, 1.14)                       # top
        face(fd + fw, 0, W, D, 0.68)                  # bottom
        face(0, fd, D, H, 0.86)                       # right side
        face(fd, fd, W, H, 1.0)                       # front
        face(fd + fw, fd, D, H, 0.86)                 # left side
        face(2 * fd + fw, fd, W, H, 0.92)             # back
        if front:
            face(fd, fd, max(1, W), max(1, H), t=TEX[front])
        atlas.paste(region, (u, v))
        if p.glow:
            glow.paste(region, (u, v))
            any_glow = True
        elif front and front in EYES:
            eye = EYES[front]
            mask = Image.new('RGBA', region.size)
            for yy in range(fd, fd + H):
                for xx in range(fd, fd + W):
                    c = region.getpixel((xx, yy))
                    if c[:3] == eye[:3] or c[:3] == (255, 255, 255):
                        mask.putpixel((xx, yy), c)
                        any_glow = True
            glow.paste(mask, (u, v), mask)
    os.makedirs(os.path.dirname(path('assets/noctelia/textures/entity/x')), exist_ok=True)
    atlas.save(path('assets/noctelia/textures/entity/%s.png' % name))
    if any_glow:
        glow.save(path('assets/noctelia/textures/entity/%s_glow.png' % name))

    lines = ['    public static LayerDefinition %s() {' % name,
             '        MeshDefinition mesh = new MeshDefinition();',
             '        PartDefinition root = mesh.getRoot();']
    names, idx = [], 0
    for p in parts:
        part_name = '%s__%s' % (p.anim, p.name)
        names.append(part_name)
        cubes = []
        for b in p.boxes:
            x0, y0, z0, x1, y1, z1, tex, front = b
            u, v = uvs[idx]
            idx += 1
            cubes.append('.texOffs(%d, %d).addBox(%sF, %sF, %sF, %sF, %sF, %sF)' % (
                u, v, num(-x1), num(-y1), num(-z1), num(x1 - x0), num(y1 - y0), num(z1 - z0)))
        px, py, pz = p.pivot
        lines.append('        root.addOrReplaceChild("%s", CubeListBuilder.create()' % part_name)
        lines += ['                %s' % c for c in cubes]
        lines.append('                , PartPose.offset(%sF, %sF, %sF));' % (num(-px), num(24 - py), num(-pz)))
    lines.append('        return LayerDefinition.create(mesh, %d, %d);' % (width, width))
    lines.append('    }')
    lines.append('    public static final String[] %s_PARTS = {%s};' % (name.upper(), ', '.join('"%s"' % n for n in names)))
    return '\n'.join(lines), any_glow

def num(v):
    r = round(float(v), 4)
    if r == 0:
        r = 0.0
    return repr(r)

def build():
    _capture()
    mobs = md.models()
    mobs['vaelgar'] = md.boss_model()
    out = ['package io.github.keisereniessi.noctelia.client.model;', '',
           '// GENERATED by tools/gen/models.py - do not edit by hand.',
           'import net.minecraft.client.model.geom.PartPose;',
           'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
           'import net.minecraft.client.model.geom.builders.LayerDefinition;',
           'import net.minecraft.client.model.geom.builders.MeshDefinition;',
           'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
           'public final class MobModels {', '    private MobModels() {}', '']
    for name, parts in mobs.items():
        code, _ = build_mob(name, parts)
        out.append(code)
        out.append('')
    out.append('}')
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    with open(JAVA, 'w') as f:
        f.write('\n'.join(out) + '\n')
