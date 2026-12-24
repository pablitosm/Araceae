// Draws the pictures of the README.   node tools/readme.mjs [SCREENSHOTS]
// SCREENSHOTS is the folder left by  ARACEAE_README=1 ./gradlew runClientGameTest ; without it only the banner is made.
import { existsSync, readdirSync, readFileSync } from 'node:fs'
import { inflateSync } from 'node:zlib'
import { Image, rgb } from './png.mjs'

const DOCS = new URL('../docs/', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1')
const TONES = ['#0a0a0a', '#12301e', '#205a38', '#46904a', '#9ccb6c', '#eef4dc'].map(rgb)
const BAYER = [[0, 32, 8, 40, 2, 34, 10, 42], [48, 16, 56, 24, 50, 18, 58, 26], [12, 44, 4, 36, 14, 46, 6, 38], [60, 28, 52, 20, 62, 30, 54, 22], [3, 35, 11, 43, 1, 33, 9, 41], [51, 19, 59, 27, 49, 17, 57, 25], [15, 47, 7, 39, 13, 45, 5, 37], [63, 31, 55, 23, 61, 29, 53, 21]]
/** value 0..5: the two nearest tones, mixed in a Bayer pattern. */
const dither = (value, x, y) => TONES[Math.max(0, Math.min(5, Math.floor(value + (BAYER[y & 7][x & 7] + 0.5) / 64)))]
const clamp = (v, a = 0, b = 1) => Math.max(a, Math.min(b, v)), smooth = (a, b, v) => { const t = clamp((v - a) / (b - a)); return t * t * (3 - 2 * t) }
const hash = (x, y, s = 0) => { let h = Math.imul(x, 374761393) ^ Math.imul(y, 668265263) ^ Math.imul(s + 11, 1274126177); h = Math.imul(h ^ (h >>> 13), 1103515245); return ((h ^ (h >>> 16)) >>> 0) / 4294967296 }
const noise = (x, y, s) => { const i = Math.floor(x), j = Math.floor(y), e = t => t * t * (3 - 2 * t), u = e(x - i), v = e(y - j), m = (a, b, t) => a + (b - a) * t; return m(m(hash(i, j, s), hash(i + 1, j, s), u), m(hash(i, j + 1, s), hash(i + 1, j + 1, s), u), v) }

/** Fat pixels: every cell of the grid is a square of the picture. */
function enlarge(grid, k) {
	const out = new Image(grid.width * k, grid.height * k)
	for (let y = 0; y < out.height; y++) for (let x = 0; x < out.width; x++) { const i = (Math.floor(y / k) * grid.width + Math.floor(x / k)) * 4; out.set(x, y, [...grid.data.subarray(i, i + 4)]) }
	return out
}
function paste(to, from, x0, y0, k = 1) {
	for (let y = 0; y < from.height * k; y++) for (let x = 0; x < from.width * k; x++) { const i = (Math.floor(y / k) * from.width + Math.floor(x / k)) * 4; if (from.data[i + 3]) to.set(x0 + x, y0 + y, [...from.data.subarray(i, i + 3)]) }
}

// --- Letters, 5 wide; the tails go below the line.
const FONT = Object.fromEntries(`
D ####.|#...#|#...#|#...#|#...#|#...#|####.
F #####|#....|#....|####.|#....|#....|#....
I .###.|..#..|..#..|..#..|..#..|..#..|.###.
J ....#|....#|....#|....#|....#|#...#|.###.
K #...#|#..#.|#.#..|##...|#.#..|#..#.|#...#
N #...#|##..#|#.#.#|#..##|#...#|#...#|#...#
O .###.|#...#|#...#|#...#|#...#|#...#|.###.
U #...#|#...#|#...#|#...#|#...#|#...#|.###.
W #...#|#...#|#...#|#.#.#|#.#.#|##.##|#...#
Z #####|....#|...#.|..#..|.#...|#....|#####
z .....|.....|#####|...#.|..#..|.#...|#####
' ..#..|..#..|.....|.....|.....|.....|.....
A .###.|#...#|#...#|#####|#...#|#...#|#...#
B ####.|#...#|#...#|####.|#...#|#...#|####.
C .###.|#...#|#....|#....|#....|#...#|.###.
E #####|#....|#....|####.|#....|#....|#####
M #...#|##.##|#.#.#|#.#.#|#...#|#...#|#...#
G .###.|#...#|#....|#.###|#...#|#...#|.###.
H #...#|#...#|#...#|#####|#...#|#...#|#...#
L #....|#....|#....|#....|#....|#....|#####
P ####.|#...#|#...#|####.|#....|#....|#....
Q .###.|#...#|#...#|#...#|#.#.#|#..#.|.##.#
R ####.|#...#|#...#|####.|#.#..|#..#.|#...#
S .####|#....|#....|.###.|....#|....#|####.
T #####|..#..|..#..|..#..|..#..|..#..|..#..
V #...#|#...#|#...#|#...#|#...#|.#.#.|..#..
a .....|.....|.###.|....#|.####|#...#|.####
b #....|#....|####.|#...#|#...#|#...#|####.
c .....|.....|.###.|#...#|#....|#...#|.###.
d ....#|....#|.####|#...#|#...#|#...#|.####
e .....|.....|.###.|#...#|#####|#....|.###.
f ..##.|.#...|####.|.#...|.#...|.#...|.#...
g .....|.....|.####|#...#|#...#|.####|....#|.###.
h #....|#....|####.|#...#|#...#|#...#|#...#
i ..#..|.....|.##..|..#..|..#..|..#..|.###.
k #....|#....|#..#.|#.#..|##...|#.#..|#..#.
l .##..|..#..|..#..|..#..|..#..|..#..|.###.
m .....|.....|##.#.|#.#.#|#.#.#|#.#.#|#.#.#
n .....|.....|####.|#...#|#...#|#...#|#...#
o .....|.....|.###.|#...#|#...#|#...#|.###.
p .....|.....|####.|#...#|#...#|####.|#....|#....
q .....|.....|.####|#...#|#...#|.####|....#|....#
r .....|.....|#.##.|##..#|#....|#....|#....
s .....|.....|.####|#....|.###.|....#|####.
t .#...|.#...|####.|.#...|.#...|.#...|..##.
u .....|.....|#...#|#...#|#...#|#...#|.####
v .....|.....|#...#|#...#|#...#|.#.#.|..#..
w .....|.....|#...#|#.#.#|#.#.#|#.#.#|.#.#.
x .....|.....|#...#|.#.#.|..#..|.#.#.|#...#
y .....|.....|#...#|#...#|#...#|.####|....#|.###.
, .....|.....|.....|.....|.....|..#..|..#..|.#...
. .....|.....|.....|.....|.....|.....|..#..`.trim().split('\n').map(l => [l[0], l.slice(2).split('|')]))
const textWidth = (text, k = 1) => text.length * 6 * k - k
function write(image, text, x0, y0, color, k = 1) {
	[...text].forEach((ch, i) => { if (ch !== ' ' && !FONT[ch]) throw new Error('No letter ' + ch); FONT[ch]?.forEach((row, y) => [...row].forEach((dot, x) => { if (dot === '#') for (let b = 0; b < k; b++) for (let a = 0; a < k; a++) image.set(x0 + (i * 6 + x) * k + a, y0 + y * k + b, color) })) })
}

// --- A monstera leaf. (x, t): across and along the midrib, from the stalk (0) to the tip (1). Returns its light, or null outside.
function leaf(x, t, { variegated = false, seed = 0 } = {}) {
	const side = Math.sign(x) || 1, a = Math.abs(x)
	if (t < -0.16 || t > 1) return null
	// Heart: two lobes behind the stalk, then narrowing to the tip.
	const edge = t < 0 ? 0.5 * Math.sqrt(clamp(1 - (t / 0.16) ** 2)) : 0.5 * Math.pow(clamp(1 - Math.pow(t, 1.9)), 0.62) + 0.1 * Math.sin(Math.PI * clamp(t * 1.5))
	if (a > edge || t < 0 && a < 0.05 + -t * 0.35) return null
	const across = a / Math.max(edge, 0.001), along = (t - a * 0.42 + 0.17) * 7.2, vein = Math.abs(along - Math.round(along)), between = 0.5 - vein
	// Splits between the veins, wider towards the edge, and a few holes by the midrib.
	if (t > -0.02 && t < 0.93 && across > 0.4 && between < 0.05 + (across - 0.4) * 0.34) return null
	if (t > 0.08 && t < 0.75 && between < 0.13 && Math.abs(across - 0.24) < 0.055) return null
	let light = 0.5 + (side < 0 ? 0.14 : -0.03) + (0.5 - vein) * -0.1 + (1 - across) * 0.05 - t * 0.08
	if (vein < 0.07 && across < 0.9) light += 0.2
	if (a < 0.014) light += 0.34
	if (variegated) { const patch = noise(x * 5 + 9, t * 7, seed + 3); if (side > 0 ? patch > 0.2 : patch > 0.74) light = 1.2 + (vein < 0.07 ? -0.18 : 0) - across * 0.1 }
	return light
}

function banner() {
	const W = 427, H = 134, grid = new Image(W, H)
	// Centre of the stalk, length, turn, how open it is, light; the first ones are in front.
	const leaves = [
		{ x: 278, y: 30, long: 98, turn: 0.2, wide: 1.02, level: 1 },
		{ x: 368, y: 30, long: 86, turn: -0.3, wide: 0.98, level: 1, variegated: true, seed: 4 },
		{ x: 208, y: 70, long: 58, turn: 0.62, wide: 0.92, level: 0.68 },
		{ x: 322, y: -14, long: 74, turn: -0.12, wide: 0.95, level: 0.6 },
		{ x: 240, y: -20, long: 72, turn: 0.4, wide: 1, level: 0.5 },
		{ x: 436, y: -26, long: 80, turn: 0.35, wide: 1, level: 0.5 },
		{ x: 352, y: 84, long: 66, turn: 0.1, wide: 1.1, level: 0.42 },
		{ x: 178, y: 92, long: 60, turn: 0.9, wide: 0.9, level: 0.34 },
		{ x: 176, y: -26, long: 62, turn: 0.3, wide: 0.95, level: 0.3 },
		{ x: 90, y: -34, long: 58, turn: -0.3, wide: 1, level: 0.2 }, { x: 24, y: 104, long: 60, turn: -0.7, wide: 1, level: 0.24 },
	]
	const stalks = [{ from: [330, 140], bend: [276, 70], to: [278, 30], level: 1 }, { from: [344, 140], bend: [378, 90], to: [368, 30], level: 0.9 }]
	const onStalk = (x, y) => stalks.some(({ from, bend, to }) => { for (let i = 0; i <= 90; i++) { const t = i / 90, u = 1 - t; if (Math.hypot(u * u * from[0] + 2 * u * t * bend[0] + t * t * to[0] - x, u * u * from[1] + 2 * u * t * bend[1] + t * t * to[1] - y) < 1.3) return true } return false })
	for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
		const text = smooth(0.75, 1.35, Math.hypot((x - 84) / 104, (y - 66) / 62))
		let value = (0.35 + noise(x / 34, y / 26, 1) * 1.1 + noise(x / 11, y / 9, 2) * 0.5) * (0.45 + 0.55 * smooth(120, 330, x)), shadow = 1
		for (const l of leaves) {
			const dx = x - l.x, dy = y - l.y, cos = Math.cos(l.turn), sin = Math.sin(l.turn), across = (dx * cos + dy * sin) / l.long / l.wide, along = (-dx * sin + dy * cos) / l.long
			const light = leaf(across, along, l)
			if (light !== null) { value = (light * 4.3 + 0.25) * l.level * (0.9 + noise(x / 20, y / 20, 7) * 0.2) * shadow; break }
			// What is behind a leaf gets its shadow.
			if (leaf(across - 0.05, along - 0.06, l) !== null) shadow *= 0.62
		}
		if (shadow === 1 && value < 1.8 && onStalk(x, y)) value = 2.7
		grid.set(x, y, dither(value * text, x, y))
	}
	write(grid, 'Araceae', 27, 38, '#f0f0f0', 3)
	write(grid, 'Rare plants to grow,', 27, 76, '#57b457'); write(grid, 'breed and keep alive', 27, 88, '#57b457')
	enlarge(grid, 6).save(DOCS + 'banner.png')
}

const NAMES = {
	monstera_deliciosa: 'deliciosa', monstera_deliciosa_albo: 'Albo', monstera_deliciosa_aurea: 'Aurea', monstera_deliciosa_thai: 'Thai', monstera_adansonii: 'adansonii', monstera_obliqua: 'obliqua', monstera_dubia: 'dubia',
	philodendron_erubescens: 'erubescens', philodendron_pink_princess: 'Pink Princess', philodendron_gloriosum: 'gloriosum', philodendron_melanochrysum: 'melanochrysum', philodendron_verrucosum: 'verrucosum', philodendron_glorious: 'Glorious', philodendron_splendid: 'Splendid',
	anthurium_clarinervium: 'clarinervium', anthurium_warocqueanum: 'warocqueanum', alocasia_reginula: 'Black Velvet', epipremnum_aureum: 'aureum',
}

banner()

// --- Pictures from the game.
/** Only what Minecraft writes: 8 bits, with or without alpha, not interlaced. */
function read(path) {
	const b = readFileSync(path), width = b.readUInt32BE(16), height = b.readUInt32BE(20), n = b[25] === 6 ? 4 : 3, parts = []
	if (b[24] !== 8 || b[25] !== 6 && b[25] !== 2 || b[28]) throw new Error('Unknown kind of PNG: ' + path)
	for (let p = 8; p < b.length; p += b.readUInt32BE(p) + 12) if (b.toString('latin1', p + 4, p + 8) === 'IDAT') parts.push(b.subarray(p + 8, p + 8 + b.readUInt32BE(p)))
	const raw = inflateSync(Buffer.concat(parts)), row = width * n, out = new Image(width, height), px = Buffer.alloc(row * height)
	for (let y = 0; y < height; y++) for (let i = 0; i < row; i++) {
		const a = i >= n ? px[y * row + i - n] : 0, u = y ? px[(y - 1) * row + i] : 0, c = y && i >= n ? px[(y - 1) * row + i - n] : 0, kind = raw[y * (row + 1)], q = a + u - c
		const near = Math.abs(q - a) <= Math.abs(q - u) && Math.abs(q - a) <= Math.abs(q - c) ? a : Math.abs(q - u) <= Math.abs(q - c) ? u : c
		px[y * row + i] = raw[y * (row + 1) + 1 + i] + [0, a, u, (a + u) >> 1, near][kind]
	}
	for (let i = 0; i < width * height; i++) { px.copy(out.data, i * 4, i * n, i * n + 3); out.data[i * 4 + 3] = 255 }
	return out
}
function crop(image, x0, y0, width, height) {
	const out = new Image(width, height)
	for (let y = 0; y < height; y++) image.data.copy(out.data, y * width * 4, ((y0 + y) * image.width + x0) * 4, ((y0 + y) * image.width + x0 + width) * 4)
	return out
}
/** The black around it goes away, from the border inwards. */
function cut(image) {
	const queue = []
	for (let x = 0; x < image.width; x++) queue.push([x, 0], [x, image.height - 1])
	for (let y = 0; y < image.height; y++) queue.push([0, y], [image.width - 1, y])
	while (queue.length) {
		const [x, y] = queue.pop(), i = (y * image.width + x) * 4
		if (x < 0 || y < 0 || x >= image.width || y >= image.height || !image.data[i + 3] || Math.max(image.data[i], image.data[i + 1], image.data[i + 2]) > 34) continue
		image.data[i + 3] = 0
		queue.push([x + 1, y], [x - 1, y], [x, y + 1], [x, y - 1])
	}
	return image
}

/** The edges dissolve into black. */
function dissolve(image, k = 4) {
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) {
		const far = Math.min(x, image.width - 1 - x, (y + 12) * 1.2, (image.height + 11 - y) * 1.2)
		if (smooth(0, 90, far) < (BAYER[Math.floor(y / k) & 7][Math.floor(x / k) & 7] + 1) / 65) image.set(x, y, TONES[0])
	}
	return image
}
/** Shelves seen from the front (LookTests.shelves): the names go on the wood, each under its plant. */
function shelves(name, image, eye, rows, top, bottom, labels) {
	const block = image.height / 2 / Math.tan(Math.PI / 12) / 24, across = x => image.width / 2 - (x - 1) * block, down = y => image.height / 2 - (y - eye) * block
	labels.forEach((lines, i) => {
		const shelf = -59 + 4 * (rows - 1 - Math.floor(i / 6)), x = across(8.5 - i % 6 * 3), height = lines.length * 27 - 6
		lines.forEach((line, j) => {
			const x0 = Math.round(x - textWidth(line, 3) / 2), y0 = Math.round(down(shelf - 0.5) - height / 2 + j * 27)
			write(image, line, x0 + 3, y0 + 3, '#150d06', 3); write(image, line, x0, y0, j === lines.length - 1 ? '#ffffff' : '#b5dc7c', 3)
		})
	})
	const x0 = Math.round(across(10.9)), y0 = Math.max(0, Math.round(down(top))), x1 = Math.round(across(-8.9)), y1 = Math.min(image.height, Math.round(down(bottom)))
	dissolve(crop(image, x0, y0, x1 - x0, y1 - y0)).save(DOCS + name + '.png')
}

const shots = process.argv[2]
if (shots && existsSync(shots)) {
	const shot = part => read(`${shots}/${readdirSync(shots).find(f => f.includes(part))}`), K = 4
	// The houseplants go by their common name, in one or two lines that fit under each pot.
	const lang = JSON.parse(readFileSync(new URL('../src/main/resources/assets/araceae/lang/en_us.json', import.meta.url), 'utf8'))
	const others = Object.keys(lang).filter(key => key.startsWith('guide.araceae.name.')).map(key => key.slice(19)).filter(id => !NAMES[id]).map(id => {
		const words = lang['guide.araceae.name.' + id].split(' '), cuts = words.map((_, i) => [words.slice(0, i).join(' '), words.slice(i).join(' ')])
		return cuts.sort((a, b) => Math.max(...a.map(t => t.length)) - Math.max(...b.map(t => t.length)))[0].filter(Boolean)
	})
	for (let page = 1; (page - 1) * 18 < others.length; page++) shelves('houseplants-' + page, shot('readme_plants_' + page), -54.38, 3, -47.6, -60.6, others.slice((page - 1) * 18, page * 18))
	shelves('plants', shot('readme_plants_0'), -54.38, 3, -47.6, -60.6, Object.entries(NAMES).map(([id, name]) => [id.split('_')[0].replace(/^./, c => c.toUpperCase()), name]))
	shelves('problems', shot('readme_problems'), -58.38, 1, -55.7, -60.5, ['Healthy', 'Thirsty', 'Root rot', 'Sunburnt', 'Leaf spot', 'Pests'].map(name => [name]))
	dissolve(crop(shot('readme_pots'), 200, 96, 1200, 520), K).save(DOCS + 'pots.png')
	// The panel and two pages of the book on a dark board.
	const back = new Image(400, 150)
	for (let y = 0; y < back.height; y++) for (let x = 0; x < back.width; x++) back.set(x, y, dither(1.9 * (1 - smooth(0.2, 1, Math.hypot((x - 200) / 215, (y - 75) / 90))) * (0.7 + noise(x / 30, y / 22, 5) * 0.6), x, y))
	const screens = enlarge(back, K)
	paste(screens, cut(crop(shot('readme_book_2'), 572, 6, 442, 546)), 330, 27); paste(screens, cut(crop(shot(readdirSync(shots).filter(f => /readme_book_\d+/.test(f)).at(-1)), 572, 6, 442, 546)), 830, 27)
	screens.save(DOCS + 'screens.png')
	// The meter's book: its three double pages, one after another.
	const desk = new Image(400, 486)
	for (let y = 0; y < desk.height; y++) for (let x = 0; x < desk.width; x++) desk.set(x, y, dither(1.9 * (1 - smooth(0.2, 1, Math.hypot((x - 200) / 215, (y - 243) / 300))) * (0.7 + noise(x / 30, y / 22, 5) * 0.6), x, y))
	const meter = enlarge(desk, K)
	for (let i = 0; i < 3; i++) paste(meter, cut(crop(shot('readme_meter_' + i), 326, 150, 948, 600)), 326, 36 + i * 636)
	meter.save(DOCS + 'meter.png')
}
