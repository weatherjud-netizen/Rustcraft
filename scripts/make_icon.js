// Rustcraft Boost mod icon generator (128x128 PNG), zero deps. Author: NapoleonJavaON
const zlib = require('zlib');
const fs = require('fs');
const S = 128;
const buf = Buffer.alloc(S * S * 4);
function set(x, y, r, g, b, a = 255) {
  x |= 0; y |= 0;
  if (x < 0 || y < 0 || x >= S || y >= S) return;
  const i = (y * S + x) * 4;
  // alpha blend over existing
  const na = a / 255, oa = buf[i + 3] / 255;
  const outA = na + oa * (1 - na);
  if (outA <= 0) return;
  buf[i]     = Math.round((r * na + buf[i]     * oa * (1 - na)) / outA);
  buf[i + 1] = Math.round((g * na + buf[i + 1] * oa * (1 - na)) / outA);
  buf[i + 2] = Math.round((b * na + buf[i + 2] * oa * (1 - na)) / outA);
  buf[i + 3] = Math.round(outA * 255);
}
// rounded green gradient background
for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) {
  const t = (x + y) / (2 * S);
  set(x, y, Math.round(0x1E + (0x3D - 0x1E) * t), Math.round(0x8F + (0xDC - 0x8F) * t), Math.round(0x52 + (0x84 - 0x52) * t));
}
// lightning bolt (boost)
const bolt = [[70,18],[44,70],[60,70],[50,110],[86,56],[68,56],[82,18]];
function inPoly(px, py, poly) {
  let inside = false;
  for (let i = 0, j = poly.length - 1; i < poly.length; j = i++) {
    const xi = poly[i][0], yi = poly[i][1], xj = poly[j][0], yj = poly[j][1];
    if ((yi > py) !== (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) inside = !inside;
  }
  return inside;
}
for (let y = 0; y < S; y++) for (let x = 0; x < S; x++)
  if (inPoly(x, y, bolt)) set(x, y, 0x0E, 0x11, 0x16);
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const t = Buffer.from(type, 'ascii');
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(Buffer.concat([t, data])) >>> 0);
  return Buffer.concat([len, t, data, crc]);
}
let T = null;
function crc32(b) {
  if (!T) { T = []; for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1; T[n] = c >>> 0; } }
  let c = 0xFFFFFFFF;
  for (let i = 0; i < b.length; i++) c = T[(c ^ b[i]) & 0xFF] ^ (c >>> 8);
  return (c ^ 0xFFFFFFFF) >>> 0;
}
const ihdr = Buffer.alloc(13);
ihdr.writeUInt32BE(S, 0); ihdr.writeUInt32BE(S, 4); ihdr[8] = 8; ihdr[9] = 6;
const raw = Buffer.alloc(S * (S * 4 + 1));
for (let y = 0; y < S; y++) { raw[y * (S * 4 + 1)] = 0; buf.copy(raw, y * (S * 4 + 1) + 1, y * S * 4, (y + 1) * S * 4); }
const png = Buffer.concat([
  Buffer.from([137,80,78,71,13,10,26,10]),
  chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw, { level: 9 })), chunk('IEND', Buffer.alloc(0))
]);
fs.mkdirSync('mod/src/main/resources/assets/rustcraft_boost', { recursive: true });
fs.writeFileSync('mod/src/main/resources/assets/rustcraft_boost/icon.png', png);
console.log('wrote mod icon', png.length, 'bytes');