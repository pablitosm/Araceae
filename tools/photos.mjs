// Revela las fotos del libro del medidor.   ARACEAE_PHOTOS=all ./gradlew runClientGameTest   y luego   node tools/photos.mjs <capturas> [salida]
// Lo que cambia entre el decorado vacio y la foto es la planta: se queda nitida y lo demas se desenfoca, como con una camara.
import { mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs'
import { deflateSync, inflateSync } from 'node:zlib'
import { Image } from './png.mjs'
const [shots, out = new URL('./photos/', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1'), part = '0/1'] = process.argv.slice(2).filter(arg => arg !== 'cover'), [mine, total] = part.split('/').map(Number)
// Con la palabra cover al final, la portada del README: mas grande, y a todo color para que no se le vean puntos.
const COVER = process.argv.at(-1) === 'cover'
const [WIDTH, HEIGHT] = COVER ? [1920, 640] : [236, 176]
const CRC = Array.from({ length: 256 }, (_, n) => { for (let k = 0; k < 8; k++) n = n & 1 ? 0xEDB88320 ^ n >>> 1 : n >>> 1; return n >>> 0 }), crc32 = data => { let c = 0xFFFFFFFF; for (const b of data) c = CRC[(c ^ b) & 255] ^ c >>> 8; return (c ^ 0xFFFFFFFF) >>> 0 }
const K = COVER ? 1 : 4, W = WIDTH * K, H = HEIGHT * K

function read(path) {
	const b = readFileSync(path), w = b.readUInt32BE(16), h = b.readUInt32BE(20), n = b[25] === 6 ? 4 : 3, parts = []
	for (let o = 8; o < b.length;) { const size = b.readUInt32BE(o); if (b.toString('latin1', o + 4, o + 8) === 'IDAT') parts.push(b.subarray(o + 8, o + 8 + size)); o += size + 12 }
	const raw = inflateSync(Buffer.concat(parts)), stride = w * n, pixels = Buffer.alloc(h * stride)
	for (let y = 0; y < h; y++) {
		const filter = raw[y * (stride + 1)], at = y * stride
		for (let i = 0; i < stride; i++) {
			const v = raw[y * (stride + 1) + 1 + i], a = i >= n ? pixels[at + i - n] : 0, up = y ? pixels[at + i - stride] : 0, c = y && i >= n ? pixels[at + i - stride - n] : 0
			const p = a + up - c, pa = Math.abs(p - a), pb = Math.abs(p - up), pc = Math.abs(p - c)
			pixels[at + i] = v + [0, a, up, (a + up) >> 1, pa <= pb && pa <= pc ? a : pb <= pc ? up : c][filter]
		}
	}
	const image = new Float32Array(W * H * 3), left = (w - W) >> 1, top = (h - H) >> 1
	if (left < 0 || top < 0) throw Error(`${path}: ${w}x${h}`)
	for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) for (let k = 0; k < 3; k++) image[(y * W + x) * 3 + k] = (pixels[(y + top) * stride + (x + left) * n + k] / 255) ** 2.2
	return image
}
/** Desenfoque de disco: las luces se abren en circulos. */
function blur(image, radius) {
	const result = new Float32Array(image.length), sums = new Float64Array((W + 1) * 3), spans = []
	for (let dy = -radius; dy <= radius; dy++) spans.push([dy, Math.floor(Math.sqrt(radius * radius - dy * dy))])
	const weight = new Float32Array(W * H)
	for (let y = 0; y < H; y++) {
		for (let x = 0; x < W; x++) for (let k = 0; k < 3; k++) sums[(x + 1) * 3 + k] = sums[x * 3 + k] + image[(y * W + x) * 3 + k]
		for (const [dy, half] of spans) {
			const to = y + dy
			if (to < 0 || to >= H) continue
			for (let x = 0; x < W; x++) { const a = Math.max(0, x - half), b = Math.min(W, x + half + 1), i = to * W + x; weight[i] += b - a; for (let k = 0; k < 3; k++) result[i * 3 + k] += sums[b * 3 + k] - sums[a * 3 + k] }
		}
	}
	for (let i = 0; i < W * H; i++) for (let k = 0; k < 3; k++) result[i * 3 + k] /= weight[i]
	return result
}
function grow(mask, radius, keep) {
	const pass = (m, dx, dy) => m.map((_, i) => { const x = i % W, y = (i / W) | 0; for (let d = -radius; d <= radius; d++) { const X = x + dx * d, Y = y + dy * d; if (X >= 0 && Y >= 0 && X < W && Y < H && m[Y * W + X] === keep) return keep } return 1 - keep })
	return pass(pass(mask, 1, 0), 0, 1)
}
/** Sin motas: las hojitas que caen de los arboles tambien cambian. */
function whole(mask) {
	const seen = new Uint8Array(W * H)
	for (let start = 0; start < W * H; start++) {
		if (!mask[start] || seen[start]) continue
		const found = [start]; seen[start] = 1
		for (let n = 0; n < found.length; n++) { const i = found[n], x = i % W; for (const j of [i - W, i + W, x ? i - 1 : -1, x < W - 1 ? i + 1 : -1]) if (j >= 0 && j < W * H && mask[j] && !seen[j]) { seen[j] = 1; found.push(j) } }
		if (found.length < (COVER ? 2600 : 260)) for (const i of found) mask[i] = 0
	}
	return mask
}
function develop(photo, empty, soft) {
	let mask = new Uint8Array(W * H)
	for (let i = 0; i < W * H; i++) mask[i] = [0, 1, 2].some(k => Math.abs(photo[i * 3 + k] ** 0.45 - empty[i * 3 + k] ** 0.45) > 0.025) ? 1 : 0
	mask = whole(grow(grow(mask, 2, 1), 2, 0))
	const pixels = Buffer.alloc(WIDTH * HEIGHT * 3)
	for (let y = 0; y < HEIGHT; y++) for (let x = 0; x < WIDTH; x++) {
		const sum = [0, 0, 0]
		for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const at = (y * K + j) * W + x * K + i, from = mask[at] ? photo : soft; for (let k = 0; k < 3; k++) sum[k] += from[at * 3 + k] }
		const u = x / WIDTH - 0.5, v = y / HEIGHT - 0.5, shade = 1.12 - 0.75 * (u * u + v * v)
		// Un poco mas clara y calida, con mas contraste.
		for (let k = 0; k < 3; k++) { const c = Math.min(1, sum[k] / (K * K) * shade * 1.25 * [1.06, 1, 0.9][k]) ** (1 / 2.2), s = c * c * (3 - 2 * c); pixels[(y * WIDTH + x) * 3 + k] = Math.round(255 * (0.03 + 0.96 * (c * 0.65 + s * 0.35))) }
	}
	return pixels
}
/** PNG de 128 colores: corte por la mediana y un tramado suave. */
function save(path, pixels) {
	const N = WIDTH * HEIGHT, boxes = [Array.from({ length: N }, (_, i) => i)]
	const spread = box => [0, 1, 2].map(k => { let a = 255, b = 0; for (const i of box) { const v = pixels[i * 3 + k]; if (v < a) a = v; if (v > b) b = v } return b - a })
	const ranked = boxes.map(box => ({ box, spread: spread(box) }))
	while (ranked.length < 128) {
		let best = 0, score = -1; ranked.forEach((r, i) => { const s = Math.max(...r.spread) * Math.sqrt(r.box.length); if (s > score) { score = s; best = i } })
		const { box, spread: s } = ranked[best], k = s.indexOf(Math.max(...s)); if (box.length < 2 || !s[k]) break
		box.sort((a, b) => pixels[a * 3 + k] - pixels[b * 3 + k]); const half = [box.slice(0, box.length >> 1), box.slice(box.length >> 1)]
		ranked.splice(best, 1, ...half.map(b => ({ box: b, spread: spread(b) })))
	}
	const palette = ranked.map(({ box }) => [0, 1, 2].map(k => box.reduce((t, i) => t + pixels[i * 3 + k], 0) / box.length)), error = Float32Array.from(pixels), raw = Buffer.alloc((WIDTH + 1) * HEIGHT)
	for (let y = 0; y < HEIGHT; y++) for (let x = 0; x < WIDTH; x++) {
		const i = (y * WIDTH + x) * 3; let best = 0, near = Infinity
		palette.forEach((c, p) => { const d = (c[0] - error[i]) ** 2 * 0.3 + (c[1] - error[i + 1]) ** 2 * 0.59 + (c[2] - error[i + 2]) ** 2 * 0.11; if (d < near) { near = d; best = p } })
		raw[y * (WIDTH + 1) + 1 + x] = best
		for (let k = 0; k < 3; k++) { const e = (error[i + k] - palette[best][k]) * 0.6; for (const [dx, dy, w] of [[1, 0, 7 / 16], [-1, 1, 3 / 16], [0, 1, 5 / 16], [1, 1, 1 / 16]]) if (x + dx >= 0 && x + dx < WIDTH && y + dy < HEIGHT) error[((y + dy) * WIDTH + x + dx) * 3 + k] += e * w }
	}
	const chunk = (type, data) => { const body = Buffer.concat([Buffer.from(type, 'latin1'), data]), head = Buffer.alloc(4), tail = Buffer.alloc(4); head.writeUInt32BE(data.length); tail.writeUInt32BE(crc32(body)); return Buffer.concat([head, body, tail]) }
	const header = Buffer.alloc(13); header.writeUInt32BE(WIDTH, 0); header.writeUInt32BE(HEIGHT, 4); header[8] = 8; header[9] = 3
	const file = Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', header), chunk('PLTE', Buffer.from(palette.flat().map(Math.round))), chunk('IDAT', deflateSync(raw, { level: 9 })), chunk('IEND', Buffer.alloc(0))])
	writeFileSync(path, file); return file.length
}
mkdirSync(out, { recursive: true })
const files = readdirSync(shots).filter(f => /photo_/.test(f) && f.includes('_cover') === COVER), empties = {}
let bytes = 0, count = 0
for (const file of files) {
	const [, scene] = /photo_empty_(\w+)\.png/.exec(file) ?? []
	if (scene) { const image = read(`${shots}/${file}`); empties[scene] = [image, blur(image, COVER ? 15 : 13)] }
}
for (const file of files.filter((_, i) => i % total === mine)) {
	const [, kind, scene, plant] = /photo_(home|wild)_([a-z]+)_(\w+)\.png/.exec(file) ?? []
	if (kind && COVER) {
		const image = new Image(WIDTH, HEIGHT), pixels = develop(read(`${shots}/${file}`), ...empties[scene])
		for (let i = 0; i < WIDTH * HEIGHT; i++) { pixels.copy(image.data, i * 4, i * 3, i * 3 + 3); image.data[i * 4 + 3] = 255 }
		image.save(`${out}/cover.png`)
	} else if (kind) { bytes += save(`${out}/${plant}_${kind}.png`, develop(read(`${shots}/${file}`), ...empties[scene])); count++ }
}
console.log(count, 'fotos,', Math.round(bytes / 1024), 'KB')
