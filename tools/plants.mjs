// Escribe texturas, modelos y datos de todas las plantas.   node tools/plants.mjs
import { mkdirSync, rmSync, writeFileSync } from 'node:fs'
import { dirname } from 'node:path'
import { Image } from './png.mjs'
import { ADULT, leaf, YOUNG } from './leaf.mjs'
import { bloom, sprites } from './sprites.mjs'

// Con ARACEAE_OUT se escribe en otra carpeta, para probar.
const ROOT = process.env.ARACEAE_OUT ?? new URL('../src/main/resources/', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1')
const ID = 'araceae'
const own = name => `${ID}:${name}`
for (const dir of [`assets/${ID}`, 'data']) rmSync(ROOT + dir, { recursive: true, force: true })
const write = (path, json) => { mkdirSync(dirname(ROOT + path), { recursive: true }); writeFileSync(ROOT + path, JSON.stringify(json, null, '\t') + '\n') }
const asset = (path, json) => write(`assets/${ID}/${path}.json`, json)
const data = (path, json) => write(`data/${ID}/${path}.json`, json)
const texture = (path, image) => image.save(`${ROOT}assets/${ID}/textures/${path}.png`)

// --- Catalogo. wild: peso en la selva; size: escala de las hojas.
const deliciosa = { width: 0.95, base: '#3f8a3c', dark: '#1f5427', vein: '#86bd6a', splits: 4 }
const erubescens = { width: 0.55, base: '#3c7a3a', dark: '#1d4524', vein: '#9a5a4a', attach: 0.18, taper: 0.7, edge: '#6a2f35' }
const plants = {
	monstera_deliciosa: { en: 'Monstera deliciosa', genus: 'monstera', habit: 'climber', wild: 200, leaf: deliciosa },
	monstera_deliciosa_albo: { en: 'Monstera deliciosa Albo Variegata', genus: 'monstera', habit: 'climber', wild: 1, unstable: true, leaf: { ...deliciosa, pattern: 'sector', patternColor: '#f3f1e2' } },
	monstera_deliciosa_aurea: { en: 'Monstera deliciosa Aurea Variegata', genus: 'monstera', habit: 'climber', wild: 1, unstable: true, leaf: { ...deliciosa, pattern: 'sector', patternColor: '#e6d95a' }, seed: 5 },
	monstera_deliciosa_thai: { en: 'Monstera deliciosa Thai Constellation', genus: 'monstera', habit: 'climber', wild: 0, leaf: { ...deliciosa, pattern: 'stars', patternColor: '#efe8bd' }, seed: 3 },
	monstera_adansonii: { en: 'Monstera adansonii', genus: 'monstera', habit: 'climber', wild: 200, size: 0.8, leaf: { width: 0.62, base: '#56a548', dark: '#2b6b30', vein: '#8fcb72', holes: [2, 1, 1, 2] } },
	monstera_obliqua: { en: 'Monstera obliqua', genus: 'monstera', habit: 'climber', wild: 20, runner: true, size: 0.7, leaf: { width: 0.6, base: '#6fbb58', dark: '#3a7f3c', vein: '#9ad67c', attach: 0.14, holes: [1, 1, 1, 3] } },
	monstera_dubia: { en: 'Monstera dubia', genus: 'monstera', habit: 'shingle', wild: 80, size: 0.6, leaf: { width: 0.8, base: '#3b7f49', dark: '#1f5233', vein: '#2a6538', sheen: '#b9d6c0' } },
	philodendron_erubescens: { en: 'Philodendron erubescens', genus: 'philodendron', habit: 'climber', wild: 100, leaf: erubescens },
	philodendron_pink_princess: { en: 'Philodendron Pink Princess', genus: 'philodendron', habit: 'climber', wild: 1, unstable: true, leaf: { ...erubescens, base: '#35513a', dark: '#1c2a24', vein: '#6d3b45', pattern: 'sector', patternColor: '#ec86ab' }, seed: 11 },
	philodendron_gloriosum: { en: 'Philodendron gloriosum', genus: 'philodendron', habit: 'creeper', wild: 80, leaf: { width: 0.95, base: '#3f8254', dark: '#24583a', vein: '#e4efd8', attach: 0.24, edge: '#b98a8a' } },
	philodendron_melanochrysum: { en: 'Philodendron melanochrysum', genus: 'philodendron', habit: 'climber', wild: 60, size: 1.15, leaf: { width: 0.55, base: '#2f4f30', dark: '#17291c', vein: '#a9bf6a', attach: 0.18, taper: 0.75 } },
	philodendron_verrucosum: { en: 'Philodendron verrucosum', genus: 'philodendron', habit: 'climber', wild: 60, stem: '#8f3f35', leaf: { width: 0.88, base: '#2f5f35', dark: '#183a22', vein: '#a6dc6c', attach: 0.22, edge: '#8fc45c' } },
	philodendron_glorious: { en: 'Philodendron Glorious', genus: 'philodendron', habit: 'creeper', wild: 0, size: 1.1, leaf: { width: 0.75, base: '#336a40', dark: '#1b3f29', vein: '#d3e2b0', attach: 0.22 } },
	philodendron_splendid: { en: 'Philodendron Splendid', genus: 'philodendron', habit: 'climber', wild: 0, size: 1.2, stem: '#7a4a38', leaf: { width: 0.72, base: '#2e5732', dark: '#162f1d', vein: '#b2d566', attach: 0.2 } },
	anthurium_clarinervium: { en: 'Anthurium clarinervium', genus: 'anthurium', habit: 'rosette', wild: 60, size: 0.9, leaf: { width: 0.92, base: '#2f6b3c', dark: '#1a4428', vein: '#f0f4e4', attach: 0.28 } },
	anthurium_warocqueanum: { en: 'Anthurium warocqueanum', genus: 'anthurium', habit: 'rosette', wild: 30, size: 1.3, droop: 62, leaf: { width: 0.4, base: '#2b5c38', dark: '#143321', vein: '#cfe0c0', attach: 0.14, taper: 0.6 } },
	alocasia_reginula: { en: 'Alocasia reginula Black Velvet', genus: 'alocasia', habit: 'rosette', wild: 60, size: 0.85, leaf: { width: 0.82, base: '#26352c', dark: '#121a18', vein: '#d4ddd2', attach: 0.24 } },
	epipremnum_aureum: { en: 'Epipremnum aureum', genus: 'epipremnum', habit: 'climber', wild: 150, size: 0.85, leaf: { width: 0.78, base: '#5fae45', dark: '#358033', vein: '#7cc25c', attach: 0.16, pattern: 'streaks', patternColor: '#e8e07a' }, seed: 2 },
}
const es = { monstera_deliciosa: 'Costilla de Adán (Monstera deliciosa)', epipremnum_aureum: 'Poto (Epipremnum aureum)' }

// --- Texturas
const speckled = (size, colors, seed = 1) => { const i = new Image(size, size); for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) i.set(x, y, colors[(x * 7 + y * 13 + x * y * seed) % colors.length]); return i }
const levels = p => p.unstable ? [0, 1, 2] : [1]
const leafName = (name, p, age, level) => `block/${name}${age < 2 ? '_young' : ''}${p.unstable ? `_${level}` : ''}`
for (const [name, p] of Object.entries(plants)) if (!sprites[name]) for (const level of levels(p)) for (const age of [1, 3]) {
	texture(leafName(name, p, age, level), leaf(p.leaf, level, p.seed ?? 1, age < 2 ? YOUNG : ADULT))
}
const stems = {}
const stemTexture = color => stems[color] ??= (() => {
	const n = color.slice(1), c = [1, 3, 5].map(i => parseInt(color.slice(i, i + 2), 16)), shade = k => c.map(v => Math.min(255, Math.round(v * k)))
	texture(`block/stem_${n}`, speckled(16, [c, shade(0.88), shade(1.08), c, shade(0.94)]))
	return own(`block/stem_${n}`)
})()
const blooms = { // espata, espadice, fruto verde, fruto maduro
	monstera: ['#f2ecd0', '#e8dfa0', '#6f9a4a', '#c9c65a'], philodendron: ['#c96a6a', '#f3ead6', '#8fa860', '#e0a05a'],
	anthurium: ['#9aa65a', '#7a4f86', '#6f8a4a', '#e2762f'], alocasia: ['#dfe8c4', '#f2edd8', '#6a9448', '#cf3b2b'], epipremnum: ['#e6e2a6', '#d8c870', '#7a9a4a', '#d9843a'],
}
const shades = (color, ...ks) => { const c = [1, 3, 5].map(i => parseInt(color.slice(i, i + 2), 16)); return ks.map(k => c.map(v => Math.min(255, Math.round(v * k)))) }
for (const [genus, [spathe, spadix, unripe, ripe]] of Object.entries(blooms)) {
	const [a, b] = shades(spathe, 1, 0.8), [y] = shades(spadix, 1), berry = color => { const [x, y, z] = shades(color, 1.12, 1, 0.78); return { x, y, z } }
	texture(`block/${genus}_flower`, bloom('flower', { a, b, y }))
	texture(`block/${genus}_pollinated`, bloom('fruit', berry(unripe))); texture(`block/${genus}_fruit`, bloom('fruit', berry(ripe)))
}
const draw = (rows, colors) => { const i = new Image(16, 16); rows.forEach((row, y) => [...row].forEach((ch, x) => colors[ch] && i.set(x, y, colors[ch]))); return i }
texture('item/pollen', draw(['', '', '', '.......o', '......oyo..o', '.....oyyyo.yo', '..o..oyyyyo', '.oyo.oywyyyo', '..o.oyywwyyo', '...oyyyyyyyyo', '..oyywyyyyoyyo', '..oyyyyyoyyyyo', '...oooyyyyyoo', '......ooooo'], { o: '#b98a22', y: '#efcf4a', w: '#fbefa0' }))
texture('item/seeds', draw(['', '', '', '....dd', '...dbbd...dd', '...dbld..dbbd', '....dd...dbld', '..........dd', '......dd', '.....dbbd', '..dd.dbld..dd', '.dbbd.dd..dbbd', '.dbld.....dbld', '..dd.......dd'], { d: '#4a3520', b: '#8a6a3c', l: '#c4a066' }))

// --- Modelos. Cada hoja es un plano al final de un peciolo; sirven a todas las especies con la misma forma.
const rad = a => a * Math.PI / 180, r2 = v => Math.round(v * 100) / 100
const both = px => ({ up: { uv: [0, 0, px, px], texture: '#leaf' }, down: { uv: [0, px, px, 0], texture: '#leaf' } })
const box = (from, to, tex, rotation) => ({ from: from.map(r2), to: to.map(r2), shade_direction_override: 'up', ...(rotation && { rotation }), faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, { uv: [0, 0, 2, 8], texture: tex }])) })
/** azimuth: giro (0 = sur); rise: elevacion del peciolo; droop: caida de la hoja. */
function frond([x, y, z], azimuth, rise, length, size, droop, px) {
	const a = rad(azimuth), e = rad(rise), end = [x + Math.sin(a) * Math.cos(e) * length, y + Math.sin(e) * length, z + Math.cos(a) * Math.cos(e) * length]
	const [ex, ey, ez] = end, back = size * 0.18
	return [
		box([x - 0.5, y - 0.5, z], [x + 0.5, y + 0.5, z + length], '#stem', { origin: [x, y, z].map(r2), x: -rise, y: azimuth, z: 0 }),
		{ from: [ex - size / 2, ey, ez - back].map(r2), to: [ex + size / 2, ey, ez + size - back].map(r2), shade_direction_override: 'up', rotation: { origin: end.map(r2), x: droop, y: azimuth, z: 0 }, faces: both(px) },
	]
}
const norm = a => ((a + 180) % 360 + 360) % 360 - 180
const COUNT = [2, 3, 4, 5], SIZE = [5, 7, 11, 13], PX = [YOUNG, YOUNG, ADULT, ADULT]
// Raices aereas: llegan hasta el tutor del bloque de al lado; en una pared quedan dentro y no se ven.
const roots = h => [0.25, 0.75].map(k => box([7.5, h * k, -6], [8.5, h * k + 1, 1], '#stem'))
const shapes = {
	// Mata: todas salen del centro, las de dentro mas altas.
	rosette: (age, size, droop = 38) => Array.from({ length: COUNT[age] }, (_, i) => frond([8, 0.3, 8], norm(i * 137.5), 78 - 30 * i / COUNT[age], [3, 5, 8, 11][age] * (1 - 0.05 * i), SIZE[age] * size, droop + (i % 3) * 7, PX[age])).flat(),
	// Rizoma en el suelo con hojas de pie.
	creeper: (age, size, droop = 48) => [box([8 - [1, 2, 4, 6][age], 0, 7.2], [8 + [1, 2, 4, 6][age], 1.4, 8.8], '#stem'),
		...Array.from({ length: [1, 2, 3, 4][age] }, (_, i) => frond([8 + ([0, 1, 3, 4.5][age]) * (i % 2 ? -1 : 1) * (i > 1 ? 0.4 : 1), 1, 8], norm(40 + i * 137.5), 72 - i * 5, [3, 5, 8, 10][age], SIZE[age] * size, droop, PX[age])).flat()],
	// Trepadora sin soporte: tallo corto y hojas alrededor.
	climber: (age, size, droop = 30) => { const h = [3, 5, 8, 11][age]; return [box([7.5, 0, 7.5], [8.5, h, 8.5], '#stem'),
		...Array.from({ length: COUNT[age] }, (_, i) => frond([8, h * (1 - i / COUNT[age] * 0.8), 8], norm(i * 137.5), 40, [2, 3, 4, 5][age], SIZE[age] * size, droop, PX[age])).flat()] },
	// Agarrada al norte, con las hojas hacia fuera.
	climbing: (age, size, droop = 50) => { const h = [6, 11, 16, 16][age], n = [2, 3, 3, 4][age]; return [box([7.4, 0, 0.6], [8.6, h, 1.8], '#stem'), ...roots(h),
		...Array.from({ length: n }, (_, i) => frond([8, h * (i + 0.8) / n, 1.4], [-52, 48, -14, 66, -72][i], 28, [2, 3, 4, 5][age], SIZE[age] * size, droop, PX[age])).flat()] },
	// Hojas planas contra el soporte, a izquierda y derecha del tallo.
	shingling: (age, size) => { const h = [6, 11, 16, 16][age], n = [2, 4, 6, 6][age], s = [5, 6, 7.5, 9][age] * size / 0.6; return [box([7.6, 0, 0.1], [8.4, h, 0.5], '#stem'), ...roots(h),
		...Array.from({ length: n }, (_, i) => { const y = r2(Math.min(15.6, h * (i + 1) / n)), z = r2(0.55 + i * 0.03), side = i % 2 ? 1 : -1; return {
			from: [r2(8 - s / 2), r2(y - s), z], to: [r2(8 + s / 2), y, z], shade_direction_override: 'up', rotation: { origin: [8, y, z], x: 0, y: 0, z: side * 62 },
			faces: { south: { uv: [0, 0, PX[age], PX[age]], texture: '#leaf' }, north: { uv: [PX[age], 0, 0, PX[age]], texture: '#leaf' } } } })] },
}
const sheet = (from, to, sides) => ({ from, to, shade_direction_override: 'up', faces: Object.fromEntries(sides.map(f => [f, { uv: [0, 0, 16, 16], texture: '#bloom' }])) })
asset('models/block/bloom', { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, 4, 8], [16, 20, 8], ['north', 'south']), sheet([8, 4, 0], [8, 20, 16], ['east', 'west'])] })
const STEM = '#5f8f45'

for (const genus of Object.keys(blooms)) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/${genus}_${state}`, { parent: own('block/bloom'), textures: { bloom: own(`block/${genus}_${state}`) } })

const plane = angle => ({ from: [-8, 0, 8], to: [24, 32, 8], shade_direction_override: 'up', rotation: { origin: [8, 8, 8], axis: 'y', angle }, faces: Object.fromEntries(['north', 'south'].map(f => [f, { uv: [0, 0, 16, 16], texture: '#cross' }])) })
asset('models/block/big_cross', { ambientocclusion: false, textures: { particle: '#cross' }, elements: [plane(45), plane(-45)] })

/** Dos planos cruzados si esta suelta; contra un soporte, plana como una enredadera y con otra de perfil. */
function vanillaLook(name, p) {
	const climbs = p.habit === 'climber' || p.habit === 'shingle', parts = []
	for (const level of levels(p)) {
		const drawn = sprites[name](p.unstable ? level : undefined), suffix = p.unstable ? `_${level}` : ''
		for (const age of [0, 1, 2, 3]) {
			const put = kind => { const image = drawn[kind]?.[age]; if (image) { texture(`block/${name}/${kind}_${age}${suffix}`, image); return own(`block/${name}/${kind}_${age}${suffix}`) } }
			const when = { age: String(age), ...(p.unstable && { variegation: String(level) }) }, free = put('free')
			asset(`models/block/${name}/free_${age}${suffix}`, drawn.free[age].width === 32 ? { parent: own('block/big_cross'), textures: { cross: free } } : { parent: 'minecraft:block/cross', textures: { cross: free } })
			parts.push({ when: { ...when, ...(climbs && { support: 'none' }) }, apply: { model: own(`block/${name}/free_${age}${suffix}`) } })
			if (!climbs) continue
			const big = drawn.held[age].width === 32, [x0, x1, reach, v] = big ? [-8, 24, 32, 8] : [0, 16, 16.8, 16]
			const front = put('held'), out = put('out'), stem = stemTexture(p.stem ?? STEM)
			asset(`models/block/${name}/held_${age}${suffix}`, { ambientocclusion: false, textures: { particle: front, front, stem, ...(out && { out }) }, elements: [
				{ from: [x0, 0, 0.8], to: [x1, 16, 0.8], shade_direction_override: 'up', faces: { south: { uv: [0, 0, 16, v], texture: '#front' }, north: { uv: [16, 0, 0, v], texture: '#front' } } },
				...(out ? [{ from: [8, 0, 0.8], to: [8, 16, reach], shade_direction_override: 'up', faces: { east: { uv: [big ? 15.6 : 16, 0, 0, v], texture: '#out' }, west: { uv: [0, 0, big ? 15.6 : 16, v], texture: '#out' } } }] : []),
				...roots([6, 11, 16, 16][age]),
			] })
			for (const [side, y] of Object.entries(TURNS)) parts.push({ when: { ...when, support: side }, apply: turned(own(`block/${name}/held_${age}${suffix}`), y) })
		}
		asset(`models/item/${name}${suffix}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`block/${name}/free_2${suffix}`) } })
	}
	for (const state of ['flower', 'pollinated', 'fruit']) parts.push({ when: { bloom: state }, apply: { model: own(`block/${p.genus}_${state}`) } })
	asset(`blockstates/${name}`, { multipart: parts })
	const icon = level => ({ type: 'minecraft:model', model: own(`item/${name}${p.unstable ? `_${level}` : ''}`) })
	asset(`items/${name}`, { model: p.unstable ? { type: 'minecraft:select', property: 'minecraft:block_state', block_state_property: 'variegation', cases: [0, 2].map(l => ({ when: String(l), model: icon(l) })), fallback: icon(1) } : icon(1) })
	loot(name, p)
}

const drop = (name, more = {}) => ({ type: 'minecraft:item', name, ...more })
const chance = value => ({ type: 'minecraft:random_chance', chance: value })
const TURNS = { north: 0, east: 90, south: 180, west: 270 }
const turned = (model, y) => ({ model, ...(y && { y }) })
for (const [name, p] of Object.entries(plants)) {
	if (sprites[name]) { vanillaLook(name, p); continue }
	const climbs = p.habit === 'climber' || p.habit === 'shingle', free = p.habit === 'shingle' ? 'climber' : p.habit, held = p.habit === 'shingle' ? 'shingling' : 'climbing'
	const parts = []
	for (const age of [0, 1, 2, 3]) {
		const forms = { free, ...(climbs && { held }) }
		for (const [form, shape] of Object.entries(forms)) asset(`models/block/${name}/${form}_${age}`, { ambientocclusion: false, textures: { particle: '#leaf' }, elements: shapes[shape](age, p.size ?? 1, p.droop) })
		for (const level of levels(p)) {
			const suffix = p.unstable ? `_${level}` : '', textures = { leaf: own(leafName(name, p, age, level)), stem: stemTexture(p.stem ?? STEM) }
			const when = { age: String(age), ...(p.unstable && { variegation: String(level) }) }
			for (const form of Object.keys(forms)) if (suffix) asset(`models/block/${name}/${form}_${age}${suffix}`, { parent: own(`block/${name}/${form}_${age}`), textures })
			else { const path = `models/block/${name}/${form}_${age}`; asset(path, { ambientocclusion: false, textures: { particle: '#leaf', ...textures }, elements: shapes[forms[form]](age, p.size ?? 1, p.droop) }) }
			const model = form => own(`block/${name}/${form}_${age}${suffix}`)
			parts.push({ when: { ...when, ...(climbs && { support: 'none' }) }, apply: [0, 90, 180, 270].map(y => turned(model('free'), y)) })
			if (climbs) for (const [side, y] of Object.entries(TURNS)) parts.push({ when: { ...when, support: side }, apply: turned(model('held'), y) })
		}
	}
	for (const bloom of ['flower', 'pollinated', 'fruit']) parts.push({ when: { bloom }, apply: { model: own(`block/${p.genus}_${bloom}`) } })
	asset(`blockstates/${name}`, { multipart: parts })

	const icon = level => { const path = `item/${name}${p.unstable ? `_${level}` : ''}`; asset(`models/${path}`, { parent: 'minecraft:item/generated', textures: { layer0: own(leafName(name, p, 3, level)) } }); return { type: 'minecraft:model', model: own(path) } }
	asset(`items/${name}`, { model: p.unstable ? { type: 'minecraft:select', property: 'minecraft:block_state', block_state_property: 'variegation', cases: [0, 2].map(l => ({ when: String(l), model: icon(l) })), fallback: icon(1) } : icon(1) })

	loot(name, p)
}
function loot(name, p) {
	const keep = p.unstable ? { modifier: { type: 'minecraft:copy_state', block: own(name), properties: ['variegation'] } } : {}
	data(`loot_table/blocks/${name}`, { type: 'minecraft:block', pools: [
		{ rolls: 1, entries: [drop(own(name), keep)] },
		// Las matas no se podan bien: de adultas se dividen o dan cormos.
		...(p.habit === 'rosette' ? [{ rolls: 1, condition: { type: 'minecraft:match_block', blocks: own(name), state: { age: '3' } }, entries: [drop(own(name), { condition: chance(0.5) })] }] : []),
	] })
}

// --- Tutor, maceta y objetos sueltos
const cube = (from, to, tex, top = tex) => ({ from, to, faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, { texture: f === 'up' ? top : tex }])) })
asset('models/block/moss_pole', { textures: { moss: 'minecraft:block/moss_block', particle: '#moss' }, elements: [cube([6, 0, 6], [10, 16, 10], '#moss')] })
asset('models/block/planter', { parent: 'minecraft:block/block', textures: { pot: 'minecraft:block/terracotta', soil: 'minecraft:block/rooted_dirt', particle: '#pot' }, elements: [cube([2, 0, 2], [14, 12, 14], '#pot'), cube([1, 12, 1], [15, 15.9, 15], '#pot'), cube([2, 15, 2], [14, 16, 14], '#soil')] })
for (const name of ['moss_pole', 'planter']) {
	asset(`blockstates/${name}`, { variants: { '': { model: own(`block/${name}`) } } })
	data(`loot_table/blocks/${name}`, { type: 'minecraft:block', pools: [{ rolls: 1, entries: [drop(own(name))] }] })
}
asset('models/item/moss_pole', { parent: 'minecraft:block/block', textures: { moss: 'minecraft:block/moss_block', particle: '#moss' }, elements: [cube([6, 0, 6], [10, 16, 10], '#moss')] })
asset('items/moss_pole', { model: { type: 'minecraft:model', model: own('item/moss_pole') } })
asset('items/planter', { model: { type: 'minecraft:model', model: own('block/planter') } })
for (const name of ['pollen', 'seeds']) { asset(`models/item/${name}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`item/${name}`) } }); asset(`items/${name}`, { model: { type: 'minecraft:model', model: own(`item/${name}`) } }) }

function recipe(name, unlock, json) {
	data(`recipe/${name}`, json)
	data(`advancement/recipes/${name}`, { parent: 'minecraft:recipes/root', criteria: { has_ingredient: { trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: unlock }] } }, has_the_recipe: { trigger: 'minecraft:recipe_unlocked', conditions: { recipes: own(name) } } }, requirements: [['has_the_recipe', 'has_ingredient']], rewards: { recipes: [own(name)] } })
}
recipe('moss_pole', 'minecraft:moss_block', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['M', 'S', 'M'], key: { M: 'minecraft:moss_block', S: 'minecraft:stick' }, result: { id: own('moss_pole'), count: 4 } })
recipe('planter', 'minecraft:brick', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['BDB', ' B '], key: { B: 'minecraft:brick', D: 'minecraft:dirt' }, result: { id: own('planter') } })
// Cultivo in vitro: la unica forma de conseguir la Thai, como en la vida real.
recipe('monstera_deliciosa_thai', own('monstera_deliciosa'), { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: [own('monstera_deliciosa'), 'minecraft:glass_bottle', 'minecraft:sugar', 'minecraft:diamond'], result: { id: own('monstera_deliciosa_thai') } })

// --- Mundo
const wild = Object.entries(plants).filter(([, p]) => p.wild)
data('worldgen/feature/wild_aroids', { type: 'minecraft:simple_block', to_place: { type: 'minecraft:weighted', entries: wild.flatMap(([name, p]) => {
	const extra = { ...(p.habit === 'climber' || p.habit === 'shingle' ? { support: 'none' } : {}), ...(p.unstable ? { variegation: '1' } : {}), bloom: 'none' }
	return [1, 2, 3].map(age => ({ data: { id: own(name), properties: { ...extra, age: String(age) } }, weight: p.wild }))
}) } })
const spread = n => ({ type: 'minecraft:trapezoid', min: -n, max: n, plateau: 0 })
for (const [place, rarity] of [['jungle', 3], ['swamp', 12]]) data(`worldgen/placed_feature/wild_${place}`, { feature: own('wild_aroids'), placement: [
	{ type: 'minecraft:rarity_filter', chance: rarity }, { type: 'minecraft:in_square' }, { type: 'minecraft:heightmap', heightmap: 'MOTION_BLOCKING_NO_LEAVES' }, { type: 'minecraft:biome' },
	{ type: 'minecraft:count', count: 20 }, { type: 'minecraft:offset', x: spread(6), y: spread(3), z: spread(6) },
	{ type: 'minecraft:block_predicate_filter', predicate: { type: 'minecraft:all_of', predicates: [{ type: 'minecraft:matching_block_tag', tag: 'minecraft:air' }, { type: 'minecraft:matching_blocks', blocks: 'minecraft:grass_block', offset: [0, -1, 0] }] } },
] })
const tag = (path, values) => data(`tags/${path}`, { values })
tag('worldgen/biome/wild_jungle', ['#minecraft:is_jungle'])
tag('worldgen/biome/wild_swamp', ['minecraft:swamp', 'minecraft:mangrove_swamp'])
tag('worldgen/biome/humid', ['#minecraft:is_jungle', '#minecraft:is_river', '#minecraft:is_beach', 'minecraft:swamp', 'minecraft:mangrove_swamp', 'minecraft:lush_caves', 'minecraft:mushroom_fields'])
write('data/minecraft/tags/block/supports_vegetation.json', { values: [own('planter')] })
write('data/minecraft/tags/block/mineable/pickaxe.json', { values: [own('planter')] })

// --- Textos
const texts = {
	'itemGroup.araceae': ['Araceae', 'Aráceas'],
	'block.araceae.moss_pole': ['Moss Pole', 'Tutor de musgo'], 'block.araceae.planter': ['Planter', 'Maceta grande'],
	'item.araceae.pollen': ['Pollen', 'Polen'], 'item.araceae.pollen.of': ['Pollen: %s', 'Polen: %s'], 'item.araceae.seeds': ['Seeds', 'Semillas'], 'item.araceae.seeds.of': ['Seeds: %s', 'Semillas: %s'],
	'message.araceae.status': ['%s · %s · %s', '%s · %s · %s'],
	'message.araceae.age.0': ['rooting', 'enraizando'], 'message.araceae.age.1': ['juvenile', 'juvenil'], 'message.araceae.age.2': ['young', 'joven'], 'message.araceae.age.3': ['adult', 'adulta'],
	'message.araceae.health.good': ['growing well', 'creciendo bien'], 'message.araceae.health.dry': ['dry air: put water nearby', 'aire seco: pon agua cerca'], 'message.araceae.health.sunburnt': ['too much direct sun: give it shade', 'demasiado sol directo: dale sombra'],
	'message.araceae.health.dark': ['too dark to grow', 'sin luz para crecer'], 'message.araceae.health.cold': ['too cold: put it under a roof', 'demasiado frío: ponla bajo techo'], 'message.araceae.health.cramped': ['no room above: it needs two blocks', 'sin sitio arriba: necesita dos bloques'], 'message.araceae.health.albino': ['no green left: prune it with shears', 'no le queda verde: pódala con tijeras'],
	'message.araceae.variegation.0': ['%s (reverted)', '%s (casi verde)'], 'message.araceae.variegation.2': ['%s (ghost)', '%s (albina)'],
	'message.araceae.incompatible': ['These two plants cannot be crossed', 'Estas dos plantas no se pueden cruzar'],
}
for (const [name, p] of Object.entries(plants)) texts[`block.araceae.${name}`] = [p.en, es[name] ?? p.en]
;['en_us', 'es_es'].forEach((lang, i) => asset(`lang/${lang}`, Object.fromEntries(Object.entries(texts).map(([k, v]) => [k, v[i]]))))

// --- Hoja de muestra para mirar todas las hojas juntas, fuera del jar
if (process.argv[2]) {
	const cells = Object.values(plants).flatMap(p => levels(p).flatMap(l => [leaf(p.leaf, l, p.seed ?? 1), leaf(p.leaf, l, p.seed ?? 1, YOUNG)])), cols = 10, k = 7, sheet = new Image(cols * 17 * k, Math.ceil(cells.length / cols) * 17 * k)
	for (let y = 0; y < sheet.height; y++) for (let x = 0; x < sheet.width; x++) {
		const c = cells[Math.floor(y / 17 / k) * cols + Math.floor(x / 17 / k)], px = Math.floor(x / k) % 17, py = Math.floor(y / k) % 17, i = (py * 16 + px) * 4
		sheet.set(x, y, c && px < 16 && py < 16 && c.data[i + 3] ? [...c.data.subarray(i, i + 3)] : '#8fa3b0')
	}
	sheet.save(process.argv[2])
}
