#!/usr/bin/env python3
"""zipalign-mini — rebuild ZIP with 4-byte aligned STORED entries.
Adapted for self-contained project builds (framework-only Android)."""
import struct, sys

def parse_cd(data):
    eocd = data.rfind(b"PK\x05\x06")
    if eocd < 0:
        raise SystemExit("no EOCD")
    count = struct.unpack_from("<H", data, eocd + 10)[0]
    cd_size = struct.unpack_from("<I", data, eocd + 12)[0]
    cd_off = struct.unpack_from("<I", data, eocd + 16)[0]
    entries, i = [], cd_off
    for _ in range(count):
        if struct.unpack_from("<I", data, i)[0] != 0x02014b50:
            raise SystemExit("bad CDH")
        (vmade, vneed, flags, method, mt, md, crc, csize, usize,
         nlen, elen, clen, disk, iattr, eattr, lfh) = struct.unpack_from("<HHHHHHIIIHHHHHII", data, i + 4)
        name = data[i + 46:i + 46 + nlen]
        entries.append(dict(name=name, flags=flags, method=method, mt=mt, md=md,
                            crc=crc, csize=csize, usize=usize, lfh=lfh,
                            cdh=data[i:i + 46 + nlen + elen + clen]))
        i += 46 + nlen + elen + clen
    return entries

def local_data(data, e):
    lfh = e["lfh"]
    if struct.unpack_from("<I", data, lfh)[0] != 0x04034b50:
        raise SystemExit("bad LFH " + repr(e["name"]))
    nlen, elen = struct.unpack_from("<HH", data, lfh + 26)
    start = lfh + 30 + nlen + elen
    return data[start:start + e["csize"]]

def main(src, dst, align=4):
    data = open(src, "rb").read()
    entries = parse_cd(data)
    out, placed = bytearray(), []
    for e in entries:
        blob = local_data(data, e)
        nlen = len(e["name"])
        ver_need = struct.unpack_from("<H", e["cdh"], 6)[0]
        flags = e["flags"] & ~0x8
        hdr = struct.pack("<IHHHHHIIIHH", 0x04034b50, ver_need, flags,
                          e["method"], e["mt"], e["md"], e["crc"],
                          e["csize"], e["usize"], nlen, 0)
        if e["method"] == 0:
            pad = (align - ((len(out) + 30 + nlen) % align)) % align
            out += b"\x00" * pad
        off = len(out)
        out += hdr + e["name"] + blob
        placed.append((e, off))
    cd_start = len(out)
    for e, off in placed:
        cdh = bytearray(e["cdh"])
        struct.pack_into("<I", cdh, 42, off)
        out += cdh
    cd_end = len(out)
    out += struct.pack("<IHHHHIIH", 0x06054b50, 0, 0, len(entries), len(entries),
                       cd_end - cd_start, cd_start, 0)
    open(dst, "wb").write(out)
    print("zipalign-mini: %d entries -> %s" % (len(entries), dst))

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], int(sys.argv[3]) if len(sys.argv) > 3 else 4)
