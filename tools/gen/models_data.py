"""Box models and procedural textures of the creatures (coordinates: x = mob right, y = up, z = forward)."""
import math
import textures as tx


def textures():
    t = tx.mob_texture
    t('stag_fur', '#2c837e', 0.10, 1, '#9ff5da', 14)
    t('stag_belly', '#bfe6d6', 0.08, 2)
    t('stag_dark', '#164a52', 0.10, 3)
    t('stag_antler', '#dcfff2', 0.07, 4, '#7fffd4', 24)
    tx.face_texture('stag_face', '#2c837e', '#ffe27a', None, 5)
    t('glim_body', '#f7c948', 0.10, 6, '#fff3b0', 18)
    t('glim_wing', '#8fdcf2', 0.06, 7, '#ffffff', 16, stripes='#5aa9d8')
    tx.face_texture('glim_face', '#f7c948', '#241048', None, 8)
    t('myc_stem', '#ded2ba', 0.07, 9, '#b7a684', 18)
    t('myc_cap', '#b9432f', 0.09, 10, '#ffdcb8', 22)
    t('myc_under', '#e9c9a0', 0.05, 11, stripes='#c9a070')
    tx.face_texture('myc_face', '#ded2ba', '#3a2010', '#7a5038', 12)
    t('golem_rock', '#4a4558', 0.14, 13, '#7d7394', 30)
    t('golem_dark', '#312d3e', 0.12, 14, '#4a4558', 20)
    t('golem_crystal', '#a672e6', 0.18, 15, '#f1dcff', 26)
    tx.face_texture('golem_face', '#4a4558', '#7ffff0', None, 16, brow=True)
    t('weaver_body', '#2a1b46', 0.10, 17, '#5b3f8c', 20)
    t('weaver_mark', '#8a4fc0', 0.10, 18, '#ff7ab8', 20)
    t('weaver_leg', '#1c1230', 0.10, 19, stripes='#4a2f74')
    tx.face_texture('weaver_face', '#2a1b46', '#ff4d88', '#12081f', 20, third=True)
    t('shade', '#1b1029', 0.22, 21, '#3d2b5c', 24)
    t('shade_wisp', '#3a2760', 0.20, 22, '#8d6fd0', 18)
    tx.face_texture('shade_face', '#1b1029', '#f6f2ff', None, 23)
    t('herald_robe', '#3b1352', 0.08, 24, '#5a2178', 14)
    t('herald_trim', '#d0a844', 0.12, 25, '#fff0a8', 16)
    t('herald_skin', '#8f86b0', 0.07, 26)
    t('herald_orb', '#ff7a3d', 0.20, 27, '#ffe9a8', 30)
    tx.face_texture('herald_face', '#8f86b0', '#ff6a2d', '#3a1a3a', 28, brow=True, third=True)

def box(x, y, z, sx, sy, sz, tex, front=None):
    """x = to the mob's right, y = up, z = forward; position is the minimum corner, relative to the part pivot (pixels)."""
    return (x, y, z, x + sx, y + sy, z + sz, tex, front)

class Part:
    def __init__(self, name, anim, pivot, boxes, glow=False):
        self.name, self.anim, self.pivot, self.boxes, self.glow = name, anim, pivot, boxes, glow

def humanoid_legs(hip_y, offset, w, tex):
    return [Part('leg_r', 'legA', (offset, hip_y, 0), [box(-w/2, -hip_y, -w/2, w, hip_y, w, tex)]),
            Part('leg_l', 'legB', (-offset, hip_y, 0), [box(-w/2, -hip_y, -w/2, w, hip_y, w, tex)])]

def models():
    M = {}
    # -- Lumen Stag
    leg = lambda: [box(-1, -12, -1, 2, 12, 2, 'stag_fur'), box(-1.25, -12, -1.25, 2.5, 2, 2.5, 'stag_dark')]
    M['lumen_stag'] = [
        Part('body', 'none', (0, 15, 0), [box(-4, -3, -8, 8, 8, 16, 'stag_fur'), box(-3, -4, -6, 6, 2, 12, 'stag_belly'),
                                          box(-1.5, 1, -11, 3, 4, 3, 'stag_belly'), box(-2.5, 3, 5, 5, 9, 4, 'stag_fur')]),
        Part('head', 'head', (0, 26, 7), [box(-3, -2, -2, 6, 6, 7, 'stag_fur', 'stag_face'), box(-2, -2, 5, 4, 3, 3, 'stag_belly'),
                                          box(-5, 3, -1, 2, 3, 1, 'stag_fur'), box(3, 3, -1, 2, 3, 1, 'stag_fur')]),
        Part('antlers', 'head', (0, 26, 7), [b for s in (-1, 1) for b in (
            box(s*2 - 0.5, 4, 0, 1, 7, 1, 'stag_antler'), box(s*4 - 0.5 if s > 0 else s*4 - 0.5, 8, 0, 1, 7, 1, 'stag_antler'),
            box(2 if s > 0 else -4, 8, 0, 2, 1, 1, 'stag_antler'), box(s*6 - 0.5, 12, 0, 1, 4, 1, 'stag_antler'),
            box(4 if s > 0 else -6, 12, 0, 2, 1, 1, 'stag_antler'), box(s*2 - 0.5, 8, 2, 1, 1, 3, 'stag_antler'))], glow=True),
        Part('leg_fr', 'legA', (2.5, 12, 6), leg()), Part('leg_fl', 'legB', (-2.5, 12, 6), leg()),
        Part('leg_br', 'legB', (2.5, 12, -6), leg()), Part('leg_bl', 'legA', (-2.5, 12, -6), leg()),
    ]
    # -- Glimmerling
    M['glimmerling'] = [
        Part('body', 'none', (0, 8, 0), [box(-2.5, -2.5, -2.5, 5, 5, 5, 'glim_body', 'glim_face'),
                                         box(-1.5, -5.5, -2, 3, 3, 3, 'glim_body'), box(-2, 2.5, 0, 1, 3, 1, 'glim_body'),
                                         box(1, 2.5, 0, 1, 3, 1, 'glim_body')], glow=True),
        Part('wing_r', 'wingR', (2.5, 8, -1), [box(0, -1, -0.5, 7, 6, 0.6, 'glim_wing'), box(0, -5, -0.5, 5, 4, 0.6, 'glim_wing')], glow=True),
        Part('wing_l', 'wingL', (-2.5, 8, -1), [box(-7, -1, -0.5, 7, 6, 0.6, 'glim_wing'), box(-5, -5, -0.5, 5, 4, 0.6, 'glim_wing')], glow=True),
    ]
    # -- Mycelid
    M['mycelid'] = [
        Part('body', 'none', (0, 12, 0), [box(-4, -5, -2.5, 8, 10, 5, 'myc_stem')]),
        Part('head', 'head', (0, 17, 0), [box(-3.5, 0, -3.5, 7, 6, 7, 'myc_stem', 'myc_face'), box(-8, 6, -8, 16, 1, 16, 'myc_under'),
                                          box(-7, 7, -7, 14, 4, 14, 'myc_cap'), box(-4.5, 11, -4.5, 9, 3, 9, 'myc_cap')]),
        Part('arm_r', 'armA', (5.5, 16, 0), [box(-1.5, -9, -1.5, 3, 10, 3, 'myc_stem')]),
        Part('arm_l', 'armB', (-5.5, 16, 0), [box(-1.5, -9, -1.5, 3, 10, 3, 'myc_stem')]),
    ] + humanoid_legs(7, 2, 3.5, 'myc_stem')
    # -- Geode Golem (scaled 1.5 in game)
    M['geode_golem'] = [
        Part('body', 'none', (0, 15, 0), [box(-7, -4, -5, 14, 12, 10, 'golem_rock'), box(-5, -7, -4, 10, 3, 8, 'golem_dark')]),
        Part('crystals', 'none', (0, 23, -4), [box(-5, -2, -3, 3, 8, 3, 'golem_crystal'), box(1, -3, -4, 4, 11, 4, 'golem_crystal'),
                                               box(-1, 0, -2, 2, 6, 2, 'golem_crystal'), box(5, -4, -2, 2, 5, 2, 'golem_crystal')], glow=True),
        Part('head', 'head', (0, 23, 3), [box(-4, -1, -2, 8, 7, 7, 'golem_rock', 'golem_face')]),
        Part('arm_r', 'armA', (10, 21, 0), [box(-3, -14, -3, 6, 15, 6, 'golem_rock'), box(-3.5, -18, -3.5, 7, 5, 7, 'golem_dark'),
                                           box(-2, 1, -2, 4, 4, 4, 'golem_crystal')]),
        Part('arm_l', 'armB', (-10, 21, 0), [box(-3, -14, -3, 6, 15, 6, 'golem_rock'), box(-3.5, -18, -3.5, 7, 5, 7, 'golem_dark'),
                                            box(-2, 1, -2, 4, 4, 4, 'golem_crystal')]),
    ] + humanoid_legs(9, 4, 5, 'golem_dark')
    # -- Abyss Weaver
    def legs(side_first):
        out = []
        for i, z in enumerate((5, 2, -2, -5)):
            s = side_first if i % 2 == 0 else -side_first
            x0 = 3 if s > 0 else -11
            tip = 9.5 if s > 0 else -11
            out += [box(x0, -0.5, z - 0.75, 8, 1.5, 1.5, 'weaver_leg'), box(tip, -5, z - 0.75, 1.5, 5, 1.5, 'weaver_leg')]
        return out
    M['abyss_weaver'] = [
        Part('body', 'none', (0, 6, 0), [box(-4.5, -2, -10, 9, 7, 10, 'weaver_body'), box(-2, 5, -8, 4, 1, 6, 'weaver_mark'),
                                         box(-3, -2, 0, 6, 4, 4, 'weaver_body'), box(-1, -1, -12, 2, 2, 2, 'weaver_mark')]),
        Part('head', 'head', (0, 6, 4), [box(-3.5, -2.5, 0, 7, 5, 5, 'weaver_body', 'weaver_face'),
                                         box(-2.5, -4, 4, 1, 2, 1, 'weaver_mark'), box(1.5, -4, 4, 1, 2, 1, 'weaver_mark')]),
        Part('legs_a', 'skA', (0, 6, 0), legs(1)), Part('legs_b', 'skB', (0, 6, 0), legs(-1)),
    ]
    # -- Mist Stalker
    M['mist_stalker'] = [
        Part('body', 'none', (0, 20, 0), [box(-3, -6, -1.5, 6, 12, 3, 'shade'), box(-4.5, 3, -2, 9, 3, 4, 'shade'),
                                          box(-2, -9, -1, 1, 4, 1, 'shade_wisp'), box(1, -10, -1, 1, 5, 1, 'shade_wisp')]),
        Part('head', 'head', (0, 26, 0), [box(-3.5, 0, -3.5, 7, 7, 7, 'shade', 'shade_face')]),
        Part('horns', 'head', (0, 26, 0), [box(-4.5, 5, -1, 1, 5, 1, 'shade_wisp'), box(3.5, 5, -1, 1, 5, 1, 'shade_wisp')], glow=True),
        Part('arm_r', 'armA', (5.5, 25, 0), [box(-1, -16, -1, 2, 17, 2, 'shade'), box(-1.5, -19, -1.5, 3, 3, 3, 'shade_wisp')]),
        Part('arm_l', 'armB', (-5.5, 25, 0), [box(-1, -16, -1, 2, 17, 2, 'shade'), box(-1.5, -19, -1.5, 3, 3, 3, 'shade_wisp')]),
    ] + humanoid_legs(14, 1.75, 2.2, 'shade')
    # -- Eclipse Herald (scaled 1.35)
    M['eclipse_herald'] = [
        Part('robe', 'none', (0, 12, 0), [box(-5, -12, -4, 10, 8, 8, 'herald_robe'), box(-4, -4, -3, 8, 14, 6, 'herald_robe'),
                                          box(-5.25, -12, -4.25, 10.5, 1.5, 8.5, 'herald_trim'), box(-1, -10, 3.25, 2, 19, 1, 'herald_trim'),
                                          box(-6.5, 7, -3.5, 13, 3, 7, 'herald_trim')]),
        Part('head', 'head', (0, 22, 0), [box(-3.5, 0, -3.5, 7, 7, 7, 'herald_skin', 'herald_face'), box(-4.25, 2, -4.5, 8.5, 6, 6.5, 'herald_robe'),
                                          box(-5.5, 6, -1, 1.5, 6, 1.5, 'herald_trim'), box(4, 6, -1, 1.5, 6, 1.5, 'herald_trim')]),
        Part('arm_r', 'armA', (6, 20, 0), [box(-1.5, -9, -1.5, 3, 10, 3, 'herald_robe'), box(-1.25, -11, -1.25, 2.5, 2, 2.5, 'herald_skin'),
                                          box(-0.5, -15, 1.5, 1, 26, 1, 'herald_trim'), box(-2, 11, 0, 4, 4, 4, 'herald_orb')]),
        Part('arm_l', 'armB', (-6, 20, 0), [box(-1.5, -9, -1.5, 3, 10, 3, 'herald_robe'), box(-1.25, -11, -1.25, 2.5, 2, 2.5, 'herald_skin')]),
        Part('orbs', 'spin', (0, 30, 0), [box(-10, -1, -1, 2, 2, 2, 'herald_orb'), box(8, -1, -1, 2, 2, 2, 'herald_orb'),
                                          box(-1, 1, 8, 2, 2, 2, 'herald_orb'), box(-1, 1, -10, 2, 2, 2, 'herald_orb')], glow=True),
    ]
    return M

def boss_textures():
    t = tx.mob_texture
    t('boss_armor', '#2b1033', 0.10, 41, '#4b1f55', 22)
    t('boss_dark', '#140719', 0.12, 42, '#2b1033', 18)
    t('boss_trim', '#d99b3c', 0.12, 43, '#ffe6a0', 18)
    t('boss_glow', '#ff6a2a', 0.18, 44, '#ffe2a0', 36)
    t('boss_blade', '#8a6fd0', 0.10, 45, '#e9dcff', 24)
    t('boss_wing', '#3c0f45', 0.14, 46, '#c2384f', 20, stripes='#1a0620')
    tx.face_texture('boss_face', '#140719', '#ffb13a', '#5a1020', 47, brow=True, third=True)

def boss_model():
    halo = []
    for i in range(10):
        a = i * 2 * math.pi / 10
        x, y = math.cos(a) * 7.0, math.sin(a) * 7.0
        halo.append(box(round(x - 1.25, 2), round(y - 1.25, 2), -0.5, 2.5, 2.5, 1, 'boss_glow'))
    def wing(s):
        parts = [(0, 3, 14, 3), (2, 0, 11, 3), (3, -3, 8, 3), (4, -6, 5, 3), (10, 6, 6, 4), (13, 10, 2, 4)]
        return [box(x if s > 0 else -x - w, y, -0.5, w, h, 1, 'boss_wing') for x, y, w, h in parts] + \
               [box(0 if s > 0 else -15, 6, -0.75, 15, 1.2, 1.5, 'boss_trim')]
    return [
        Part('body', 'none', (0, 20, 0), [box(-6, -5, -3.5, 12, 12, 7, 'boss_armor'), box(-4, -8, -3, 8, 3, 6, 'boss_dark'),
             box(-6.25, -5.5, -3.75, 12.5, 1.5, 7.5, 'boss_trim'), box(-10.5, 3, -4, 6, 5, 8, 'boss_armor'),
             box(4.5, 3, -4, 6, 5, 8, 'boss_armor'), box(-10, 8, -1, 2, 4, 2, 'boss_trim'), box(8, 8, -1, 2, 4, 2, 'boss_trim')]),
        Part('core', 'none', (0, 21, 3), [box(-2.5, -2.5, 0, 5, 5, 1.2, 'boss_glow'), box(-1, -5, 0, 2, 2.5, 1, 'boss_glow')], glow=True),
        Part('head', 'head', (0, 27, 0), [box(-4, 0, -4, 8, 8, 8, 'boss_armor', 'boss_face'),
             box(-4.5, 6, -4.5, 9, 1.5, 9, 'boss_trim')]),
        Part('crown', 'head', (0, 27, 0), [box(-4.5, 7.5, 2.5, 1.5, 5, 1.5, 'boss_glow'), box(3, 7.5, 2.5, 1.5, 5, 1.5, 'boss_glow'),
             box(-0.75, 7.5, 3, 1.5, 7, 1.5, 'boss_glow'), box(-6.5, 4, -1, 2, 6, 2, 'boss_trim'), box(4.5, 4, -1, 2, 6, 2, 'boss_trim')], glow=True),
        Part('halo', 'spinz', (0, 34, -5), halo, glow=True),
        Part('arm_r', 'armA', (9, 25, 0), [box(-2.5, -12, -2.5, 5, 13, 5, 'boss_dark'), box(-3, -13, -3, 6, 4, 6, 'boss_armor'),
             box(-3.5, -12.5, 2.5, 7, 2.5, 1.5, 'boss_trim'), box(-1.5, -12, 4, 3, 1.5, 12, 'boss_blade'),
             box(-0.75, -12, 16, 1.5, 1.5, 6, 'boss_blade')]),
        Part('arm_l', 'armB', (-9, 25, 0), [box(-2.5, -12, -2.5, 5, 13, 5, 'boss_dark'), box(-3, -13, -3, 6, 4, 6, 'boss_armor'),
             box(-3.25, -9.5, -3.25, 6.5, 1, 6.5, 'boss_trim')]),
        Part('wing_r', 'wingR', (4, 22, -4.5), wing(1)),
        Part('wing_l', 'wingL', (-4, 22, -4.5), wing(-1)),
    ] + humanoid_legs(14, 3, 4.5, 'boss_dark')
