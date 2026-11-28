// Generates a PNG release banner with zero dependencies (Node + zlib).
// Author: NapoleonJavaON
const zlib = require('zlib');
const fs = require('fs');

const W = 1000, H = 320;
const buf = Buffer.alloc(W * H * 4); // RGBA

function set(x, y, r, g, b, a = 255) {
  if (x < 0 || y < 0 || x >= W || y >= H) return;
  const i = (y * W + x) * 4;
  buf[i] = r; buf[i + 1] = g; buf[i + 2] = b; buf[i + 3] = a;
}

// diagonal gradient background #0E1116 -> #13251C
for (let y = 0; y < H; y++) {
  for (let x = 0; x < W; x++) {
    const t = (x / W + y / H) / 2;
    const r = Math.round(0x0E + (0x13 - 0x0E) * t);
    const g = Math.round(0x11 + (0x25 - 0x11) * t);
    const b = Math.round(0x16 + (0x1C - 0x16) * t);
    set(x, y, r, g, b);
  }
}

// filled hexagon (cube) centered
function hex(cx, cy, rad, r, g, b) {
  for (let y = Math.floor(cy - rad); y <= cy + rad; y++) {
    for (let x = Math.floor(cx - rad); x <= cx + rad; x++) {
      const dx = x - cx, dy = y - cy;
      const ang = Math.atan2(dy, dx);
      const dist = Math.sqrt(dx * dx + dy * dy);
      // hexagon radius at this angle
      const sector = Math.PI / 3;
      const a = ((ang % sector) + sector) % sector - sector / 2;
      const edge = rad * Math.cos(Math.PI / 6) / Math.cos(a);
      if (dist <= edge) set(x, y, r, g, b);
    }
  }
}

hex(200, 160, 100, 0x3D, 0xDC, 0x84);
hex(200, 160, 62, 0x1E, 0x8F, 0x52);
hex(200, 160, 40, 0x0E, 0x11, 0x16);
hex(200, 160, 24, 0x3D, 0xDC, 0x84);

// accent bar
for (let y = 200; y < 244; y++)
  for (let x = 342; x < 592; x++) {
    const t = (x - 342) / 250;
    set(x, y, Math.round(0x3D + (0x2B - 0x3D) * t), Math.round(0xDC + (0xB3 - 0xDC) * t), Math.round(0x84 + (0x6B - 0x84) * t));
  }

// encode PNG
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const t = Buffer.from(type, 'ascii');
  const crcBuf = Buffer.concat([t, data]);
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(crcBuf) >>> 0);
  return Buffer.concat([len, t, data, crc]);
}
let CRC_TABLE = null;
function crc32(b) {
  if (!CRC_TABLE) {
    CRC_TABLE = [];
    for (let n = 0; n < 256; n++) {
      let c = n;
      for (let k = 0; k < 8; k++) c = c & 1 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1;
      CRC_TABLE[n] = c >>> 0;
    }
  }
  let crc = 0xFFFFFFFF;
  for (let i = 0; i < b.length; i++) crc = CRC_TABLE[(crc ^ b[i]) & 0xFF] ^ (crc >>> 8);
  return (crc ^ 0xFFFFFFFF) >>> 0;
}

const sig = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
const ihdr = Buffer.alloc(13);
ihdr.writeUInt32BE(W, 0); ihdr.writeUInt32BE(H, 4);
ihdr[8] = 8; ihdr[9] = 6; ihdr[10] = 0; ihdr[11] = 0; ihdr[12] = 0;

// add filter byte (0) per scanline
const raw = Buffer.alloc(H * (W * 4 + 1));
for (let y = 0; y < H; y++) {
  raw[y * (W * 4 + 1)] = 0;
  buf.copy(raw, y * (W * 4 + 1) + 1, y * W * 4, (y + 1) * W * 4);
}
const idat = zlib.deflateSync(raw, { level: 9 });

const png = Buffer.concat([sig, chunk('IHDR', ihdr), chunk('IDAT', idat), chunk('IEND', Buffer.alloc(0))]);
fs.mkdirSync('docs', { recursive: true });
fs.writeFileSync('docs/banner.png', png);
console.log('wrote docs/banner.png', png.length, 'bytes');