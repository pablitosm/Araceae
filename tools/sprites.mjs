// Plantas al estilo de vanilla: la planta entera en 16x16, montada con hojas dibujadas a mano.
import { Image } from './png.mjs'

// Tonos: h luz, l claro, m medio, d sombra, k borde oscuro, s tallo; w y v, nervios o plata.
const green = { h: '#6cb03a', l: '#4a8f28', m: '#2f7327', d: '#235424', k: '#1a381f', s: '#3f7a2a' }
const deep = { h: '#4d8a52', l: '#38734a', m: '#28593c', d: '#1d4230', k: '#142e26', s: '#4d7a3c', w: '#e6eedb', v: '#9dbd9c' }
const silver = { h: '#9dbd98', l: '#5c8f5f', m: '#3d6f48', d: '#295239', k: '#1a3a2b', s: '#5b6b35' }
const gold = { h: '#f5e88a', l: '#ead65c', m: '#d3ba45', d: '#a9943a', k: '#7d6f33', s: '#c2ab40' }
const cream = { h: '#f7f2cf', l: '#ebe4b4', m: '#d6cf98', d: '#b0ad78', k: '#84875a', s: '#c4bf88' }
const pale = { h: '#fbfbf0', l: '#eef2e0', m: '#d5e0c6', d: '#b3c5a5', k: '#8fa686', s: '#a9bf83' }

// En 16x16 ninguna pasa de 7 pixeles: mas grande, el cruce de los dos planos la parte y parece un bloque.
const leaves = {
	// Deliciosa: luz a la izquierda y cortes que entran por los bordes, a distinta altura en cada lado.
	// La de la adulta, para dibujos de 32x32: cortes hasta casi el nervio.
	huge: ['..hl...mm..', '.hhll.mmmm.', 'hhhllsmmmmd', 'hhlllsmmmmd', '....lsmmmdd', 'hhhllsm....', 'hhlllsmmmdd', '....lsmmmdd', '.hhllsm....', '.hlllsmmdk.', '...llsmdk..', '.....sk....'],
	mid: ['.hl.m..', 'hhllmd.', '..hlmmd', 'hhllm..', '.h.lmd.', '...mk..'],
	side: ['..hhl..', 'hhllmm.', '.hl.mmd', 'hhlmm..', 'l.lm.d.', '..mdk..'],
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
const whites = { stars: (x, y) => speck(x, y) < 16 || speck((x >> 1) + 7, (y >> 1) + 3) < 24, all: () => true, right: (x, y, w) => x >= w / 2 - (y % 3 === 1 ? 1 : 0), left: (x, y, w) => x < w / 2 - (y % 3 === 2 ? 1 : 0), spot: (x, y) => (x === 1 || x === 2) && y > 1 && y < 5 && x + y !== 3 || x === 5 && y === 2 }

function stamp(image, name, x0, y0, tones, { flip = false, white, light = pale, wrap = false } = {}) {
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
function line(image, [x0, y0], [x1, y1], color) {
	const n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0), 1)
	for (let i = 0; i <= n; i++) image.set(Math.round(x0 + (x1 - x0) * i / n), Math.round(y0 + (y1 - y0) * i / n), color)
}

/** Mata: cada hoja es [dibujo, x, y, opciones]; el peciolo sale solo, curvado hacia la hoja. */
function bush(list, tones, size = 16) {
	const image = new Image(size, size), root = [size / 2 - 1, size - 1]
	for (const [name, x, y] of list) {
		const cx = x + Math.floor((leaves[name][0].length - 1) / 2), cy = y + 1, bend = [Math.round((root[0] * 2 + cx) / 3), Math.round((root[1] + cy) / 2)]
		line(image, root, bend, tones.d); line(image, bend, [cx, cy], tones.s)
	}
	for (const [name, x, y, options] of list) stamp(image, name, x, y, tones, options)
	return image
}
/** Tramo de trepadora: tallo hasta la altura dada y hojas; las de 16 encajan una encima de otra. */
function vine(list, tones, height, stem = 7, size = 16) {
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
const paint = (list, level, light) => level === undefined ? list : list.map(([n, x, y, o], i) => [n, x, y, { ...o, light, white: level === 'stars' ? 'stars' : patchy[level][i % 5] }])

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

/** Dibujos de cada planta: free suelta, held de frente contra el soporte, out de perfil. */
export const sprites = {
	monstera_deliciosa: () => monsteraSprites(undefined),
	monstera_deliciosa_albo: level => monsteraSprites(level, pale),
	monstera_deliciosa_aurea: level => monsteraSprites(level, gold),
	monstera_deliciosa_thai: () => monsteraSprites('stars', cream),
	anthurium_clarinervium: () => ({ free: anthurium.map(list => bush(list, deep)) }),
	monstera_dubia: () => ({
		free: [[['scaleSmall', 6, 10]], [['scaleSmall', 3, 9], ['scaleSmall', 9, 7, F]], [['scaleSmall', 2, 8], ['scaleSmall', 10, 7, F], ['scaleSmall', 6, 4]], [['scaleSmall', 6, 1], ['scaleSmall', 1, 4], ['scaleSmall', 11, 4, F], ['scaleSmall', 2, 10], ['scaleSmall', 10, 9, F]]].map(list => bush(list, silver)),
		held: scales.map(([h, list]) => vine(list, silver, h)),
		out: [null, null, null, null],
	}),
}

/** Flor o fruto en 16x16. colors: espata, espadice. */
const flower = ['....a...', '...ab...', '..aab...', '..abyb..', '.aabyb..', '.aabyb..', '..abyb..', '...bbs..', '....s...', '....s...', '....s...', '....s...', '....s...', '....s...', '....s...', '....s...']
const fruit = flower.map((row, y) => y > 7 ? row : y < 2 ? '........' : '...xyz..')
export function bloom(rows, tones) {
	const image = new Image(16, 16)
	;(rows === 'flower' ? flower : fruit).forEach((row, y) => [...row].forEach((ch, x) => ch !== '.' && image.set(x + 4, y, ch === 's' ? green.s : tones[ch])))
	return image
}
