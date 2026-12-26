// Macetas pequenas: texturas y modelos. Miden 10x9; la planta baja 7 pixeles para entrar (PotBlock.SINK), y 10 en el vasito.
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
/** Plastico: casi invisible, con brillos y aros. */
function plastic(x0, y0) {
	const image = new Image(16, 16), x1 = 15 - x0
	for (let y = y0; y < 16; y++) for (let x = x0; x <= x1; x++) {
		const bright = x === x0 + 1 && y > y0 + 1, line = y === y0 || y === y0 + 3 || y === 15 || x === x0 || x === x1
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

/** Los premios del album: el dibujo de su familia y el borde dorado. Las filas van de debajo del borde a abajo. */
const GOLD = '#dcae3e', GOLD_DARK = '#a87a24'
const gilded = rows => [GOLD_ROW, SHADE_ROW, ...rows], GOLD_ROW = 'oooooooooo', SHADE_ROW = 'OOOOOOOOOO'
const inks = { g: '#4c8a3a', G: '#2f6230', l: '#8fbf58', k: '#5a4030', r: '#c4483c', p: '#d987a8', P: '#a8527c', y: '#e6b83c', w: '#fbf7ea', v: '#7a5aa8', o: GOLD, O: GOLD_DARK }
export const families = {
	monstera: ['Monstera Pot', 'Maceta de las monsteras', '#ece6d2', ['..gg..gg..', '.gGgggGgg.', '.gg.GG.gg.', '..ggGGgg..', '.gg.GG.gg.', '....GG....']],
	philodendron: ['Philodendron Pot', 'Maceta de los filodendros', '#e9cfc4', ['..gg..gg..', '.ggggGggg.', '.ggggGggg.', '..gggGgg..', '...ggGg...', '....gG....']],
	anthurium: ['Anthurium Pot', 'Maceta de los anturios', '#dfe6d6', ['..rr..rr..', '.rrrrrrrr.', '.rrryyrrr.', '..rryyrr..', '...ryyr...', '....rr....']],
	alocasia: ['Alocasia Pot', 'Maceta de las alocasias', '#cfd8d2', ['....G.....', '...GwG....', '..GGwGG...', '..GwwwGG..', '.GGGwGGG..', '.GG.w.GG..']],
	epipremnum: ['Pothos Pot', 'Maceta de los potos', '#f0e8c8', ['g....g....', 'gl..gl..g.', '.gG..gG.gl', '..g...g..g', '..gl..gl..', '...g...g..']],
	aroid: ['Arum Pot', 'Maceta de las aráceas', '#a9bf9c', ['...ww.....', '..wwyw....', '..wwyww...', '..wwyww...', '...wwwG...', '.....G....']],
	palm: ['Palm Pot', 'Maceta de las palmeras', '#ead9b0', ['.gg.gg.gg.', 'g..gGGg..g', '.gg.kk.gg.', 'g...kk...g', '....kk....', '....kk....']],
	fern: ['Fern Pot', 'Maceta de los helechos', '#d9e2c2', ['.....G....', '..g.gGg.g.', '...ggGgg..', '..g.gGg.g.', '...ggGgg..', '.....G....']],
	dracaena: ['Tough Plant Pot', 'Maceta de las duras', '#b8a690', ['..g....g..', '..gy.g.gy.', '.ggy.ggyg.', '.gGygGgyG.', '..GygGgy..', '..GygGgy..']],
	tree: ['Little Tree Pot', 'Maceta de los arbolitos', '#d5dfe2', ['...gggg...', '..gglggg..', '..ggggGg..', '...gGGg...', '....kk....', '....kk....']],
	leafy: ['Patterned Leaf Pot', 'Maceta de las hojas con dibujo', '#e6c9cf', ['....PP....', '..PPgPgP..', '.PgPgPgPP.', '.PPgPgPgP.', '..PgPgPP..', '....PP....']],
	trailing: ['Trailing Pot', 'Maceta de las colgantes', '#c9cfe0', ['g.g..g.g.g', 'v.g..v.g.v', 'g.v..g.v.g', '..g..v.g..', '..v....v..', '..........']],
	succulent: ['Succulent Pot', 'Maceta de las suculentas', '#e3b892', ['....ll....', '..l.gg.l..', '..glGGlg..', '.lgGllGgl.', '..gGGGGg..', '...gggg...']],
	flower: ['Flower Pot of the Album', 'Maceta de las de flor', '#cbb8dc', ['...vv.....', '.vvvvvv...', '.vvyyvv...', '..vyyv.vv.', '.vvvvvvyv.', '..v..v.vv.']],
	orchid: ['Orchid Collector Pot', 'Maceta de las orquídeas', '#f0eaf0', ['....pp....', '.pp.pp.pp.', '.pppPPppp.', '..ppyPpp..', '...pPPp...', '..pp..pp..']],
}
for (const [name, [en, es, color, rows]] of Object.entries(families)) pots[`album_${name}_pot`] = { en, es, side: side(color, gilded(rows), inks), top: top(GOLD), elements: bowl, prize: name }
pots.golden_pot = { en: 'Golden Pot', es: 'Maceta dorada', side: side(GOLD, ['yyyyyyyyyy', 'OOOOOOOOOO', '....ww....', '...wggw...', '..wgllgw..', '...wggw...', '....ww....'], { ...inks, y: '#f7dc7e', w: '#f7dc7e', O: '#94691d' }), top: top('#f0cf6a'), elements: bowl, prize: 'complete' }
const leg = (x, z) => box([x, 0, z], [x + 1, 11, z + 1], '#wood', [x, 5, x + 1, 16])
pots.stand_pot = { en: 'Pot on a Stand', es: 'Maceta con patas', side: side('#eceae2'), top: top('#eceae2'), wood: 'minecraft:block/stripped_oak_log', elements: [
	...[[2, 2], [13, 2], [2, 13], [13, 13]].map(([x, z]) => leg(x, z)), box([2, 5, 7.5], [14, 6, 8.5], '#wood', [2, 7, 14, 8]), box([7.5, 5, 2], [8.5, 6, 14], '#wood', [2, 7, 14, 8]),
	box([4, 6, 4], [12, 7, 12], '#side', [4, 15, 12, 16]), box([3, 7, 3], [13, 16, 13], '#side', [3, 7, 13, 16], '#top')] }

/** Le abre ranuras, con el canto mas claro a la izquierda. */
function slots(image, columns, from, to, rim) {
	for (const x of columns) for (let y = from; y <= to; y++) { image.set(x, y, [0, 0, 0, 0]); if (rim) image.set(x - 1, y, rim) }
	return image
}
function ceramic(color) {
	const image = new Image(16, 16)
	for (let y = 6; y < 16; y++) for (let x = 3; x < 13; x++) image.set(x, y, shade(color, y === 6 ? 1.14 : y === 7 ? 0.94 : y === 8 ? 0.8 : x === 5 ? 1.1 : x > 9 ? 0.86 : y > 14 ? 0.82 : 1))
	return slots(image, [6, 9], 10, 13)
}
const outer = (from, to, texture) => ({ from, to, faces: Object.fromEntries(['north', 'south', 'east', 'west', 'down'].map(f => [f, { uv: f === 'down' ? [from[0], 15, to[0], 16] : [from[0], 16 - to[1], to[0], 16 - from[1]], texture }])) })
/** De plastico: laminas que se ven por los dos lados, para que vacia no parezca rota. */
const sheets = ([x0, y0, z0], [x1, y1, z1]) => {
	const uv = [x0, 16 - y1, x1, 16 - y0], both = (from, to, a, b, uv) => ({ from, to, faces: { [a]: { uv, texture: '#outer' }, [b]: { uv, texture: '#outer' } } })
	return [both([x0, y0, z0], [x1, y1, z0], 'north', 'south', uv), both([x0, y0, z1], [x1, y1, z1], 'north', 'south', uv), both([x0, y0, z0], [x0, y1, z1], 'east', 'west', uv), both([x1, y0, z0], [x1, y1, z1], 'east', 'west', uv), both([x0, y0 + 0.02, z0], [x1, y0 + 0.02, z1], 'up', 'down', [x0, 15, x1, 16])]
}
const GLAZE = '#9fc4b4', clearCup = plastic(5, 8), clearPot = slots(plastic(4, 6), [6, 9], 10, 13, [240, 250, 252, 210])
const roots = [0, 1, 2, 3].map(level => rooted(level))
/** Los listones de la cesta, cruzados por capas como un jaulon. */
const slat = (from, to) => { const long = Math.max(to[0] - from[0], to[2] - from[2]); return { from, to, faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map((f, i) => { const wide = i > 3 ? to[0] - from[0] : i < 2 ? to[0] - from[0] : to[2] - from[2]; return [f, { uv: wide === long ? [2, 4, 2 + long, 6] : [2, 4, 4, 6], texture: '#outer' }] })) } }
const slats = [0, 1, 2, 3, 4].flatMap(i => { const y = i * 2; return i % 2 ? [slat([3, y, 2], [5, y + 2, 14]), slat([11, y, 2], [13, y + 2, 14])] : [slat([2, y, 3], [14, y + 2, 5]), slat([2, y, 11], [14, y + 2, 13])] })

/** En las que se ven las raices. inner: el sustrato; void: si vacia se le ve el fondo oscuro. */
export const clearPots = {
	clear_cup: { texture: clearCup, outer: sheets([5, 0, 5], [11, 8, 11]), inner: box([5.5, 0.5, 5.5], [10.5, 6, 10.5], '#roots', [5, 8, 11, 15]), scale: 1.25, lift: 3 },
	orchid_pot: { en: 'Clear Orchid Pot', es: 'Orquidera transparente', texture: clearPot, outer: sheets([4, 0, 4], [12, 10, 12]), inner: box([4.5, 0.5, 4.5], [11.5, 9, 11.5], '#roots', [4.5, 7, 11.5, 15.5]) },
	orchid_ceramic_pot: { en: 'Ceramic Orchid Pot', es: 'Orquidera de cerámica', texture: ceramic(GLAZE), dark: true, outer: [outer([4, 0, 4], [12, 8, 12], '#outer'),
		...[[[3, 8, 3], [13, 10, 4]], [[3, 8, 12], [13, 10, 13]], [[3, 8, 4], [4, 10, 12]], [[12, 8, 4], [13, 10, 12]]].map(([from, to]) => box(from, to, '#outer', [from[0] === 3 && to[0] === 13 ? 3 : 4, 6, from[0] === 3 && to[0] === 13 ? 13 : 12, 8], '#outer')).map(e => { e.faces.up.uv = [4, 6, 12, 7]; e.faces.down.uv = [4, 8, 12, 9]; return e })],
		inner: box([4.2, 0.5, 4.2], [11.8, 9, 11.8], '#roots', [4.5, 7, 11.5, 15.5]) },
	orchid_basket: { en: 'Slatted Orchid Basket', es: 'Orquidera de listones', wood: 'minecraft:block/stripped_spruce_log', outer: slats, inner: box([4.5, 0.5, 4.5], [11.5, 9, 11.5], '#roots', [4.5, 7, 11.5, 15.5]) },
}
export { roots, rooted }
