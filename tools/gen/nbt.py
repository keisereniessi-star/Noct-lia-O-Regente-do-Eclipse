"""Minimal NBT reader/writer (Java edition, gzip)."""
import gzip, struct, io

class Int(int): pass
class Byte(int): pass
class Short(int): pass
class Long(int): pass
class Float(float): pass
class Double(float): pass

def _tag(v):
    if isinstance(v, Byte) or isinstance(v, bool): return 1
    if isinstance(v, Short): return 2
    if isinstance(v, Long): return 4
    if isinstance(v, int): return 3
    if isinstance(v, Float): return 5
    if isinstance(v, float): return 6
    if isinstance(v, str): return 8
    if isinstance(v, list): return 9
    if isinstance(v, dict): return 10
    raise TypeError(type(v))

def _wstr(o, s):
    b = s.encode('utf-8'); o.write(struct.pack('>H', len(b))); o.write(b)

def _wpayload(o, v):
    t = _tag(v)
    if t == 1: o.write(struct.pack('>b', int(v)))
    elif t == 2: o.write(struct.pack('>h', v))
    elif t == 3: o.write(struct.pack('>i', v))
    elif t == 4: o.write(struct.pack('>q', v))
    elif t == 5: o.write(struct.pack('>f', v))
    elif t == 6: o.write(struct.pack('>d', v))
    elif t == 8: _wstr(o, v)
    elif t == 9:
        if not v: o.write(struct.pack('>bi', 0, 0)); return
        et = _tag(v[0])
        assert all(_tag(x) == et for x in v), 'mixed list %r' % v[:3]
        o.write(struct.pack('>bi', et, len(v)))
        for x in v: _wpayload(o, x)
    elif t == 10:
        for k, x in v.items():
            o.write(struct.pack('>b', _tag(x))); _wstr(o, k); _wpayload(o, x)
        o.write(b'\x00')

def write(path, root):
    o = io.BytesIO()
    o.write(b'\x0a'); _wstr(o, ''); _wpayload(o, root)
    with open(path, 'wb') as f:
        with gzip.GzipFile(fileobj=f, mode='wb', mtime=0, filename='') as g:
            g.write(o.getvalue())

def read(path):
    with gzip.open(path, 'rb') as f:
        d = io.BytesIO(f.read())
    def rd(fmt): return struct.unpack(fmt, d.read(struct.calcsize(fmt)))[0]
    def rstr(): return d.read(rd('>H')).decode('utf-8', 'replace')
    def payload(t):
        if t == 1: return Byte(rd('>b'))
        if t == 2: return Short(rd('>h'))
        if t == 3: return rd('>i')
        if t == 4: return Long(rd('>q'))
        if t == 5: return Float(rd('>f'))
        if t == 6: return Double(rd('>d'))
        if t == 7: return [Byte(rd('>b')) for _ in range(rd('>i'))]
        if t == 8: return rstr()
        if t == 9:
            et = rd('>b'); n = rd('>i'); return [payload(et) for _ in range(n)]
        if t == 10:
            r = {}
            while True:
                tt = rd('>b')
                if tt == 0: return r
                k = rstr(); r[k] = payload(tt)
        if t == 11: return [rd('>i') for _ in range(rd('>i'))]
        if t == 12: return [Long(rd('>q')) for _ in range(rd('>i'))]
        raise ValueError(t)
    t = rd('>b'); rstr(); return payload(t)
