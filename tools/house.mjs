// Casa grande llena de plantas.  Uso: node tools/house.mjs <carpeta> <repo> [desplazamiento x].  Mirando a +z (sur), +x queda a la izquierda.
import { mkdirSync, writeFileSync, readFileSync } from 'node:fs'
const [out, repo, ox = '0'] = process.argv.slice(2), OX = +ox, G = -61, U = G + 6, T = G + 12
const src = readFileSync(repo + '/src/main/java/es/hinata/araceae/plant/Variety.java', 'utf8')
const min = Object.fromEntries([...src.matchAll(/([A-Z]+)\((\d+), \d, (?:true|false)\)/g)].map(m => [m[1], +m[2]])), kind = {}
for (const [, id, args] of src.matchAll(/^\t([A-Z][A-Z_]+)\(([^)]*)\)[,;]$/gm)) { const a = args.split(',').map(s => s.trim()); kind[id] = a[0].startsWith('Group') ? { light: min[a[0].slice(6)], habit: a[1].slice(6), tall: a[5] === 'true' } : { ...kind[a[0]], light: kind[a[0]].light + 1 } }
const world = new Map(), soft = [], plants = [], used = new Set()
const key = (x, y, z) => x + ',' + y + ',' + z
const set = (x, y, z, b) => { if (world.has(key(x, y, z))) world.delete(key(x, y, z)); world.set(key(x, y, z), b) }
const box = (x0, y0, z0, x1, y1, z1, b) => { for (let y = y0; y <= y1; y++) for (let z = z0; z <= z1; z++) for (let x = x0; x <= x1; x++) set(x, y, z, typeof b === 'function' ? b(x, y, z) : b) }
const late = (x, y, z, b) => soft.push([x, y, z, b])
// --- Que planta va en cada sitio: dando la vuelta a cada lista salen todas.
const ids = Object.keys(kind), climbs = id => /CLIMBER|SHINGLE/.test(kind[id].habit)
const TRAIL = ['EPIPREMNUM_AUREUM', 'TRADESCANTIA_ZEBRINA', 'HOYA_CARNOSA', 'HEDERA_HELIX', 'PHILODENDRON_BRASIL', 'CHLOROPHYTUM_COMOSUM', 'NEPHROLEPIS_EXALTATA', 'EPIPREMNUM_NEON', 'PHILODENDRON_HEDERACEUM', 'SCINDAPSUS_PICTUS', 'EPIPREMNUM_MARBLE_QUEEN', 'PLATYCERIUM_BIFURCATUM', 'SYNGONIUM_PODOPHYLLUM', 'ASPARAGUS_SETACEUS']
const SHADE = ['ZAMIOCULCAS_ZAMIIFOLIA', 'DRACAENA_TRIFASCIATA', 'SPATHIPHYLLUM_WALLISII', 'AGLAONEMA_COMMUTATUM', 'DRACAENA_LAURENTII', 'ASPLENIUM_NIDUS']
const lists = { trail: TRAIL, shade: SHADE, climb: ids.filter(id => climbs(id) && !TRAIL.includes(id)), tall: ids.filter(id => !climbs(id) && kind[id].tall), small: ids.filter(id => !climbs(id) && !kind[id].tall && !TRAIL.includes(id) && !SHADE.includes(id)), cutting: ids.filter(climbs) }
// Salteadas, para que no caigan juntas las parecidas.
for (const k of ['small', 'climb', 'tall']) { const l = lists[k], s = [5, 7, 11, 13].find(n => l.length % n); lists[k] = l.map((_, i) => l[i * s % l.length]) }
const turn = {}, next = k => lists[k][(turn[k] = (turn[k] ?? -1) + 1) % lists[k].length]
const POTS = ['terracotta', 'white', 'face', 'light_blue', 'basket', 'pink', 'tile', 'green', 'yellow', 'leaf', 'cyan', 'terracotta', 'lime', 'magenta', 'orange', 'basket', 'purple', 'gray', 'face', 'blue', 'white', 'red', 'tile', 'light_gray', 'brown', 'leaf', 'black'].map(p => p + '_pot')
let np = 0
function plant(x, y, z, id, age = 3, more = '') {
	const unstable = /ALBO|AUREA|PINK_PRINCESS/.test(id)
	used.add(id); plants.push([x, y, z, `araceae:${id.toLowerCase()}[age=${age}${unstable ? ',variegation=' + (plants.length % 3 ? 1 : 0) : ''}${more}]`, kind[id].light])
}
const pot = (x, y, z, k = 'small', p, age = 3) => { set(x, y, z, 'araceae:' + (p ?? POTS[np++ % POTS.length])); plant(x, y + 1, z, kind[k] ? k : next(k), age) }
const big = (x, y, z, k = 'tall', bloom) => { set(x, y, z, 'araceae:' + (np++ % 2 ? 'planter' : 'stand_pot')); const id = kind[k] ? k : next(k); plant(x, y + 1, z, id, 3, id === 'STRELITZIA_REGINAE' || bloom ? ',bloom=flower' : '') }
/** Trepadora pegada a una pared maciza. */
const climber = (x, y, z, side, tall = 3, id = next('climb')) => { set(x, y, z, 'araceae:planter'); for (let i = 1; i <= tall; i++) plant(x, y + i, z, id, i === tall && tall > 2 ? 2 : 3, ',support=' + side) }
/** Trepadora con tutor, en dos macetas grandes juntas. */
const pole = (x, y, z, dx, dz, side, tall = 3) => { set(x, y, z, 'araceae:planter'); set(x + dx, y, z + dz, 'araceae:planter'); const id = next('climb'); for (let i = 1; i <= tall; i++) { late(x + dx, y + i, z + dz, 'araceae:moss_pole'); plant(x, y + i, z, id, 3, ',support=' + side) } }
const lamp = (x, y, z) => late(x, y, z, 'lantern')
const hanging = (x, top, z, links) => { for (let i = 0; i < links; i++) set(x, top - i, z, 'iron_chain[axis=y]'); late(x, top - links, z, 'lantern[hanging=true]') }
/** Balda: 'L' farolito, 'C' vela, 'B' libros, '.' nada, 's' 't' 'd' planta pequena, colgante o de sombra. */
function shelf(x, y, z, dx, dz, items, wood = 'spruce') {
	;[...items].forEach((c, i) => {
		const X = x + dx * i, Z = z + dz * i
		if (c === ' ') return
		if (wood) set(X, y, Z, wood + '_slab[type=top]')
		if (c === 'L') lamp(X, y + 1, Z); else if (c === 'C') late(X, y + 1, Z, 'candle[candles=3,lit=true]'); else if (c === 'B') set(X, y + 1, Z, 'bookshelf'); else if (c === 'V') late(X, y + 1, Z, 'decorated_pot')
		else if (c !== '.') pot(X, y + 1, Z, { s: 'small', t: 'trail', d: 'shade' }[c])
	})
}
/** Balda colgada del techo con cadenas en las puntas. */
function swing(x, y, z, dx, dz, n, top, k = 'trail') {
	for (let i = 0; i < n; i++) {
		const X = x + dx * i, Z = z + dz * i, end = i === 0 || i === n - 1
		set(X, y, Z, 'dark_oak_slab[type=top]')
		if (end) for (let h = y + 1; h <= top; h++) set(X, h, Z, 'iron_chain[axis=y]'); else pot(X, y + 1, Z, k, i % 2 ? 'basket_pot' : undefined)
		if (end) late(X, y - 1, Z, 'lantern[hanging=true]')
	}
}
const rug = (x0, y, z0, x1, z1, a, b) => { for (let x = x0; x <= x1; x++) for (let z = z0; z <= z1; z++) late(x, y, z, (x === x0 || x === x1 || z === z0 || z === z1 ? a : b) + '_carpet') }

// --- Terreno
box(-26, G, -16, 26, G, 30, (x, y, z) => Math.abs(x) <= 1 && z < 0 ? 'stone_bricks' : 'grass_block')
// --- Casco: suelo, paredes, forjado y techo
const WALL = 'calcite', LOG = 'dark_oak_log', BEAM = 'stripped_dark_oak_log'
box(-14, G, 0, 14, G, 20, 'oak_planks'); box(-14, U, 0, 14, U, 20, 'spruce_planks'); box(-15, T, -1, 15, T, 21, 'dark_oak_planks')
for (const [y0, y1] of [[G + 1, G + 5], [U + 1, U + 5]]) {
	for (const z of [0, 20]) box(-14, y0, z, 14, y1, z, WALL)
	for (const x of [-14, 14]) box(x, y0, 0, x, y1, 20, WALL)
	for (const x of [-4, 4]) box(x, y0, 1, x, y1, 19, WALL)
}
for (const x of [-14, -4, 4, 14]) for (const z of [0, 20]) box(x, G + 1, z, x, T - 1, z, LOG)
const glass = (x0, y0, z0, x1, y1, z1) => box(x0, y0, z0, x1, y1, z1, 'glass')
for (const y of [G, U]) { // ventanas
	for (const s of [1, -1]) { const a = s > 0 ? 6 : -12; glass(a, y + 2, 0, a + 6, y + 4, 0); glass(14 * s, y + 2, 2, 14 * s, y + 4, 4); glass(14 * s, y + 2, 8, 14 * s, y + 4, 10) }
	glass(-14, y + 2, 13, -14, y + 4, 17); glass(-11, y + 2, 20, -7, y + 4, 20); glass(-2, y + 2, 20, 2, y + 4, 20)
}
glass(-2, U + 2, 0, 2, U + 4, 0); glass(-2, G + 2, 0, -2, G + 3, 0); glass(2, G + 2, 0, 2, G + 3, 0)
// Invernadero de dos alturas
for (const z of [13, 16, 19]) for (let x = 5; x <= 13; x++) set(x, T, z, BEAM + '[axis=x]')
glass(5, T, 14, 13, T, 15); glass(5, T, 17, 13, T, 18)
glass(14, G + 1, 13, 14, T - 1, 19); glass(5, G + 1, 20, 13, T - 1, 20)
for (const x of [8, 11]) box(x, G + 1, 20, x, T - 1, 20, LOG); box(14, G + 1, 16, 14, T - 1, 16, LOG); box(14, G + 1, 12, 14, T - 1, 12, LOG)
box(5, U, 13, 14, U, 20, (x, y, z) => x <= 6 && z < 20 ? 'spruce_planks' : x === 14 || z === 20 ? BEAM + (x === 14 ? '[axis=z]' : '[axis=x]') : 'air')
box(5, G, 13, 13, G, 19, (x, y, z) => (x * 7 + z * 3) % 5 ? 'stone_bricks' : 'mossy_stone_bricks')
// Tabiques
box(5, G + 1, 12, 13, G + 5, 12, (x, y) => y > G + 4 ? WALL : 'glass'); box(8, G + 1, 12, 10, G + 3, 12, 'air')
box(-13, G + 1, 9, -5, G + 5, 9, WALL); box(-11, G + 1, 9, -7, G + 3, 9, 'air')
box(5, U + 1, 12, 13, U + 5, 12, WALL); glass(7, U + 2, 12, 12, U + 4, 12)
box(-13, U + 1, 9, -5, U + 5, 9, WALL); box(-13, U + 1, 15, -5, U + 5, 15, WALL)
const arch = (x, y, z0, z1) => { box(x, y + 1, z0, x, y + 3, z1, 'air'); box(x, y + 4, z0 - 1, x, y + 4, z1 + 1, BEAM + '[axis=z]') }
arch(4, G, 4, 7); arch(4, G, 16, 17); arch(-4, G, 4, 6); arch(-4, G, 14, 16); arch(4, U, 5, 6); arch(4, U, 16, 17); arch(-4, U, 5, 6); arch(-4, U, 12, 12); arch(-4, U, 17, 18)
// Vigas vistas
for (const z of [4, 8]) for (const [a, b] of [[5, 13], [-13, -5]]) { box(a, U - 1, z, b, U - 1, z, BEAM + '[axis=x]'); if (z < 8 || a > 0) box(a, T - 1, z, b, T - 1, z, BEAM + '[axis=x]') }
box(-13, U - 1, 15, -5, U - 1, 15, BEAM + '[axis=x]')
// Escalera, hueco y claraboya
box(-1, U, 9, 1, U, 15, 'air'); box(-1, G + 1, 11, 1, G + 5, 15, (x, y, z) => y < G + z - 9 ? 'spruce_planks' : 'air')
for (let k = 1; k <= 6; k++) box(-1, G + k, 9 + k, 1, G + k, 9 + k, 'spruce_stairs[facing=south]')
for (let z = 9; z <= 15; z++) for (const x of [-2, 2]) set(x, U + 1, z, 'dark_oak_fence'); for (const x of [-1, 0, 1]) set(x, U + 1, 8, 'dark_oak_fence'); for (const x of [-2, 2]) set(x, U + 1, 8, 'dark_oak_fence')
glass(-1, T, 4, 1, T, 15)
for (let z = 13; z <= 19; z++) set(7, U, z, 'spruce_slab[type=top]'), set(7, U + 1, z, 'dark_oak_fence')

// --- Entrada
world.delete(key(0, G + 1, 0)); world.delete(key(0, G + 2, 0)); late(0, G + 1, 0, 'dark_oak_door[half=lower,facing=south]'); late(0, G + 2, 0, 'dark_oak_door[half=upper,facing=south]')
for (const x of [-3, 3]) { big(x, G + 1, -2, 'STRELITZIA_REGINAE'); set(x * 2, G + 1, -2, 'dark_oak_fence'); lamp(x * 2, G + 2, -2) }
rug(-1, G + 1, 1, 1, 8, 'green', 'moss')
big(3, G + 1, 1); climber(-3, G + 1, 1, 'west'); shelf(3, G, 9, 0, 1, 'LsdsL'); shelf(-3, G + 1, 8, 0, 1, 'sLtBs'); shelf(3, G + 3, 10, 0, 1, 'tst'); lamp(-3, G + 1, 7)
hanging(0, U - 1, 4, 1); hanging(-3, U - 1, 3, 2)
// Detras de la escalera, el rincon oscuro: plantas de sombra con farolitos
big(3, G + 1, 19, 'shade'); big(-3, G + 1, 19, 'shade'); shelf(-1, G + 1, 17, 1, 0, 'dLd'); hanging(0, U - 1, 18, 1); hanging(3, U - 1, 18, 2); pot(2, G + 1, 19, 'shade'); lamp(-2, G + 1, 19)

// --- Salon
box(13, G + 1, 5, 13, U - 1, 7, 'bricks'); set(13, G + 1, 6, 'campfire[facing=west]'); set(13, G + 2, 6, 'air')
for (const z of [5, 6, 7]) set(12, G + 3, z, 'dark_oak_slab[type=top]'); pot(12, G + 4, 5, 'PHALAENOPSIS_AMABILIS', 'white_pot'); lamp(12, G + 4, 6); pot(12, G + 4, 7, 'trail', 'tile_pot'); box(12, G, 5, 12, G, 7, 'stone_bricks')
rug(8, G + 1, 4, 11, 8, 'brown', 'white')
const seat = (x, y, z, f, wood = 'birch') => set(x, y, z, `${wood}_stairs[facing=${f}]`)
for (const z of [4, 5, 6, 7, 8]) seat(7, G + 1, z, 'west'); for (const x of [9, 10]) { seat(x, G + 1, 3, 'north'); seat(x, G + 1, 9, 'south') }
for (const z of [5, 6, 7]) set(9, G + 1, z, 'spruce_slab[type=top]'); pot(9, G + 2, 5, 'ECHEVERIA_ELEGANS', 'pink_pot'); late(9, G + 2, 6, 'candle[candles=3,lit=true]'); pot(9, G + 2, 7, 'PILEA_PEPEROMIOIDES', 'face_pot')
shelf(6, G + 1, 1, 1, 0, 'sLs.sLs'); swing(7, G + 3, 2, 1, 0, 5, U - 1)
climber(13, G + 1, 1, 'east', 4, 'MONSTERA_DELICIOSA'); big(5, G + 1, 1, 'FICUS_LYRATA'); big(5, G + 1, 11, 'HOWEA_FORSTERIANA'); big(13, G + 1, 11); climber(13, G + 1, 9, 'east', 2); big(12, G + 1, 11, 'small')
shelf(13, G + 1, 2, 0, 1, 'BLs'); shelf(5, G + 3, 9, 0, 1, 'tL'); set(5, G + 1, 9, 'jukebox'); set(5, G + 1, 10, 'bookshelf'); set(5, G + 1, 8, 'bookshelf'); lamp(5, G + 2, 8)
hanging(9, U - 1, 6, 1); hanging(6, U - 1, 10, 2); hanging(12, U - 1, 10, 2)

// --- Invernadero
box(9, G, 15, 11, G, 17, 'water'); box(9, G - 1, 15, 11, G - 1, 17, 'sea_lantern'); late(10, G + 1, 16, 'lily_pad'); late(9, G + 1, 17, 'lily_pad')
for (const [x, z] of [[8, 14], [12, 14], [8, 18], [12, 18]]) pot(x, G + 1, z, ['NEPHROLEPIS_EXALTATA', 'ADIANTUM_RADDIANUM', 'CALADIUM_BICOLOR', 'ALOCASIA_REGINULA'][(x + z) % 4 + (z > 15 ? 1 : 0)] ?? 'small')
for (const [x, z] of [[13, 13], [13, 15], [13, 17], [13, 19], [11, 19], [9, 19], [7, 19], [5, 19]]) big(x, G + 1, z)
for (const [x, z] of [[13, 14], [13, 16], [13, 18], [12, 19], [10, 19], [8, 19], [6, 19]]) pot(x, G + 1, z)
climber(5, G + 1, 14, 'west', 4); climber(5, G + 1, 18, 'west', 3); pole(7, G + 1, 13, -1, 0, 'west', 4); pole(11, G + 1, 13, 1, 0, 'east', 4)
lamp(5, G + 1, 13); hanging(10, T - 1, 16, 4); for (const [x, z] of [[8, 13], [12, 13], [9, 19], [12, 19]]) hanging(x, T - 1, z, 5)
swing(9, U + 1, 14, 1, 0, 4, T - 1); swing(9, U + 2, 18, 1, 0, 4, T - 1); swing(13, U, 14, 0, 1, 4, T - 1)
big(5, U + 1, 13); big(5, U + 1, 19); pot(6, U + 1, 19); climber(5, U + 1, 14, 'west', 3); shelf(5, U + 1, 15, 0, 1, 'L'); pot(6, U + 1, 13, 'trail')

// --- Cocina
box(-13, G, 1, -5, G, 8, (x, y, z) => (x + z) % 2 ? 'smooth_quartz' : 'light_gray_concrete')
const counter = ['barrel[facing=south]', 'smoker[facing=south,lit=true]', 'barrel[facing=south]', 'water_cauldron[level=3]', 'barrel[facing=south]', 'crafting_table', 'barrel[facing=south]']
counter.forEach((b, i) => set(-12 + i, G + 1, 1, b)); set(-13, G + 1, 1, 'smooth_quartz')
pot(-12, G + 2, 1, 'small', 'green_pot'); pot(-10, G + 2, 1, 'small', 'terracotta_pot'); pot(-8, G + 2, 1, 'small', 'yellow_pot'); lamp(-6, G + 2, 1); lamp(-13, G + 2, 1)
for (let z = 2; z <= 7; z++) set(-13, G + 1, z, z % 2 ? 'smooth_quartz' : 'barrel[facing=east]'); pot(-13, G + 2, 3); pot(-13, G + 2, 5, 'ALOE_VERA', 'terracotta_pot'); lamp(-13, G + 2, 7); late(-13, G + 2, 4, 'cake')
for (let x = -10; x <= -7; x++) set(x, G + 1, 5, 'dark_oak_planks'); pot(-10, G + 2, 5, 'small', 'light_blue_pot'); lamp(-9, G + 2, 5); pot(-7, G + 2, 5, 'trail', 'white_pot')
for (const x of [-10, -8]) seat(x, G + 1, 6, 'south', 'spruce')
swing(-11, G + 3, 3, 1, 0, 5, U - 1, 'small'); big(-5, G + 1, 1); climber(-5, G + 1, 8, 'east', 3); big(-13, G + 1, 8, 'shade'); shelf(-13, G + 3, 6, 0, 1, 'ts'); shelf(-12, G + 3, 8, 1, 0, 'L'); shelf(-6, G + 3, 8, 1, 0, 'L')
// --- Comedor
rug(-11, G + 1, 11, -7, 17, 'light_gray', 'cyan')
for (let z = 12; z <= 16; z++) { set(-9, G + 1, z, 'spruce_slab[type=top]'); set(-8, G + 1, z, 'spruce_slab[type=top]'); if (z % 2 === 0) { seat(-10, G + 1, z, 'west', 'dark_oak'); seat(-7, G + 1, z, 'east', 'dark_oak') } }
pot(-9, G + 2, 14, 'ANTHURIUM_ANDRAEANUM', 'white_pot'); pot(-8, G + 2, 12, 'small', 'leaf_pot'); late(-8, G + 2, 14, 'candle[candles=4,lit=true]'); pot(-8, G + 2, 16, 'small', 'blue_pot'); late(-9, G + 2, 12, 'cake')
hanging(-9, U - 1, 13, 1); hanging(-10, U - 1, 2, 0); hanging(-8, U - 1, 16, 1)
shelf(-13, G + 1, 12, 0, 1, 'sLs.sLs'); shelf(-11, G + 1, 19, 1, 0, 'sLsLs'); big(-13, G + 1, 19); big(-5, G + 1, 19); big(-13, G + 1, 10); climber(-5, G + 1, 10, 'east', 4, 'MONSTERA_DELICIOSA_ALBO'); climber(-5, G + 1, 18, 'east', 3); swing(-11, G + 3, 18, 1, 0, 5, U - 1); lamp(-6, G + 1, 10); shelf(-5, G + 3, 11, 0, 1, 'tL')

// --- Rellano de arriba
for (const x of [-3, 3]) { big(x, U + 1, 1); }
shelf(-2, U + 1, 1, 1, 0, 'sLsLs'); for (const x of [-1, 1]) seat(x, U + 1, 4, 'south', 'birch'); set(0, U + 1, 4, 'spruce_slab[type=top]'); pot(0, U + 2, 4, 'small', 'face_pot')
climber(3, U + 1, 8, 'east', 3); climber(-3, U + 1, 9, 'west', 3); shelf(3, U + 1, 11, 0, 1, 'sLs'); shelf(-3, U + 1, 14, 0, 1, 'tL'); big(3, U + 1, 19); big(-3, U + 1, 19, 'shade'); shelf(-1, U + 1, 19, 1, 0, 'sLs')
rug(-1, U + 1, 16, 1, 18, 'green', 'lime'); swing(-1, U + 3, 6, 1, 0, 3, T - 1); hanging(-3, T - 1, 12, 2)

// --- Dormitorio
rug(8, U + 1, 3, 11, 8, 'light_blue', 'white')
for (const z of [5, 6]) { late(12, U + 1, z, 'green_bed[facing=east,part=foot] strict'); late(13, U + 1, z, 'green_bed[facing=east,part=head] strict') }
for (const z of [4, 7]) set(13, U + 1, z, 'barrel[facing=west]'); lamp(13, U + 2, 4); pot(13, U + 2, 7, 'small', 'pink_pot'); shelf(13, U + 3, 5, 0, 1, 'ts')
shelf(6, U + 1, 1, 1, 0, 'sLs.sLs'); big(13, U + 1, 1); big(5, U + 1, 1); big(5, U + 1, 11); climber(13, U + 1, 11, 'east', 4); climber(5, U + 1, 8, 'west', 3)
box(8, U + 1, 11, 11, U + 1, 11, 'bookshelf'); pot(8, U + 2, 11); lamp(9, U + 2, 11); pot(11, U + 2, 11, 'trail'); swing(7, U + 3, 2, 1, 0, 5, T - 1); seat(6, U + 1, 9, 'south'); seat(7, U + 1, 9, 'south'); lamp(5, U + 1, 9); hanging(9, T - 1, 6, 1); hanging(6, T - 1, 10, 2)

// --- Estudio
rug(-11, U + 1, 3, -7, 6, 'red', 'orange')
box(-12, U + 1, 8, -6, U + 3, 8, 'bookshelf'); for (const [x, y] of [[-11, 2], [-9, 1], [-7, 2]]) { set(x, U + y, 8, 'spruce_slab[type=bottom]'); if (y === 2) set(x, U + 3, 8, 'air'); }
for (const [x, y] of [[-11, 3], [-7, 3]]) { set(x, U + 2, 8, 'spruce_planks'); pot(x, U + y, 8, 'trail'); world.delete(key(x, U + 4, 8)) }
set(-9, U + 1, 8, 'spruce_planks'); lamp(-9, U + 2, 8); set(-9, U + 2, 8, 'air'); set(-9, U + 3, 8, 'bookshelf')
for (const x of [-12, -10, -8, -6]) if (x % 4) pot(x, U + 4, 8, 'trail'); else lamp(x, U + 4, 8)
for (const x of [-10, -9, -8]) set(x, U + 1, 4, 'dark_oak_slab[type=top]'); pot(-10, U + 2, 4, 'CRASSULA_OVATA', 'cyan_pot'); lamp(-8, U + 2, 4); seat(-9, U + 1, 5, 'south', 'dark_oak'); set(-6, U + 1, 7, 'lectern[facing=north]')
shelf(-12, U + 1, 1, 1, 0, 'sLs.sLs'); big(-13, U + 1, 1); big(-5, U + 1, 1); climber(-5, U + 1, 8, 'east', 3); climber(-13, U + 1, 7, 'west', 3); shelf(-13, U + 1, 3, 0, 1, 'sLs'); swing(-11, U + 3, 2, 1, 0, 5, T - 1); hanging(-9, T - 1, 6, 1)

// --- Cuarto de esquejes: vasitos
rug(-12, U + 1, 11, -5, 13, 'light_gray', 'light_gray')
const cups = (x, y, z, n, dz = 0) => { for (let i = 0; i < n; i++) { const X = dz ? x : x + i, Z = dz ? z + i : z; if (y > U) set(X, y, Z, 'birch_slab[type=top]'); if (i % 4 === 2) lamp(X, y + 1, Z); else pot(X, y + 1, Z, 'cutting', 'clear_cup', i % 3 === 0 ? 0 : i % 3) } }
cups(-13, U, 10, 8); cups(-12, U + 3, 10, 7); cups(-12, U, 14, 7); cups(-12, U + 3, 14, 7); cups(-13, U, 11, 3, 1); set(-5, U + 1, 14, 'composter[level=5]'); set(-5, U + 1, 10, 'water_cauldron[level=3]'); set(-13, U + 1, 14, 'barrel[facing=up]'); big(-5, U + 1, 13, 'small'); hanging(-9, T - 1, 12, 1); hanging(-6, T - 1, 12, 1)
// --- Bano
for (let x = -13; x <= -5; x++) for (let z = 16; z <= 19; z++) late(x, U + 1, z, ((x + z) % 2 ? 'white' : 'light_blue') + '_carpet')
box(-13, U + 1, 17, -10, U + 1, 19, 'quartz_block'); box(-12, U + 1, 18, -11, U + 1, 18, 'water')
pot(-13, U + 2, 17, 'NEPHROLEPIS_EXALTATA', 'white_pot'); pot(-13, U + 2, 19, 'ASPLENIUM_NIDUS', 'light_blue_pot'); lamp(-10, U + 2, 19); pot(-11, U + 2, 19, 'trail', 'tile_pot'); set(-8, U + 1, 19, 'water_cauldron[level=3]'); set(-9, U + 1, 19, 'quartz_block'); set(-7, U + 1, 19, 'quartz_block'); pot(-7, U + 2, 19, 'small', 'white_pot'); pot(-9, U + 2, 19, 'small', 'cyan_pot')
big(-5, U + 1, 19); climber(-13, U + 1, 16, 'north', 3); shelf(-12, U + 3, 16, 1, 0, 'tLstLs'); climber(-5, U + 1, 16, 'north', 3); hanging(-8, T - 1, 18, 1)

// --- A comandos
const name = b => b.includes(':') ? b : 'minecraft:' + b, lines = ['gamerule random_tick_speed 3', 'gamerule spawn_mobs false', 'gamerule advance_time false', 'gamerule advance_weather false', 'weather clear', 'time set 2500']
const cells = [...world].map(([k, b]) => [...k.split(',').map(Number), b]).filter(c => c[3] !== 'air').sort((a, b) => a[1] - b[1] || a[2] - b[2] || a[0] - b[0])
for (let i = 0; i < cells.length;) { const [x, y, z, b] = cells[i]; let j = i; while (cells[j + 1]?.[3] === b && cells[j + 1][1] === y && cells[j + 1][2] === z && cells[j + 1][0] === cells[j][0] + 1) j++; lines.push(i === j ? `setblock ${x + OX} ${y} ${z} ${name(b)}` : `fill ${x + OX} ${y} ${z} ${cells[j][0] + OX} ${y} ${z} ${name(b)}`); i = j + 1 }
const clash = []
const air = (x, y, z) => !world.has(key(x, y, z)) || world.get(key(x, y, z)) === 'air'
const seen = new Set()
for (const [x, y, z, b] of soft) { if (/_carpet$/.test(b) && (!air(x, y, z))) continue; if (!air(x, y, z) || seen.has(key(x, y, z)) && !/_carpet$/.test(b)) clash.push('blando ' + b + ' ' + [x, y, z] + ' sobre ' + world.get(key(x, y, z))); seen.add(key(x, y, z)); lines.push(`setblock ${x + OX} ${y} ${z} ${name(b)}`) }
for (const [x, y, z, b] of plants) { if (!air(x, y, z) || seen.has(key(x, y, z))) clash.push('planta ' + b + ' ' + [x, y, z] + ' sobre ' + (world.get(key(x, y, z)) ?? 'algo blando')); seen.add(key(x, y, z)); lines.push(`setblock ${x + OX} ${y} ${z} ${b}`) }
lines.push('kill @e[type=item]')
const check = plants.map(([x, y, z, b, l]) => `execute positioned ${x + OX} ${y} ${z} unless predicate casa:luz_${l} run say OSCURA ${b.replace(/\[.*/, '')} ${x} ${y} ${z}`).concat(plants.map(([x, y, z, b]) => `execute unless block ${x + OX} ${y} ${z} ${b.replace(/\[.*/, '')} run say FALTA ${b.replace(/\[.*/, '')} ${x} ${y} ${z}`), 'say REVISADO')
const files = { construir: [...lines, `setworldspawn ${OX} ${G + 1} -9`, 'data modify storage casa:mapa hecho set value 1b', `tp @a ${OX + 0.5} ${G + 1} -8.5 0 -4`], cargar: ['execute if data storage casa:mapa hecho run return 0', `forceload add ${OX - 27} -17 ${OX + 27} 31`, 'schedule function casa:construir 5s'], revisar: check }
const put = (f, t) => { mkdirSync((out + '/' + f).replace(/\/[^/]*$/, ''), { recursive: true }); writeFileSync(out + '/' + f, t) }
for (const [k, l] of Object.entries(files)) put(`data/casa/function/${k}.mcfunction`, l.join('\n') + '\n')
for (const l of new Set(plants.map(p => p[4]))) put(`data/casa/predicate/luz_${l}.json`, JSON.stringify({ type: 'minecraft:location_check', predicate: { light: { light: { min: l } } } }))
put('data/minecraft/tags/function/load.json', '{"values":["casa:cargar"]}')
put('pack.mcmeta', JSON.stringify({ pack: { description: 'Casa', min_format: 90, max_format: 999 } }))
console.log(lines.length, 'comandos,', plants.length, 'plantas,', used.size, 'especies; faltan', ids.filter(i => !used.has(i)).join(' ')); console.log(clash.join('\n'))
