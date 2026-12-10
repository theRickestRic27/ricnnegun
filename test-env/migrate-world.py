"""One-off migration of ONE world from the old mod id `ricnnegun` to `rics_rinnegan_swap`.

Not part of the mod. Usage: py -3 migrate-world.py "<world folder>" [--dry]
Take a full backup copy of the world first (test-env/migration-backup/).

What it rewrites:
 - region chunks (dimensions/*/*/{region,entities,poi}/*.mca): NBT strings that are exactly `ricnnegun:<path>` (block
   states, block entity ids, item ids). The string length prefix is corrected; NBT has no other size
   fields, so only the chunk record changes. The new chunk is appended at the end of the region file
   and the header entry points to it (the old sectors stay unused, Minecraft ignores them).
 - players/data/*.dat (gzip NBT): same string rewrite.
 - players/advancements/*.json and players/stats/*.json: plain text `ricnnegun:` -> new namespace.
Left alone on purpose: level.dat (mod list only), data/fabric/registry_entries.dat (registry sync map,
Fabric drops unknown ids), *.dat_old, entities/poi (no hits), backups.
"""
import gzip, os, struct, sys, time, zlib

OLD, NEW = b'ricnnegun', b'rics_rinnegan_swap'
TOKEN = set(b'abcdefghijklmnopqrstuvwxyz0123456789_/.:-')


def rewrite_nbt(raw):
    """Replace length-prefixed NBT strings that start with `ricnnegun:`. Returns (bytes, count)."""
    out = bytearray()
    i = 0
    n = 0
    pat = OLD + b':'
    while True:
        p = raw.find(pat, i)
        if p < 0:
            out += raw[i:]
            break
        # string must begin at p, with a 2-byte length immediately before it
        if p >= 2 and p - 2 >= i:
            ln = struct.unpack('>H', raw[p - 2:p])[0]
            s = raw[p:p + ln]
            if len(s) == ln and ln < 200 and all(c in TOKEN for c in s):
                out += raw[i:p - 2]
                new = NEW + s[len(OLD):]
                out += struct.pack('>H', len(new)) + new
                i = p + ln
                n += 1
                continue
        out += raw[i:p + len(pat)]
        i = p + len(pat)
    return bytes(out), n


def migrate_region(path, dry):
    data = bytearray(open(path, 'rb').read())
    changed = 0
    for i in range(1024):
        off = struct.unpack('>I', b'\0' + bytes(data[i * 4:i * 4 + 3]))[0]
        if off == 0:
            continue
        pos = off * 4096
        ln, ct = struct.unpack('>IB', bytes(data[pos:pos + 5]))
        if ct != 2:
            raise SystemExit('unsupported chunk compression %d in %s' % (ct, path))
        raw = zlib.decompress(bytes(data[pos + 5:pos + 4 + ln]))
        if OLD + b':' not in raw:
            continue
        new, n = rewrite_nbt(raw)
        if n == 0:
            continue
        comp = zlib.compress(new)
        rec = struct.pack('>IB', len(comp) + 1, 2) + comp
        sectors = (len(rec) + 4095) // 4096
        rec += b'\0' * (sectors * 4096 - len(rec))
        end = len(data)
        assert end % 4096 == 0
        data += rec
        data[i * 4:i * 4 + 4] = struct.pack('>I', (end // 4096) << 8 | sectors)
        data[4096 + i * 4:4096 + i * 4 + 4] = struct.pack('>I', int(time.time()))
        changed += n
        print('  chunk', i, 'strings', n)
    if changed and not dry:
        tmp = path + '.migrating'
        open(tmp, 'wb').write(data)
        os.replace(tmp, path)
    return changed


def main():
    world, dry = sys.argv[1], '--dry' in sys.argv
    total = 0
    for root, _, files in os.walk(os.path.join(world, 'dimensions')):
        if os.path.basename(root) not in ('region', 'entities', 'poi'):
            continue
        for f in files:
            if f.endswith('.mca'):
                p = os.path.join(root, f)
                c = migrate_region(p, dry)
                if c:
                    print(p, c)
                    total += c
    pd = os.path.join(world, 'players', 'data')
    for f in os.listdir(pd):
        if f.endswith('.dat'):
            p = os.path.join(pd, f)
            raw = gzip.decompress(open(p, 'rb').read())
            new, n = rewrite_nbt(raw)
            if n:
                print(p, n)
                total += n
                if not dry:
                    open(p + '.migrating', 'wb').write(gzip.compress(new))
                    os.replace(p + '.migrating', p)
    for sub in ('advancements', 'stats'):
        d = os.path.join(world, 'players', sub)
        for f in os.listdir(d):
            if f.endswith('.json'):
                p = os.path.join(d, f)
                t = open(p, 'rb').read()
                if OLD + b':' in t:
                    n = t.count(OLD + b':')
                    print(p, n)
                    total += n
                    if not dry:
                        open(p, 'wb').write(t.replace(OLD + b':', NEW + b':'))
    print('total replacements', total, '(dry run)' if dry else '')


main()
