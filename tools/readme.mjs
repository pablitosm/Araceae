// Draws the pictures of the README.   node tools/readme.mjs [SCREENSHOTS]
// SCREENSHOTS is the folder left by  ARACEAE_README=1 ./gradlew runClientGameTest
// The banner needs cover.png in it:  ARACEAE_PHOTOS=cover ./gradlew runClientGameTest , then  node tools/photos.mjs SCREENSHOTS SCREENSHOTS cover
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

const NAMES = {
	monstera_deliciosa: 'deliciosa', monstera_deliciosa_albo: 'Albo', monstera_deliciosa_aurea: 'Aurea', monstera_deliciosa_thai: 'Thai', monstera_adansonii: 'adansonii', monstera_obliqua: 'obliqua', monstera_dubia: 'dubia',
	philodendron_erubescens: 'erubescens', philodendron_pink_princess: 'Pink Princess', philodendron_gloriosum: 'gloriosum', philodendron_melanochrysum: 'melanochrysum', philodendron_verrucosum: 'verrucosum', philodendron_glorious: 'Glorious', philodendron_splendid: 'Splendid',
	anthurium_clarinervium: 'clarinervium', anthurium_warocqueanum: 'warocqueanum', alocasia_reginula: 'Black Velvet', epipremnum_aureum: 'aureum',
}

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

/** The name over a photo with the background out of focus, darker on that side so that it reads well. */
function banner(name, photo, x0, width, left, k) {
	const image = crop(photo, x0, 0, width, photo.height), small = Math.round(k * 0.36), top = Math.round(photo.height / 2 - k * 7.2), below = top + k * 7 + small * 7
	const lines = [['Araceae', top, k, '#ffffff'], ['Rare plants to grow,', below, small, '#e4f2c4'], ['breed and collect', below + small * 11, small, '#e4f2c4']]
	// The shadow of the letters, soft.
	const letters = new Image(width, image.height), shadow = new Float32Array(width * image.height)
	for (const [text, y, size, color] of lines) write(letters, text, left, y, color, size)
	for (let i = 0; i < shadow.length; i++) shadow[i] = letters.data[i * 4 + 3] / 255
	for (let pass = 0; pass < 3; pass++) for (const step of [1, width]) {
		const from = shadow.slice(), reach = 7
		for (let i = 0; i < shadow.length; i++) { let sum = 0; for (let d = -reach; d <= reach; d++) sum += from[i + d * step] ?? 0; shadow[i] = sum / (reach * 2 + 1) }
	}
	for (let y = 0; y < image.height; y++) for (let x = 0; x < width; x++) {
		const i = (y * width + x) * 4, shade = (0.42 + 0.58 * smooth(width * 0.22, width * 0.56, x)) * (1 - 0.6 * (shadow[y * width + x] || 0))
		if (letters.data[i + 3]) letters.data.copy(image.data, i, i, i + 3)
		else [0.94, 1, 0.92].forEach((tint, c) => { image.data[i + c] = Math.round(image.data[i + c] * shade * (1 - (1 - tint) * (1 - shade))) })
	}
	image.save(DOCS + name + '.png')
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
	const x0 = Math.round(across(10.9)), y0 = Math.max(0, Math.round(down(top))), x1 = Math.round(across(-8.9 + 3 * Math.max(0, 6 - labels.length))), y1 = Math.min(image.height, Math.round(down(bottom)))
	dissolve(crop(image, x0, y0, x1 - x0, y1 - y0)).save(DOCS + name + '.png')
}

const shots = process.argv[2]
if (shots && existsSync(shots + '/cover.png')) {
	const photo = read(shots + '/cover.png')
	banner('banner', photo, 0, 1920, 110, 15)
	// 1280x640, for the link previews of GitHub: it is uploaded by hand in Settings.
	banner('social', photo, 240, 1280, 60, 11)
} else if (shots && existsSync(shots)) {
	const shot = part => read(`${shots}/${readdirSync(shots).find(f => f.includes(part))}`), K = 4
	// The houseplants go by their common name, in one or two lines that fit under each pot.
	const lang = JSON.parse(readFileSync(new URL('../src/main/resources/assets/araceae/lang/en_us.json', import.meta.url), 'utf8'))
	const others = Object.keys(lang).filter(key => key.startsWith('guide.araceae.name.')).map(key => key.slice(19)).filter(id => !NAMES[id]).map(id => {
		const words = lang['guide.araceae.name.' + id].split(' '), cuts = words.map((_, i) => [words.slice(0, i).join(' '), words.slice(i).join(' ')])
		return cuts.sort((a, b) => Math.max(...a.map(t => t.length)) - Math.max(...b.map(t => t.length)))[0].filter(Boolean)
	})
	for (let page = 1; (page - 1) * 18 < others.length; page++) {
		const names = others.slice((page - 1) * 18, page * 18), rows = Math.ceil(names.length / 6)
		shelves('houseplants-' + page, shot('readme_plants_' + page), rows === 1 ? -58.38 : -54.38, rows, rows === 1 ? -55.7 : -47.6, rows === 1 ? -60.5 : -60.6, names)
	}
	shelves('plants', shot('readme_plants_0'), -54.38, 3, -47.6, -60.6, Object.entries(NAMES).map(([id, name]) => [id.split('_')[0].replace(/^./, c => c.toUpperCase()), name]))
	shelves('problems', shot('readme_problems'), -58.38, 1, -55.7, -60.5, ['Healthy', 'Thirsty', 'Pale', 'Sunburnt', 'Little bugs'].map(name => [name]))
	dissolve(crop(shot('readme_pots'), 200, 96, 1200, 520), K).save(DOCS + 'pots.png')
	dissolve(crop(shot('readme_prizes'), 250, 200, 1100, 420), K).save(DOCS + 'prizes.png')
	// The two books: a few double pages, one after another, on a dark board.
	const books = (name, pages) => {
		const height = 9 + pages.length * 159, desk = new Image(400, height)
		for (let y = 0; y < height; y++) for (let x = 0; x < 400; x++) desk.set(x, y, dither(1.9 * (1 - smooth(0.2, 1, Math.hypot((x - 200) / 215, (y - height / 2) / (height * 0.62)))) * (0.7 + noise(x / 30, y / 22, 5) * 0.6), x, y))
		const board = enlarge(desk, K)
		pages.forEach((page, i) => paste(board, cut(crop(shot(page), 326, 150, 948, 600)), 326, 36 + i * 636))
		board.save(DOCS + name + '.png')
	}
	books('meter', ['readme_meter_0', 'readme_meter_1', 'readme_meter_2'])
	crop(shot('readme_table'), 320, 150, 960, 600).save(DOCS + 'table.png')
	books('album', ['readme_album_0', 'readme_album_1'])
	books('screens', ['readme_guide_thirst', 'readme_guide_plants'])
}
