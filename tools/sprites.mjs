// Plantas al estilo de vanilla: la planta entera en 16x16, montada con hojas dibujadas a mano.
import { Image } from './png.mjs'

// Tonos: h luz, l claro, m medio, d sombra, k borde oscuro, s tallo; w y v, nervios o plata.
export const green = { h: '#6cb03a', l: '#4a8f28', m: '#2f7327', d: '#235424', k: '#1a381f', s: '#3f7a2a' }
export const deep = { h: '#4d8a52', l: '#38734a', m: '#28593c', d: '#1d4230', k: '#142e26', s: '#4d7a3c', w: '#e6eedb', v: '#9dbd9c' }
export const silver = { h: '#9dbd98', l: '#5c8f5f', m: '#3d6f48', d: '#295239', k: '#1a3a2b', s: '#5b6b35' }
export const gold = { h: '#f5e88a', l: '#ead65c', m: '#d3ba45', d: '#a9943a', k: '#7d6f33', s: '#c2ab40' }
export const cream = { h: '#f7f2cf', l: '#ebe4b4', m: '#d6cf98', d: '#b0ad78', k: '#84875a', s: '#c4bf88' }
export const lime = { h: '#7cc25c', l: '#56a548', m: '#3c8a3c', d: '#2b6b30', k: '#1d4d27', s: '#8fcb72' }
const lace = { h: '#93d676', l: '#6fbb58', m: '#549f4a', d: '#3a7f3c', k: '#2a5f31', s: '#84c868' }
const redback = { h: '#549447', l: '#3c7a3a', m: '#2d6034', d: '#64323a', k: '#43202a', s: '#a34f4c' }
const burgundy = { h: '#4b6b4e', l: '#38553d', m: '#2a4232', d: '#1f2f28', k: '#151f1c', s: '#7a3346' }
export const pink = { h: '#f9b4cc', l: '#ee8bb0', m: '#d96c95', d: '#b04f76', k: '#7d3856', s: '#c25a82' }
const velvet = { h: '#41673b', l: '#325433', m: '#25402a', d: '#192c1e', k: '#101c14', s: '#b5c46e', v: '#6f8d4a' }
const bright = { h: '#3f7a42', l: '#306438', m: '#244e2e', d: '#183a22', k: '#102818', s: '#a6dc6c', v: '#7db757' }
const splendid = { h: '#3f7040', l: '#305a35', m: '#23462b', d: '#17301e', k: '#0f2015', s: '#bcd673', v: '#86a953' }
const satin = { h: '#5a9c6a', l: '#458557', m: '#356d48', d: '#255238', k: '#183a28', s: '#eef4e2', v: '#b4d0ae' }
const glorious = { h: '#4c8450', l: '#3a6d42', m: '#2b5636', d: '#1d3f29', k: '#132b1d', s: '#dce8b8', v: '#98b87c' }
const queen = { h: '#3f7a4c', l: '#30633e', m: '#234d32', d: '#173625', k: '#0f2519', s: '#dbe8cc', v: '#86aa80' }
const black = { h: '#47584e', l: '#303f38', m: '#232e2a', d: '#181f1e', k: '#0d1211', s: '#66754f', w: '#dbe3d8', v: '#93a499' }
export const pothos = { h: '#8ccf4a', l: '#64b344', m: '#48963b', d: '#307532', k: '#235a2a', s: '#6da545' }
export const butter = { h: '#f6f2ac', l: '#ebe482', m: '#d6cf68', d: '#aeb052', k: '#7d8a40', s: '#c9c765' }
export const pale = { h: '#fbfbf0', l: '#eef2e0', m: '#d5e0c6', d: '#b3c5a5', k: '#8fa686', s: '#a9bf83' }

// En 16x16 ninguna pasa de 7 pixeles: mas grande, el cruce de los dos planos la parte y parece un bloque.
export const leaves = {
	// Deliciosa: luz a la izquierda y cortes que entran por los bordes, a distinta altura en cada lado.
	// La de la adulta, para dibujos de 32x32: cortes hasta casi el nervio.
	huge: ['..hl...mm..', '.hhll.mmmm.', 'hhhllsmmmmd', 'hhlllsmmmmd', '....lsmmmdd', 'hhhllsm....', 'hhlllsmmmdd', '....lsmmmdd', '.hhllsm....', '.hlllsmmdk.', '...llsmdk..', '.....sk....'],
	mid: ['.hl.m..', 'hhllmd.', '..hlmmd', 'hhllm..', '.h.lmd.', '...mk..'],
	side: ['..hhl..', 'hhllmm.', '.hl.mmd', 'hhlmm..', 'l.lm.d.', '..mdk..'],
	// Adansonii: agujeros a los lados del nervio. Obliqua: casi todo agujero.
	holes: ['.hl.mm.', 'hhllmmd', 'h.lsm.d', 'hhlsmmd', 'h.lsm.d', 'hhlsmmd', '.hlsmd.', '..lsd..', '...k...'],
	holesSmall: ['.h.m.', 'hhlmd', 'h.s.d', 'hlsmd', '.lsd.', '..k..'],
	lace: ['.hllmm.', 'h..s..d', 'hl.s.md', 'h.lsm.d', 'h..s..d', '.l.s.m.', '.hlsmd.', '..lsd..', '...k...'],
	laceSmall: ['.hlm.', 'h.s.d', 'hlsmd', 'h.s.d', '.lsd.', '..k..'],
	// Flecha larga, de borde rojizo.
	arrowHuge: ['.h.....m.', 'hhl...mmd', 'hhll.mmmd', 'hhllsmmmd', 'hhllsmmmd', '.hllsmmd.', '.hllsmmd.', '.hllsmmd.', '..hlsmd..', '..hlsmd..', '..hlsmd..', '...lsd...', '....k....'],
	arrow: ['h.....m', 'hhl.mmd', 'hhlsmmd', '.hlsmd.', '.hlsmd.', '..lsd..', '..lsd..', '...k...'],
	arrowSmall: ['h...m', 'hlsmd', '.lsm.', '.lsd.', '..k..'],
	// Terciopelo con nervios finos: larga la melanochrysum, ancha la verrucosum y la gloriosum.
	longHuge: ['..h...m..', '.hhl.mmd.', 'hhllsmmmd', 'hvhlsmmvd', 'hhvlsmvmd', 'hhlvsvmmd', 'hvllsmmvd', 'hhvlsmvmd', '.hlvsvmd.', '.hllsmmd.', '.hvlsmvd.', '..hvsvd..', '..hlsmd..', '...lsd...', '....k....'],
	long: ['.h.m.', 'hlsmd', 'hvsvd', 'hlsmd', 'hvsvd', '.lsd.', '.lsd.', '..k..'],
	wideHuge: ['..hhl.mmd..', '.hhhl.mmmd.', 'hvhhlsmmmvd', 'hhvhlsmmvmd', 'hhhvlsmvmmd', 'hvhhvsvmmvd', 'hhvhlsmmvmd', '.hhvlsmvmd.', '.hhhvsvmmd.', '..hhlsmmd..', '...hlsmd...', '....lsd....', '.....k.....'],
	wide: ['.hl.mm.', 'hvlsmvd', 'hhvsvmd', 'hvlsmvd', '.hvsvd.', '..lsd..', '...k...'],
	wideSmall: ['.l.m.', 'hvsvd', 'hlsmd', '.lsd.', '..k..'],
	// Splendid: entre sus dos padres, ancha arriba y larga.
	splendidHuge: ['..hhl.mmd..', '.hhhl.mmmd.', 'hvhhlsmmmvd', 'hhvhlsmmvmd', 'hhhvlsmvmmd', 'hvhhvsvmmvd', 'hhvhlsmmvmd', 'hhhvlsmvmmd', '.hvhvsvmvd.', '.hhvlsmvmd.', '..hhvsvmd..', '..hhlsmmd..', '...hlsmd...', '....lsd....', '.....k.....'],
	// Warocqueanum: cinta colgante.
	strap: ['.hl.md.', 'hhlsmmd', ...Array(4).fill(['hvlsmvd', 'hhvsvmd', 'hhlsmmd']).flat(), '.hvsvd.', '.hlsmd.', '..lsd..', '..lsd..', '...k...'],
	strapMid: ['.h.m.', 'hlsmd', 'hvsvd', 'hlsmd', 'hvsvd', 'hlsmd', 'hvsvd', '.lsd.', '.lsd.', '..k..'],
	// Poto: corazon liso.
	plain: ['.hl.m.', 'hhllmd', 'hhllmd', 'hhlmmd', '.hlmd.', '..md..', '..k...'],
	small: ['.hl.', 'hllm', 'hlmd', '.md.'],
	tiny: ['hl.', 'lmd', '.d.'],
	// Clarinervium: corazon oscuro con el nervio claro insinuado.
	heartMid: ['.l..m.', 'lvlmvd', 'llwwmd', 'lvwvmd', '.lwmd.', '..md..'],
	heartSmall: ['l.m.', 'lwmd', '.wd.', '.d..'],
	// Dubia: escama plateada con el nervio oscuro.
	scale: ['.ll.m..', 'lhlmhm.', 'lhhmlhd', 'mlhmhmd', '.mlmmd.', '..mdk..', '..dk...'],
	scaleSmall: ['.l.m', 'lhmd', 'mlmd', '.dk.'],
}

/** Que pixeles de la hoja van en blanco. */
const speck = (x, y) => (Math.imul(x * 31 + y * 17 + 5, 2654435761) >>> 0) % 100
const whites = { marble: (x, y) => speck(x >> 1, y) < 52, middle: (x, y, w) => Math.abs(x - (w - 1) / 2 - (y % 3 - 1) * 0.5) < 1.2, rim: (x, y, w) => x < 2 + (y % 4 === 1) || x > w - 3 - (y % 5 === 2), streaks: (x, y) => [2, 9, 13].includes((x * 5 + y * 3) % 14) || x < 2 && y > 1 && y < 4, stars: (x, y) => speck(x, y) < 16 || speck((x >> 1) + 7, (y >> 1) + 3) < 24, all: () => true, right: (x, y, w) => x >= w / 2 - (y % 3 === 1 ? 1 : 0), left: (x, y, w) => x < w / 2 - (y % 3 === 2 ? 1 : 0), spot: (x, y) => (x === 1 || x === 2) && y > 1 && y < 5 && x + y !== 3 || x === 5 && y === 2 }

export function stamp(image, name, x0, y0, tones, { flip = false, white, light = pale, wrap = false } = {}) {
	const rows = leaves[name], w = rows[0].length
	// Sombra sobre lo que queda detras, para que las hojas se separen.
	const at = (x, y) => rows[y]?.[flip ? w - 1 - x : x] ?? '.', row16 = y => wrap ? (y + 16) % 16 : y
	for (let y = 0; y <= rows.length; y++) for (let x = -1; x <= w; x++) {
		const px = x0 + x, py = row16(y0 + y)
		if (at(x, y) !== '.' || ![[0, -1], [-1, 0], [1, 0]].some(([dx, dy]) => at(x + dx, y + dy) !== '.')) continue
		if (px >= 0 && px < image.width && py >= 0 && py < image.height && image.data[(py * image.width + px) * 4 + 3]) image.set(px, py, tones.k)
	}
	rows.forEach((row, y) => [...row].forEach((ch, x) => {
		if (ch === '.') return
		const px = flip ? w - 1 - x : x
		image.set(x0 + px, row16(y0 + y), (white && whites[white](px, y, w) ? light : tones)[ch] ?? tones[ch])
	}))
}
export function line(image, [x0, y0], [x1, y1], color) {
	const n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0), 1)
	for (let i = 0; i <= n; i++) image.set(Math.round(x0 + (x1 - x0) * i / n), Math.round(y0 + (y1 - y0) * i / n), color)
}

/** Lo que se dibuja: la planta entera (null, para iconos y el libro), solo el tallo (-1) o solo una hoja, que sale con tamano y altura al azar. */
export const piece = { only: null }
export const loose = () => piece.only !== null && piece.only >= 0
export const luck = k => { let h = Math.imul(piece.only * 7919 + k * 1299709 + 77, 2654435761); h = Math.imul(h ^ h >>> 15, 1597334677); return ((h ^ h >>> 13) >>> 0) / 4294967296 }
/** Recorre las hojas que tocan. bunch: cuantas van juntas en cada pieza. */
export const each = (list, draw, bunch = 1) => list.forEach((item, i) => { if (piece.only === null || Math.floor(i / bunch) === piece.only) draw(item, i) })
/** La misma hoja, algo mas pequena: se le quitan filas y columnas, nunca el nervio. */
function smaller(name, k) {
	const key = name + '-' + k, rows = leaves[name], w = rows[0].length, out = [Math.floor(w / 4), w - 1 - Math.floor(w / 4)].slice(0, k)
	leaves[key] ??= rows.filter((_, y) => !(y % 3 === 2 && y < rows.length - 3 && y <= k * 3)).map(row => [...row].filter((_, x) => !out.includes(x)).join(''))
	return key
}
/** Una hoja suelta se dibuja a la derecha del tallo: el modelo ya la gira. */
function scatter([name, x, y, options], size) {
	const big = leaves[name].length > 9, leaf = big ? smaller(name, Math.floor(luck(1) * 3)) : leaves[name][0].length > 5 && luck(1) < 0.35 ? smaller(name, 1) : name
	const w = leaves[leaf][0].length, h = leaves[leaf].length, away = Math.abs(x + leaves[name][0].length / 2 - size / 2)
	const nx = Math.round(size / 2 + Math.max(w / 4, away * (0.75 + luck(2) * 0.4)) - w / 2), ny = Math.round(y + (luck(3) - 0.5) * size * 0.4)
	return [leaf, Math.max(0, Math.min(size - w, nx)), Math.max(0, Math.min(size - h - 2, ny)), { ...options, flip: true }]
}

/** Mata: cada hoja es [dibujo, x, y, opciones]; el peciolo sale solo, curvado hacia la hoja. */
export function bush(list, tones, size = 16) {
	if (piece.only !== null) list = list.slice(piece.only, piece.only < 0 ? 0 : piece.only + 1).map(leaf => scatter(leaf, size))
	const image = new Image(size, size), root = [size / 2 - 1, size - 1]
	for (const [name, x, y] of list) {
		const cx = x + Math.floor((leaves[name][0].length - 1) / 2), cy = y + 1, bend = [Math.round((root[0] * 2 + cx) / 3), Math.round((root[1] + cy) / 2)]
		line(image, root, bend, tones.d); line(image, bend, [cx, cy], tones.s)
	}
	for (const [name, x, y, options] of list) stamp(image, name, x, y, tones, options)
	return image
}
/** Hoja de trepadora con su peciolo; el tallo queda en el borde izquierdo. */
function sprig(leaf, tones) {
	const image = new Image(16, 16)
	if (!leaf) return image
	const [name, , , options] = scatter(leaf, 16), x = leaves[name].length > 9 ? 2 : 1
	line(image, [0, 2], [x + (leaves[name][0].length >> 1), 2], tones.s)
	stamp(image, name, x, 1, tones, options)
	return image
}
/** Tramo de trepadora: tallo hasta la altura dada y hojas; las de 16 encajan una encima de otra. */
function vine(list, tones, height, stem = 7, size = 16) {
	if (loose()) return sprig(list[piece.only], tones)
	if (piece.only !== null) list = []
	const image = new Image(size, size), wrap = height === 16
	for (let y = 16 - height; y < 16; y++) { image.set(stem, y, tones.s); image.set(stem + 1, y, y % 4 ? tones.d : tones.s) }
	for (const [name, x, y, options] of list) stamp(image, name, x, y, tones, { ...options, wrap })
	return image
}

const F = { flip: true }
const monstera = {
	free: [
		[['small', 3, 8], ['tiny', 9, 10, F]],
		[['small', 1, 7], ['small', 10, 6, F], ['small', 6, 3]],
		[['mid', 5, 0], ['mid', 0, 3], ['side', 9, 3, F], ['side', 1, 9], ['mid', 9, 9, F]],
		[['huge', 2, 5], ['huge', 19, 1, F], ['huge', 0, 17], ['huge', 20, 15, F], ['mid', 9, 0], ['small', 17, 24, F]],
	],
	held: [
		[6, [['tiny', 5, 10]]],
		[11, [['small', 3, 10], ['small', 9, 6, F]]],
		[16, [['mid', 1, 0], ['small', 9, 5, F], ['small', 3, 9], ['mid', 8, 11, F]]],
		[16, [['huge', 3, 0], ['huge', 18, 7, F], ['small', 11, 12], ['small', 17, 4, F]]],
	],
	// De perfil: el tallo a la izquierda, contra el soporte, y las hojas hacia fuera.
	out: [null, null, [16, [['mid', 2, 2], ['mid', 3, 10, F]]], [16, [['huge', 3, 3, F], ['small', 2, 0]]]],
}
const patchy = [ // Por hoja, en orden, segun lo blanca que sea la planta.
	['spot', undefined, undefined, undefined, undefined], ['left', 'right', 'spot', 'all', 'right'], ['all', 'all', 'all', 'all', 'all'],
]
const paint = (list, level, light) => level === undefined ? list : list.map(([n, x, y, o], i) => [n, x, y, { ...o, light, white: typeof level === 'string' ? level : patchy[level][i % 5] }])

function monsteraSprites(level, light) {
	// La adulta va en 32x32: dos bloques de alto y de ancho si esta suelta, y uno de alto si trepa.
	const size = age => age === 3 ? 32 : 16
	return {
		free: monstera.free.map((list, age) => bush(paint(list, level, light), green, size(age))),
		held: monstera.held.map(([h, list], age) => vine(paint(list, level, light), green, h, size(age) / 2 - 1, size(age))),
		out: monstera.out.map((v, age) => v && vine(paint(v[1], level, light), green, v[0], 0, size(age))),
	}
}
const anthurium = [
	[['heartSmall', 3, 8], ['heartSmall', 9, 10, F]],
	[['heartSmall', 1, 7], ['heartSmall', 10, 7, F], ['heartSmall', 6, 4]],
	[['heartMid', 5, 1], ['heartMid', 0, 5], ['heartMid', 10, 5, F], ['heartSmall', 6, 9]],
	[['heartMid', 5, 0], ['heartMid', 0, 3], ['heartMid', 10, 3, F], ['heartMid', 1, 9], ['heartMid', 9, 9, F]],
]
const scales = [
	[6, [['scaleSmall', 4, 10]]],
	[11, [['scaleSmall', 3, 11], ['scaleSmall', 8, 8, F], ['scaleSmall', 4, 5]]],
	[16, [['scaleSmall', 3, 0], ['scaleSmall', 8, 4, F], ['scaleSmall', 3, 8], ['scaleSmall', 8, 12, F]]],
	[16, [['scale', 1, 0], ['scale', 8, 4, F], ['scale', 1, 8], ['scale', 8, 12, F]]],
]

/** Trepadora a partir de sus hojas. huge: si la tiene, de adulta ocupa dos bloques. */
export function climber(tones, { small, mid, huge }, level, light) {
	const w = n => leaves[n][0].length, h = n => leaves[n].length, put = list => paint(list, level, light)
	const full = [[mid, Math.floor((15 - w(mid)) / 2), 0], [mid, 0, 3], [mid, 16 - w(mid), 2, F], [small, 2, 15 - h(small)], [small, 14 - w(small), 14 - h(small), F]]
	const half = [[mid, Math.floor((15 - w(mid)) / 2), 1], [mid, 0, 5], [mid, 16 - w(mid), 4, F]]
	const pair = [[mid, 7 - w(mid), 0], [mid, 9, 8 - Math.floor(h(mid) / 4), F], [small, 7 - w(small), 16 - h(small)], [small, 9, 1, F]]
	const sparse = [[mid, 7 - w(mid), 0], [small, 9, 4, F], [small, 7 - w(small), 10], [small, 9, 11, F]]
	// Las hojas con agujeros necesitan aire detras para que se vean.
	const size = age => age === 3 && huge ? 32 : 16, airy = !huge && h(mid) > 8
	const free = [
		[[small, 2, 7], [small, 9, 9, F]],
		[[small, 1, 7], [small, 15 - w(small), 6, F], [small, 5, 2]],
		huge ? full : airy ? [[mid, 5, 0], [small, 0, 7], [small, 11, 6, F]] : half,
		huge ? [[mid, 9, 0], [huge, 2, 5], [huge, 30 - w(huge), 1, F], [huge, 0, 29 - h(huge)], [huge, 32 - w(huge), 27 - h(huge), F], [small, 17, 23, F]] : airy ? [[mid, 0, 3], [mid, 9, 0, F], [small, 6, 9]] : full,
	]
	const held = [
		[6, [[small, 7 - w(small), 9]]],
		[11, [[small, 7 - w(small), 9], [small, 9, 5, F]]],
		[16, huge ? pair : sparse],
		[16, huge ? [[huge, 14 - w(huge), 0], [huge, 18, 8, F], [small, 17, 2, F]] : pair],
	]
	const out = [null, null, [16, [[mid, 2, 1], [small, 3, 10, F]]], [16, huge ? [[huge, 3, 1, F]] : [[mid, 2, 0], [mid, 4, 7, F]]]]
	return {
		free: free.map((list, age) => bush(put(list), tones, size(age))),
		held: held.map(([height, list], age) => vine(put(list), tones, height, size(age) / 2 - 1, size(age))),
		out: out.map((v, age) => v && vine(put(v[1]), tones, v[0], 0, size(age))),
	}
}

/** Rastrera: las adultas son anchas y bajas, con el rizoma a la vista. */
function creeper(tones) {
	const lists = [
		[['wideSmall', 5, 7]],
		[['wideSmall', 1, 7], ['wideSmall', 10, 5, F]],
		[['wide', 0, 3], ['wide', 9, 1, F], ['wideSmall', 5, 9]],
		[['wideHuge', 0, 15], ['wideHuge', 21, 13, F], ['wide', 12, 11], ['wideSmall', 9, 24]],
	]
	return { free: lists.map((list, age) => {
		const size = age === 3 ? 32 : 16, image = bush(list, tones, size), reach = [1, 3, 5, 10][age]
		if (!loose()) for (let x = -reach; x <= reach; x++) image.set(size / 2 - 1 + x, size - 1, x % 3 ? '#6b4a34' : '#8a6443')
		return image
	}) }
}

const straps = [
	[['long', 2, 6], ['long', 9, 7, F]],
	[['long', 1, 6], ['long', 10, 5, F], ['long', 5, 1]],
	[['strapMid', 1, 4], ['strapMid', 10, 3, F], ['long', 5, 0]],
	[['strap', 1, 7], ['strap', 24, 5, F], ['strap', 7, 2], ['strap', 18, 0, F], ['strapMid', 13, 11]],
]
const blackVelvet = [
	[['heartSmall', 3, 9], ['heartSmall', 9, 10, F]],
	[['heartSmall', 1, 8], ['heartSmall', 10, 8, F], ['heartSmall', 6, 5]],
	[['heartMid', 1, 6], ['heartMid', 9, 5, F], ['heartSmall', 6, 11]],
	[['heartMid', 5, 2], ['heartMid', 0, 5], ['heartMid', 10, 6, F], ['heartSmall', 3, 11], ['heartSmall', 9, 12, F]],
]

/** Dibujos de cada planta: free suelta, held de frente contra el soporte, out de perfil. */
export const sprites = {
	monstera_deliciosa: () => monsteraSprites(undefined),
	monstera_deliciosa_albo: level => monsteraSprites(level, pale),
	monstera_deliciosa_aurea: level => monsteraSprites(level, gold),
	monstera_deliciosa_thai: () => monsteraSprites('stars', cream),
	monstera_adansonii: () => climber(lime, { small: 'holesSmall', mid: 'holes' }),
	monstera_obliqua: () => climber(lace, { small: 'laceSmall', mid: 'lace' }),
	philodendron_erubescens: () => climber(redback, { small: 'arrowSmall', mid: 'arrow', huge: 'arrowHuge' }),
	philodendron_pink_princess: level => climber(burgundy, { small: 'arrowSmall', mid: 'arrow', huge: 'arrowHuge' }, level, pink),
	philodendron_melanochrysum: () => climber(velvet, { small: 'wideSmall', mid: 'long', huge: 'longHuge' }),
	philodendron_verrucosum: () => climber(bright, { small: 'wideSmall', mid: 'wide', huge: 'wideHuge' }),
	philodendron_splendid: () => climber(splendid, { small: 'wideSmall', mid: 'wide', huge: 'splendidHuge' }),
	philodendron_gloriosum: () => creeper(satin),
	philodendron_glorious: () => creeper(glorious),
	epipremnum_aureum: () => climber(pothos, { small: 'small', mid: 'plain' }, 'streaks', butter),
	anthurium_warocqueanum: () => ({ free: straps.map((list, age) => bush(list, queen, age === 3 ? 32 : 16)) }),
	alocasia_reginula: () => ({ free: blackVelvet.map(list => bush(list, black)) }),
	anthurium_clarinervium: () => ({ free: anthurium.map(list => bush(list, deep)) }),
	monstera_dubia: () => ({
		free: [[['scaleSmall', 6, 10]], [['scaleSmall', 3, 9], ['scaleSmall', 9, 7, F]], [['scaleSmall', 2, 8], ['scaleSmall', 10, 7, F], ['scaleSmall', 6, 4]], [['scaleSmall', 6, 1], ['scaleSmall', 1, 4], ['scaleSmall', 11, 4, F], ['scaleSmall', 2, 10], ['scaleSmall', 10, 9, F]]].map(list => bush(list, silver)),
		held: scales.map(([h, list]) => vine(list, silver, h)),
		out: [null, null, null, null],
	}),
}

/** Flor o fruto en 16x16. colors: espata, espadice. */
const flower = ['....a...', '...ab...', '..aab...', '..abyb..', '.aabyb..', '.aabyb..', '..abyb..', '...bbs..', '....s...', '....s...', '....s...', '....s...', '....s...', '....s...', '....s...', '....s...']
/** Ramillete de florecitas, para palmeras y arbolitos. */
const spray = ['....a...', '..a.b.a.', '..byaybb', '.a.aba..', '.bya.yab', '..ab.ab.', '...bsb..', ...Array(9).fill('....s...')]
/** Flor abierta de cinco petalos. */
const star = ['...aa...', '..aaab..', 'aa.aa.ab', 'aaayyabb', '.abyyab.', '..aaab..', '.aab.ab.', '.ab..bb.', ...Array(8).fill('....s...')]
const shapes = { flower, spray, star }
const fruit = flower.map((row, y) => y > 7 ? row : y < 2 ? '........' : '...xyz..')
export function bloom(rows, tones) {
	const image = new Image(16, 16)
	;(shapes[rows] ?? fruit).forEach((row, y) => [...row].forEach((ch, x) => ch !== '.' && image.set(x + 4, y, ch === 's' ? green.s : tones[ch])))
	return image
}

// --- Aspectos de una planta mal cuidada, a partir de su dibujo sano.
const mix = (a, b, k) => a.map((v, i) => Math.round(v + (b[i] - v) * k))
const noise = (x, y) => ((x * 73 + y * 151 + x * y * 31) % 97 + 97) % 97
const paintLook = {
	// Lacia y sin color.
	wilted: (c, light) => mix(c, [60 + light * 90, 62 + light * 66, 32 + light * 40], 0.7),
	yellow: (c, light) => mix(c, [120 + light * 125, 100 + light * 115, 28 + light * 50], 0.78),
	// Bordes y puntas secos y calvas palidas. En las hojas finas, que son todo borde, solo a trozos.
	burnt: (c, light, x, y, { edge, thin, tip }) => {
		const n = noise(x >> 1, y >> 1)
		return thin ? (n < 24 || tip && n < 70 ? [112, 70, 36] : c) : edge ? [112, 70, 36] : n < 30 ? [206, 178, 120] : c
	},
	// Manchas pardas con cerco amarillo.
	spotted: (c, light, x, y, { mark }) => mark ? [[62, 36, 22], [92, 56, 30], [214, 186, 62]][mark - 1] : c,
	// Punteado palido, muy menudo. Sobre lo blanco, bronceado.
	infested: (c, light, x, y) => noise(x, y) % 3 ? mix(c, [168, 166, 112], 0.3) : light > 0.62 ? mix(c, [150, 122, 74], 0.6) : mix(c, [230, 222, 172], 0.7),
	// Borra blanca, con su sombra para que se vea tambien sobre lo blanco.
	mealy: (c, light, x, y, { mark }) => mark ? [[250, 250, 246], [226, 226, 222], [150, 148, 142]][mark - 1] : mix(c, [150, 150, 130], 0.15),
}
export const looks = ['healthy', ...Object.keys(paintLook)]
/** Lo que se pinta en cada mancha: [x, y, tono]. Los tonos bajos tapan a los altos. */
const marks = {
	spotted: { every: 17, shape: [[0, 0, 1], [1, 0, 1], [0, 1, 2], [1, 1, 1], [-1, 0, 3], [0, -1, 3], [2, 1, 3]] },
	mealy: { every: 15, shape: [[0, 0, 1], [1, 0, 1], [0, 1, 2], [1, 1, 3], [0, 2, 3]] },
}

/** Reparte manchas por la hoja, separadas, y siempre alguna por pequena que sea. */
function blotches(image, look, solid, thin) {
	const at = new Map(), kind = marks[look]
	if (!kind) return at
	const all = [], chosen = []
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) if (solid(x, y)) all.push([x, y])
	// Antes en lo ancho de la hoja que en el rabillo.
	const order = ([x, y]) => (thin(x, y) ? 1000 : 0) + noise(x * 5 + 3, y * 7 + 1), wanted = Math.max(2, Math.round(all.length / kind.every))
	for (const [x, y] of all.sort((a, b) => order(a) - order(b))) if (chosen.length < wanted && chosen.every(([a, b]) => Math.abs(a - x) + Math.abs(b - y) > 3)) chosen.push([x, y])
	for (const [x, y] of chosen) for (const [dx, dy, tone] of kind.shape) {
		const key = (y + dy) * image.width + x + dx
		if (solid(x + dx, y + dy) && (at.get(key) ?? 9) > tone) at.set(key, tone)
	}
	return at
}

/** droop: las hojas de fuera cuelgan. Solo sirve con la planta suelta; agarrada se descolocaria del tallo. stem: es un tallo, que ni se quema ni se mancha. */
export function withLook(image, look, Image, droop, stem) {
	if (look === 'healthy' || stem && (look === 'burnt' || look === 'spotted')) return image
	const out = new Image(image.width, image.height), at = (x, y) => x < 0 || y < 0 || x >= image.width || y >= image.height ? 0 : image.data[(y * image.width + x) * 4 + 3]
	const inside = (x, y) => at(x, y) && at(x - 1, y) && at(x + 1, y) && at(x, y - 1) && at(x, y + 1)
	const thin = (x, y) => ![[0, 0], [1, 0], [-1, 0], [0, 1], [0, -1], [1, 1], [-1, 1], [1, -1], [-1, -1]].some(([dx, dy]) => inside(x + dx, y + dy))
	const spots = blotches(image, look, at, thin)
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) {
		if (!at(x, y)) continue
		const i = (y * image.width + x) * 4, c = [...image.data.subarray(i, i + 3)], light = (c[0] * 0.3 + c[1] * 0.59 + c[2] * 0.11) / 255
		const edge = !at(x - 1, y) || !at(x + 1, y) || !at(x, y + 1), fall = look === 'wilted' && droop ? Math.floor(Math.abs(x - image.width / 2 + 0.5) / 3) : 0
		out.set(x, Math.min(image.height - 1, y + fall), paintLook[look](c, light, x, y, { edge, thin: thin(x, y), tip: !at(x, y + 1) || !at(x - 1, y) !== !at(x + 1, y), mark: spots.get(y * image.width + x) }))
	}
	return out
}
