// Macetas pequenas: texturas y modelos. Miden 10x9; la planta baja 7 pixeles para entrar (PotBlock.SINK).
import { Image, rgb } from './png.mjs'

const GLAZES = { white: '#eceae2', orange: '#e08a3c', magenta: '#c25aa8', light_blue: '#86c5dc', yellow: '#ecc64c', lime: '#9cc850', pink: '#eea6b8', gray: '#5c6266', light_gray: '#b4b6b0', cyan: '#3a9a9c', purple: '#8458a8', blue: '#3f5aa6', brown: '#8a5f42', green: '#5c7c40', red: '#b84440', black: '#2e2d33' }
const ES = { white: 'blanca', orange: 'naranja', magenta: 'magenta', light_blue: 'azul claro', yellow: 'amarilla', lime: 'verde lima', pink: 'rosa', gray: 'gris', light_gray: 'gris claro', cyan: 'cian', purple: 'morada', blue: 'azul', brown: 'marrón', green: 'verde', red: 'roja', black: 'negra' }
const shade = (color, k) => rgb(color).map(v => Math.min(255, Math.round(v * k)))
const SOIL = ['#4a3324', '#523828', '#422d20', '#4a3324', '#5a3f2d']
// Alguna mota de perlita, pocas.
const soil = (x, y) => (x * 11 + y * 17 + x * y * 5) % 37 === 3 ? '#a89a86' : SOIL[(x * 5 + y * 3 + x * y) % SOIL.length]

/** Cara de una maceta esmaltada, en x 3..12 e y 7..15; paint: dibujo de 10x9 encima. */
function side(color, paint = [], colors = {}) {
	const image = new Image(16, 16)
	for (let y = 7; y < 16; y++) for (let x = 3; x < 13; x++) {
		const k = y === 7 ? 1.12 : y === 8 ? 0.9 : x === 3 ? 0.94 : x === 5 && y < 13 ? 1.1 : x > 10 ? 0.86 : y > 13 ? 0.82 : 1
		image.set(x, y, shade(color, k))
		const mark = paint[y - 7]?.[x - 3]
		if (colors[mark]) image.set(x, y, colors[mark])
	}
	return image
}
function top(color) {
	const image = new Image(16, 16)
	for (let y = 3; y < 13; y++) for (let x = 3; x < 13; x++) image.set(x, y, x === 3 || y === 3 || x === 12 || y === 12 ? shade(color, x === 12 || y === 12 ? 0.9 : 1.1) : soil(x, y))
	return image
}
function weave() {
	const image = new Image(16, 16)
	for (let y = 7; y < 16; y++) for (let x = 3; x < 13; x++) image.set(x, y, shade('#c79a5c', y === 7 || y === 15 ? 0.72 : ((x >> 1) + y) % 2 ? 1.08 : 0.82))
	return image
}
/** Vaso de plastico: casi invisible, con brillos y aros. */
function plastic() {
	const image = new Image(16, 16)
	for (let y = 6; y < 16; y++) for (let x = 4; x < 12; x++) {
		const bright = x === 5 && y > 7, line = y === 6 || y === 9 || y === 15 || x === 4 || x === 11
		image.set(x, y, bright ? [255, 255, 255, 190] : line ? [226, 240, 246, 150] : [214, 232, 240, 45])
	}
	return image
}
/** Sustrato visto por el vaso, con mas raices cuanto mayor es la planta. */
function rooted(level, below) {
	const image = new Image(16, 16)
	for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) image.set(x, y, below ? [...below.data.subarray((y * 16 + x) * 4, (y * 16 + x) * 4 + 3)] : soil(x, y))
	const paths = [[[8, 7], [8, 8], [7, 9], [7, 10]], [[9, 8], [10, 9], [10, 10], [9, 11], [9, 12], [7, 11], [6, 12]], [[6, 9], [5, 10], [5, 11], [5, 13], [6, 14], [7, 14], [8, 14], [9, 14], [10, 13], [10, 12], [8, 12], [8, 11]]]
	for (const path of paths.slice(0, level)) path.forEach(([x, y], i) => image.set(x, y, i % 3 ? '#fbf5e4' : '#e2d6b4'))
	return image
}

const painted = {
	face: [['', '', '', '', '..k....k..', '.k.k..k.k.', 'pp......pp', '....kk....'], { k: '#3d3230', p: '#eea39a' }],
	leaf: [['', '', '...ggkgg..', '..gg.k.gg.', '..gggkggg.', '..g..k..g.', '...ggkgg..', '.....k....'], { g: '#4c9640', k: '#2c6a30' }],
	tile: [['', 'bbbbbbbbbb', 'b...bb...b', '..y.bb.y..', '.b.bbbb.b.', '..y.bb.y..', 'b...bb...b', 'bbbbbbbbbb'], { b: '#3565ae', y: '#e6b23c' }],
}
const box = (from, to, side, uv, top = side, extra = {}) => ({ from, to, ...extra, faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, f === 'up' || f === 'down' ? { uv: [from[0], from[2], to[0], to[2]], texture: f === 'up' ? top : side } : { uv, texture: side }])) })
const bowl = [box([4, 0, 4], [12, 1, 12], '#side', [4, 15, 12, 16]), box([3, 1, 3], [13, 9, 13], '#side', [3, 7, 13, 15], '#top')]

/** Nombre: { en, es, side, top, elements, recipe }. */
export const pots = { terracotta_pot: { en: 'Terracotta Pot', es: 'Maceta de barro', side: side('#b9674a'), top: top('#b9674a'), elements: [
	box([3, 0, 3], [13, 1, 13], '#side', [3, 14, 13, 15]), box([4, 1, 4], [12, 6, 12], '#side', [4, 10, 12, 15]), box([3, 6, 3], [13, 9, 13], '#side', [3, 7, 13, 10], '#top')] } }
const cap = s => s.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join(' ')
for (const [name, color] of Object.entries(GLAZES)) pots[name + '_pot'] = { en: `${cap(name)} Pot`, es: `Maceta ${ES[name]}`, side: side(color), top: top(color), elements: bowl, dye: name }
for (const [name, en, es, color] of [['face', 'Sleepy Face Pot', 'Maceta con carita', '#f0dcc4'], ['leaf', 'Leaf Pot', 'Maceta con hoja', '#eceae2'], ['tile', 'Tile Pot', 'Maceta de azulejo', '#f1efe6']]) pots[name + '_pot'] = { en, es, side: side(color, ...painted[name]), top: top(color), elements: bowl }
pots.basket_pot = { en: 'Wicker Basket', es: 'Cesta de mimbre', side: weave(), top: top('#b98c50'), elements: bowl }
const leg = (x, z) => box([x, 0, z], [x + 1, 11, z + 1], '#wood', [x, 5, x + 1, 16])
pots.stand_pot = { en: 'Pot on a Stand', es: 'Maceta con patas', side: side('#eceae2'), top: top('#eceae2'), wood: 'minecraft:block/stripped_oak_log', elements: [
	...[[2, 2], [13, 2], [2, 13], [13, 13]].map(([x, z]) => leg(x, z)), box([2, 5, 7.5], [14, 6, 8.5], '#wood', [2, 7, 14, 8]), box([7.5, 5, 2], [8.5, 6, 14], '#wood', [2, 7, 14, 8]),
	box([4, 6, 4], [12, 7, 12], '#side', [4, 15, 12, 16]), box([3, 7, 3], [13, 16, 13], '#side', [3, 7, 13, 16], '#top')] }

export const cup = { plastic: plastic(), rooted, roots: [0, 1, 2, 3].map(level => rooted(level)), elements: [
	box([4.5, 0.5, 4.5], [11.5, 9, 11.5], '#roots', [4.5, 7, 11.5, 15.5]),
	{ from: [4, 0, 4], to: [12, 10, 12], faces: Object.fromEntries(['north', 'south', 'east', 'west', 'down'].map(f => [f, { uv: f === 'down' ? [5, 10, 6, 11] : [4, 6, 12, 16], texture: '#plastic' }])) },
] }
