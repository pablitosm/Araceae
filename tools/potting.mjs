// La mesa de sustratos: pantalla, bloque, saquito y lo que se ve dentro de las macetas.
import { Image, rgb } from './png.mjs'

const mix = (a, b, t) => rgb(a).map((v, i) => Math.round(v + (rgb(b)[i] - v) * t))
const noise = (x, y) => { const s = Math.sin(x * 127.1 + y * 311.7) * 43758.5453; return s - Math.floor(s) }
const sheet = new Image(512, 512)
const rect = (x, y, w, h, color) => { for (let j = y; j < y + h; j++) for (let i = x; i < x + w; i++) sheet.set(i, j, typeof color === 'function' ? color(i, j) : color) }

// --- El tablero, 320x200: tablones con veta, juntas, clavos y canto.
const [W, H] = [320, 200]
const plank = (x, y) => { const row = Math.floor(y / 25), shift = row * 71 % 160, grain = noise(x >> 4, y * 3 + row) * 0.55 + noise(x >> 1, y) * 0.18; return y % 25 === 24 || (x + shift) % 160 === 0 ? rgb('#5a3b21') : y % 25 === 0 ? mix('#b9854f', '#a87643', grain) : mix('#a87643', '#8a5d33', grain) }
for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
	const corner = Math.min(x, W - 1 - x) + Math.min(y, H - 1 - y) < 3, edge = Math.min(x, y, W - 1 - x, H - 1 - y)
	if (!corner) sheet.set(x, y, edge === 0 ? '#3a2413' : edge < 4 ? (x < 4 || y < 4 ? mix('#c79058', '#a87643', noise(x, y) * 0.6) : mix('#6f4726', '#5a3b21', noise(x, y) * 0.6)) : edge === 4 ? '#5a3b21' : plank(x, y))
}
for (const [x, y] of [[8, 8], [W - 10, 8], [8, H - 10], [W - 10, H - 10]]) { rect(x, y, 2, 2, '#d8d4c8'); sheet.set(x + 1, y + 1, '#8f8b80') }
// --- La receta, un papel clavado, 124x178 en 10,11.
rect(13, 14, 124, 178, (x, y) => mix('#5a3b21', '#4a2f19', noise(x, y) * 0.4))
rect(10, 11, 124, 178, (x, y) => { const e = Math.min(x - 10, 133 - x, y - 11, 188 - y); return e === 0 ? rgb('#c0a06a') : mix('#f7edd2', '#e3cf9f', (e < 5 ? (5 - e) * 0.09 : 0) + noise(x >> 1, y >> 1) * 0.12) })
rect(16, 36, 112, 1, '#c9b286')
// --- La balda de los ingredientes, 172x46 en 140,10.
rect(140, 10, 172, 46, (x, y) => mix('#5f3f23', '#4b301a', noise(x >> 3, y) * 0.7 + (y < 14 ? 0.3 : 0)))
rect(139, 46, 174, 5, (x, y) => y === 46 ? rgb('#d19a60') : y === 50 ? rgb('#5a3b21') : mix('#b9854f', '#a07040', noise(x >> 3, y)))
for (let i = 1; i < 6; i++) rect(140 + i * 28 + 2, 10, 1, 36, '#3d2613')
// --- El cuenco, elipse de 65x37 en 226,102: sombra, borde esmaltado y fondo.
const oval = (cx, cy, rx, ry, color) => { for (let y = -ry; y <= ry; y++) for (let x = -rx; x <= rx; x++) if ((x / rx) ** 2 + (y / ry) ** 2 <= 1) sheet.set(cx + x, cy + y, color(x / rx, y / ry)) }
oval(228, 108, 67, 38, (x, y) => mix('#6f4726', '#4b301a', 0.7 + noise(x * 60, y * 60) * 0.2))
oval(226, 102, 66, 38, (x, y) => y > 0.72 ? mix('#a5563c', '#8a4530', noise(x * 50, y * 30)) : mix('#d98a66', '#c4694a', 0.5 + y * 0.6))
oval(226, 101, 62, 34, () => rgb('#8a4530'))
oval(226, 102, 60, 32, (x, y) => mix('#5a2c1e', '#7d3f2b', Math.max(0, 0.45 + y * 0.6)))
// --- La pizarra de abajo, 172x44 en 140,146.
rect(140, 146, 172, 44, '#3a2413'); rect(142, 148, 168, 40, (x, y) => mix('#33403a', '#2a352f', noise(x >> 1, y >> 1)))
// --- Suelto: brillo del estante, 24x34 en 330,0; paleta, 26x26 en 330,40.
rect(330, 0, 26, 34, (x, y) => { const e = Math.min(x - 330, 355 - x, y, 33 - y); return e < 1 ? [251, 226, 138, 255] : [251, 226, 138, e < 3 ? 110 : 45] })
const trowel = ['.....................hh...', '....................hbbh..', '...................hbbbk..', '..................hbbbk...', '.................hbbbk....', '................hbbbk.....', '...............hbbbk......', '...............sbbk.......', '..............swsk........', '.............swsk.........', '............swsk..........', '..........lwwsk...........', '........llwwssdk..........', '.......lwwwsssdk..........', '......lwwwwsssdk..........', '.....lwwwwssssdk..........', '....lwwwwssssdk...........', '....lwwwssssddk...........', '...lwwwssssddk............', '...lwwssssddk.............', '..lwwssssddk..............', '..lwsssdddk...............', '..lssdddkk................', '..kddkkk..................', '..kkk.....................']
trowel.forEach((row, j) => [...row].forEach((ch, i) => { const c = { h: '#d19a60', b: '#a5683a', k: '#4a3a30', s: '#aab4b8', w: '#dfe6e8', l: '#f7fbfc', d: '#7d888d' }[ch]; if (c) sheet.set(330 + i, 40 + j, c) }))
export const pottingArt = sheet

// --- Lo que se ve en la maceta.
const speck = (colors, seed) => { const image = new Image(16, 16); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) image.set(x, y, colors[Math.floor(noise((x >> 1) + seed, y * 1.7 + (x >> 1) * 0.3 + seed) * colors.length)]); return image }
export const fills = {
	soil: speck(['#4a3324', '#523828', '#422d20', '#5a3f2d', '#e2ddd0'].flatMap((c, i) => Array(i === 4 ? 1 : 4).fill(c)), 3),
	bark: speck(['#8a5a36', '#74492b', '#a06f45', '#5f3a22', '#2f2b2c'].flatMap((c, i) => Array(i === 4 ? 2 : 4).fill(c)), 11),
	moss: speck(['#8fa048', '#a5b25a', '#7a8a3c', '#b9c070', '#ddd8b8'].flatMap((c, i) => Array(i === 4 ? 1 : 4).fill(c)), 23),
	grit: speck(['#d9c68e', '#c4b07c', '#edeae0', '#a99a72', '#6b5138'].flatMap((c, i) => Array(i === 4 ? 2 : 4).fill(c)), 37),
}
/** El fondo oscuro de una maceta vacia, mas claro hacia abajo. */
export const hollow = new Image(16, 16)
for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) hollow.set(x, y, mix('#1f1511', '#45302a', Math.max(0, (y - 6) / 12) + (x > 11 ? 0.15 : 0)))

// --- Objetos.
const draw = (rows, colors) => { const i = new Image(16, 16); rows.forEach((row, y) => [...row].forEach((ch, x) => colors[ch] && i.set(x, y, colors[ch]))); return i }
export const items = {
	bark: draw(['', '', '......kk', '.....kobk..kk', '....kobbk.kobk', '....kbbdk.kbdk', '...kobdk...kk', '...kbdk.kkk', '....kk.kobbk', '..kk..kobbdk', '.kobk.kbbdk', '.kbbdk.kkk.kk', '.kbdk.....kobk', '..kk......kbdk', '...........kk'], { k: '#3a2413', o: '#b98052', b: '#8a5a36', d: '#643f25' }),
	perlite: draw(['', '', '', '.......kk', '......kwwk', '..kk..kwsk..kk', '.kwwk..kk..kwwk', '.kwsk.....kwwsk', '..kk..kkk..kssk', '.....kwwwk..kk', '..kk.kwwsk', '.kwwk.kssk.kk', '.kwssk.kk.kwwk', '..kkk.....kwsk', '...........kk'], { k: '#a8a498', w: '#fffdf5', s: '#dedacb' }),
	substrate_bag: draw(['', '', '', '', '...kkkkkkkkk', '..kttttttttk', '..kmbbbbbbbdk', '...kmbbbbbdk', '..kmbbbbbbbdk', '..kmbbbbbbbdk', '.kmbbbbbbbbddk', '.kmbbbbbbbbddk', '.kmbbbbbbbbddk', '.kmbbbbbbbdddk', '..kddddddddk', '...kkkkkkkkk'], { k: '#5a4028', t: '#e8d2a0', m: '#e0c48c', b: '#c9a868', d: '#a5854c' }),
	// Blanco: lo tine el color de la mezcla.
	substrate_fill: draw(['', '', '....www', '...wgwwgww', '..wwgwwwgww', '..wgwwgwwwg', '', '', '....wwwwww', '....wgwwgw', '....wwwgww', '....gwwwwg'], { w: '#ffffff', g: '#c4c4c4' }),
	roots: draw(['', '', '', '', '', '', '', '', '', '....sddsdds', '...sdmddmdds', '...dmddsdmdd', '....ddmddsd', '....s.dsd.s', '...s..s.s..s', '......s'], { s: '#e8dcc0', d: '#523828', m: '#6b4a35' }),
}
/** El bloque: mesa con balda y trasera, y encima un cuenco, una maceta y un saco. Mira al norte. */
const cube = (from, to, tex, top = tex) => ({ from, to, faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, { texture: f === 'up' ? top : tex }])) })
const single = { parent: 'minecraft:block/block', textures: { wood: 'minecraft:block/spruce_planks', light: 'minecraft:block/oak_planks', leg: 'minecraft:block/stripped_spruce_log', clay: 'minecraft:block/terracotta', dirt: 'minecraft:block/rooted_dirt', moss: 'minecraft:block/moss_block', bark: 'araceae:block/pot/fill_bark', particle: '#wood' }, elements: [
	cube([0, 11, 0], [16, 14, 16], '#light'), ...[[1, 1], [13, 1], [1, 13], [13, 13]].map(([x, z]) => cube([x, 0, z], [x + 2, 11, z + 2], '#leg')), cube([1, 3, 1], [15, 4, 15], '#wood'),
	cube([0, 14, 14], [16, 20, 16], '#wood'), cube([1, 18, 11], [15, 19, 14], '#light'),
	cube([3, 14, 3], [10, 16, 9], '#clay', '#bark'), cube([11.5, 14, 6], [14.5, 17, 9], '#clay', '#dirt'), cube([2, 19, 11.5], [4, 21, 13.5], '#clay', '#moss'), cube([6, 19, 11.5], [8, 21, 13.5], '#clay', '#dirt'), cube([10, 19, 11.5], [12, 21, 13.5], '#clay', '#bark'),
	cube([3, 4, 4], [8, 9, 11], '#dirt'), cube([9, 4, 5], [13, 8, 10], '#moss'),
] }
// La mesa de dos bloques. Mirando al norte, la mitad izquierda es la del este (x mayor).
const pot = (x, y, z, size, top) => cube([x, y, z], [x + size, y + size, z + size], '#clay', top)
const frame = leg => [cube([0, 11, 0], [16, 14, 16], '#light'), cube([leg, 0, 1], [leg + 2, 11, 3], '#leg'), cube([leg, 0, 13], [leg + 2, 11, 15], '#leg'), cube([leg === 1 ? 1 : 0, 3, 1], [leg === 1 ? 16 : 15, 4, 15], '#wood'), cube([0, 14, 14], [16, 22, 16], '#wood'), cube([leg === 1 ? 1 : 0, 18, 11], [leg === 1 ? 16 : 15, 19, 14], '#light')]
const left = [...frame(13), pot(11, 14, 4, 4, '#dirt'), pot(6, 14, 6, 3, '#moss'), pot(1, 14, 3, 3, '#bark'), pot(11.5, 19, 11.5, 2, '#moss'), pot(7.5, 19, 11.5, 2, '#bark'), pot(3, 19, 11.5, 2, '#dirt'), cube([8, 4, 4], [13, 9, 11], '#dirt'), cube([2, 4, 5], [6, 8, 10], '#moss')]
// El cuenco, con su borde, y la paleta al lado.
const right = [...frame(1), cube([5, 14, 3], [13, 15, 10], '#clay'), cube([4, 15, 2], [14, 17, 3], '#clay'), cube([4, 15, 10], [14, 17, 11], '#clay'), cube([4, 15, 3], [5, 17, 10], '#clay'), cube([13, 15, 3], [14, 17, 10], '#clay'), cube([5, 15, 3], [13, 16, 10], '#bark'),
	cube([1, 14, 3], [3, 14.5, 6], '#metal'), cube([1.5, 14, 6], [2.5, 15, 10], '#leg'), pot(12, 19, 11.5, 2, '#bark'), pot(7.5, 19, 11.5, 2, '#moss'), pot(3, 19, 11.5, 2, '#dirt'), cube([3, 4, 3], [10, 8, 12], '#bark')]
const textures = { ...single.textures, metal: 'minecraft:block/iron_block' }, slid = by => ({ from, to, faces }) => ({ from: [from[0] + by, from[1], from[2]], to: [to[0] + by, to[1], to[2]], faces: Object.fromEntries(Object.entries(faces).map(([f, face]) => [f, { uv: face.uv ?? flat(f, from, to), ...face }])) })
/** El trozo de textura que toma el juego por su cuenta, escrito, para que al correr la pieza no cambie. */
const flat = (f, [x0, y0, z0], [x1, y1, z1]) => ({ up: [x0, z0, x1, z1], down: [x0, 16 - z1, x1, 16 - z0], north: [16 - x1, 16 - y1, 16 - x0, 16 - y0], south: [x0, 16 - y1, x1, 16 - y0], west: [z0, 16 - y1, z1, 16 - y0], east: [16 - z1, 16 - y1, 16 - z0, 16 - y0] })[f].map(v => Math.max(0, Math.min(16, v)))
const lifted = ({ from, to, faces }) => from[1] < 16 && to[1] <= 16 ? { from, to, faces } : { from, to, faces: Object.fromEntries(Object.entries(faces).map(([f, face]) => [f, f === 'up' || f === 'down' ? face : { uv: flat(f, [from[0], from[1] % 16, from[2]], [to[0], from[1] % 16 + to[1] - from[1], to[2]]).map((v, i) => v), ...face }])) }
const half = elements => ({ parent: 'minecraft:block/block', textures, elements: elements.map(lifted) })
export const tables = { single, left: half(left), right: half(right), whole: half([...left.map(lifted).map(slid(8)), ...right.map(lifted).map(slid(-8))]) }

export const texts = {
	'block.araceae.potting_table': ['Potting Table', 'Mesa de sustratos'], 'item.araceae.bark': ['Bark Chips', 'Corteza'], 'item.araceae.perlite': ['Perlite', 'Perlita'], 'item.araceae.substrate': ['Substrate', 'Sustrato'],
	'item.araceae.planted': ['Plant', 'Planta'], 'item.araceae.planted.pot': ['%s in its pot', '%s en su maceta'], 'item.araceae.planted.roots': ['%s with its roots', '%s con sus raíces'],
	'mix.araceae.house': ['Houseplant Mix', 'Sustrato universal'], 'mix.araceae.aroid': ['Aroid Mix', 'Sustrato de aráceas'], 'mix.araceae.orchid': ['Orchid Mix', 'Sustrato de orquídeas'], 'mix.araceae.damp_orchid': ['Mossy Orchid Mix', 'Orquídeas, con musgo'],
	'mix.araceae.moist': ['Fern Mix', 'Sustrato de helechos'], 'mix.araceae.gritty': ['Succulent Mix', 'Sustrato de suculentas'], 'mix.araceae.rooting': ['Rooting Mix', 'Sustrato de enraizar'], 'mix.araceae.own': ['Your Own Mix', 'Mezcla propia'], 'mix.araceae.plain': ['Plain Dirt', 'Tierra sola'],
	'mix.araceae.of.soil': ['soil', 'tierra'], 'mix.araceae.of.bark': ['bark', 'corteza'], 'mix.araceae.of.moss': ['moss', 'musgo'], 'mix.araceae.of.perlite': ['perlite', 'perlita'], 'mix.araceae.of.charcoal': ['charcoal', 'carbón vegetal'], 'mix.araceae.of.sand': ['sand', 'arena'],
	'mix.araceae.about.house': ['Soil, made lighter.', 'Tierra aligerada.'], 'mix.araceae.about.aroid': ['Chunky and airy.', 'Gruesa y con aire.'], 'mix.araceae.about.orchid': ['All bark, no soil.', 'Corteza, sin tierra.'], 'mix.araceae.about.damp_orchid': ['Dries out slower.', 'Tarda más en secarse.'],
	'mix.araceae.about.moist': ['Always a bit moist.', 'Siempre algo húmedo.'], 'mix.araceae.about.gritty': ['Dries out fast.', 'Se seca enseguida.'], 'mix.araceae.about.rooting': ['For any cutting.', 'Para los esquejes.'],
	'gui.araceae.potting.scoops': ['%s of %s', '%s de %s'], 'gui.araceae.potting.numbers': ['Water %s, air %s', 'Agua %s, aire %s'],
	'gui.araceae.potting.water': ['Holds water', 'Retiene agua'], 'gui.araceae.potting.air': ['Air', 'Aire'], 'gui.araceae.potting.lasts': ['Lasts %s days', 'Dura %s días'], 'gui.araceae.potting.lasts.always': ['Hardly packs down', 'No se apelmaza'],
	'gui.araceae.potting.for': ['For', 'Para'], 'gui.araceae.potting.for.cuttings': ['cuttings of any plant', 'esquejes de cualquier planta'],
	'gui.araceae.potting.add': ['Add %s more scoops', 'Faltan %s paladas'], 'gui.araceae.potting.add.one': ['Add one more scoop', 'Falta una palada'], 'gui.araceae.potting.stir': ['Hold and stir in circles', 'Mantén y remueve en círculos'], 'gui.araceae.potting.done': ['%s bags for you', '%s sacos para ti'],
	'gui.araceae.potting.empty': ['Click the bowl to empty it', 'Pulsa el cuenco para vaciarlo'], 'gui.araceae.potting.suits': ['Good for: %s', 'Para: %s'], 'gui.araceae.potting.suits.none': ['No plant likes this one', 'A ninguna planta le gusta'],
	'gui.araceae.potting.suit.house': ['houseplants', 'las de casa'], 'gui.araceae.potting.suit.aroid': ['aroids', 'aráceas'], 'gui.araceae.potting.suit.orchid': ['orchids', 'orquídeas'], 'gui.araceae.potting.suit.damp_orchid': ['mossy orchids', 'orquídeas con musgo'],
	'gui.araceae.potting.suit.moist': ['ferns', 'helechos'], 'gui.araceae.potting.suit.gritty': ['succulents', 'suculentas'], 'gui.araceae.potting.suit.rooting': ['cuttings', 'esquejes'],
	'gui.araceae.potting.how.soil': ['Dirt', 'Tierra'], 'gui.araceae.potting.how.bark': ['Craft it from any log', 'Se saca de cualquier tronco'], 'gui.araceae.potting.how.moss': ['Moss, moss carpet or vines', 'Musgo, alfombra de musgo o enredaderas'],
	'gui.araceae.potting.how.perlite': ['Smelt gravel', 'Funde grava'], 'gui.araceae.potting.how.charcoal': ['Smelt a log', 'Funde un tronco'], 'gui.araceae.potting.how.sand': ['Any sand', 'Cualquier arena'],
	'message.araceae.needs_substrate': ['Fill the pot first: use substrate on it', 'Primero llena la maceta: usa sustrato en ella'], 'message.araceae.renewed': ['Fresh substrate for the plant', 'Sustrato nuevo para la planta'], 'message.araceae.no_room': ['There is no room for it here', 'Aquí no cabe'],
	'message.araceae.needs_soil': ['Its roots need soil or a pot with substrate', 'Sus raíces piden tierra o una maceta con sustrato'], 'message.araceae.needs_support': ['It needs a pole or a wall %s blocks tall', 'Necesita un tutor o una pared de %s bloques'],
	'message.araceae.wild_stays': ['It is wild: take a cutting with shears', 'Es silvestre: saca un esqueje con tijeras'], 'message.araceae.how_to_repot': ['Lift the plant with a shovel, then put it in the new pot', 'Saca la planta con una pala y ponla en la maceta nueva'],
	'message.araceae.health.soil_dry': ['the substrate dries too fast: use one that holds water', 'el sustrato se seca muy rápido: usa uno que retenga agua'], 'message.araceae.health.soil_wet': ['the substrate holds too much water: use an airier one', 'el sustrato retiene demasiada agua: usa uno más suelto'],
	'message.araceae.health.soil_packed': ['its roots have no air: change the substrate', 'las raíces no tienen aire: cambia el sustrato'],
	'gui.araceae.book.needs.soil': ['%s', '%s'], 'gui.araceae.book.needs.soil.ground': ['In the ground', 'En el suelo'],
}
