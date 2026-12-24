// Escribe texturas, modelos y datos de todas las plantas.   node tools/plants.mjs
import { mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { dirname } from 'node:path'
import { guide, notes } from './guide.mjs'
import { Image } from './png.mjs'
import { cup, pots } from './pots.mjs'
import { bloom, looks, sprites, withLook } from './sprites.mjs'

// Con ARACEAE_OUT se escribe en otra carpeta, para probar.
const ROOT = process.env.ARACEAE_OUT ?? new URL('../src/main/resources/', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1')
const ID = 'araceae'
const own = name => `${ID}:${name}`
for (const dir of [`assets/${ID}`, 'data']) rmSync(ROOT + dir, { recursive: true, force: true })
const write = (path, json) => { mkdirSync(dirname(ROOT + path), { recursive: true }); writeFileSync(ROOT + path, JSON.stringify(json, null, '\t') + '\n') }
const asset = (path, json) => write(`assets/${ID}/${path}.json`, json)
const data = (path, json) => write(`data/${ID}/${path}.json`, json)
const texture = (path, image) => image.save(`${ROOT}assets/${ID}/textures/${path}.png`)

// --- Catalogo. wild: peso en la selva; stem: color de las raices aereas.
const plants = {
	monstera_deliciosa: { en: 'Monstera deliciosa', genus: 'monstera', habit: 'climber', wild: 200 },
	monstera_deliciosa_albo: { en: 'Monstera deliciosa Albo Variegata', genus: 'monstera', habit: 'climber', wild: 1, unstable: true },
	monstera_deliciosa_aurea: { en: 'Monstera deliciosa Aurea Variegata', genus: 'monstera', habit: 'climber', wild: 1, unstable: true },
	monstera_deliciosa_thai: { en: 'Monstera deliciosa Thai Constellation', genus: 'monstera', habit: 'climber', wild: 0 },
	monstera_adansonii: { en: 'Monstera adansonii', genus: 'monstera', habit: 'climber', wild: 200 },
	monstera_obliqua: { en: 'Monstera obliqua', genus: 'monstera', habit: 'climber', wild: 20 },
	monstera_dubia: { en: 'Monstera dubia', genus: 'monstera', habit: 'shingle', wild: 80 },
	philodendron_erubescens: { en: 'Philodendron erubescens', genus: 'philodendron', habit: 'climber', wild: 100 },
	philodendron_pink_princess: { en: 'Philodendron Pink Princess', genus: 'philodendron', habit: 'climber', wild: 1, unstable: true },
	philodendron_gloriosum: { en: 'Philodendron gloriosum', genus: 'philodendron', habit: 'creeper', wild: 80 },
	philodendron_melanochrysum: { en: 'Philodendron melanochrysum', genus: 'philodendron', habit: 'climber', wild: 60 },
	philodendron_verrucosum: { en: 'Philodendron verrucosum', genus: 'philodendron', habit: 'climber', wild: 60, stem: '#8f3f35' },
	philodendron_glorious: { en: 'Philodendron Glorious', genus: 'philodendron', habit: 'creeper', wild: 0 },
	philodendron_splendid: { en: 'Philodendron Splendid', genus: 'philodendron', habit: 'climber', wild: 0, stem: '#7a4a38' },
	anthurium_clarinervium: { en: 'Anthurium clarinervium', genus: 'anthurium', habit: 'rosette', wild: 60 },
	anthurium_warocqueanum: { en: 'Anthurium warocqueanum', genus: 'anthurium', habit: 'rosette', wild: 30 },
	alocasia_reginula: { en: 'Alocasia reginula Black Velvet', genus: 'alocasia', habit: 'rosette', wild: 60 },
	epipremnum_aureum: { en: 'Epipremnum aureum', genus: 'epipremnum', habit: 'climber', wild: 150 },
}
const es = { monstera_deliciosa: 'Costilla de Adán (Monstera deliciosa)', epipremnum_aureum: 'Poto (Epipremnum aureum)' }

// --- Texturas
const speckled = (size, colors, seed = 1) => { const i = new Image(size, size); for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) i.set(x, y, colors[(x * 7 + y * 13 + x * y * seed) % colors.length]); return i }
const levels = p => p.unstable ? [0, 1, 2] : [1]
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
texture('item/watering_can', draw(['', '', '......kkkk', '.....k....k', 'lk...k....k', 'lkk..k....k', '.lkkkkkkkkkk', '..lkclcccmmk.k', '...kclcccmmkk.k', '....klcccmmk..k', '....klcccmmk..k', '....klcccmmkkk', '....klcccmmk', '....kkkkkkkk'], { k: '#5f3323', c: '#c4694a', l: '#eb9a74', m: '#9c4f37' }))
const bottled = (body, light, dark) => draw(['', '......bbb', '......bbb', '......ggg', '......g.g', '.....g...g', '....gllllgg', '...glwllcccg', '...glwlccccg', '...glllcccdg', '...gllccccdg', '...glcccccdg', '....gcccddg', '.....ggggg'], { b: '#8a6443', g: '#a9c4cf', w: '#ffffff', l: light, c: body, d: dark })
texture('item/plant_meter', draw(['', '....kkkkkkk', '...kcccccccm', '...kcwwwwwcm', '...kcwwrwgcm', '...kcwrwwgcm', '...kcwwkwwcm', '...kcccccccm', '....mmmmmmm', '......ks', '......ks', '......ks', '......ks', '......ks', '.......k'], { k: '#5f3323', c: '#c4694a', m: '#7d3d2a', w: '#efe6cc', r: '#b8332c', g: '#5c9a3a', s: '#b9bcc0' }))
// Fondo del medidor: el panel gris de vanilla, un hueco para la planta, tres barras y una raya.
const panel = new Image(256, 256), rect = (x, y, w, h, color) => { for (let j = y; j < y + h; j++) for (let i = x; i < x + w; i++) panel.set(i, j, color) }
const inset = (x, y, w, h) => { rect(x, y, w, h, '#ffffff'); rect(x, y, w - 1, h - 1, '#373737'); rect(x + 1, y + 1, w - 2, h - 2, '#8b8b8b') }
const [PW, PH] = [176, 148]
rect(2, 0, PW - 5, PH, '#000000'); rect(0, 2, PW, PH - 5, '#000000'); rect(1, 1, PW - 3, PH - 3, '#000000'); rect(3, 3, PW - 4, PH - 4, '#000000')
rect(3, 3, PW - 4, PH - 4, '#555555'); rect(1, 1, PW - 4, PH - 4, '#ffffff'); rect(3, 3, PW - 6, PH - 6, '#c6c6c6')
inset(8, 8, 18, 18); for (const y of [42, 55, 68]) inset(44, y, 98, 7)
rect(8, 106, 160, 1, '#8b8b8b'); rect(8, 107, 160, 1, '#ffffff')
texture('gui/plant_meter', panel)
texture('item/guide', draw(['', '...kkkkkkkkk', '..kgggggggggk', '..kgggwggwggk', '..kggwwggwwgk', '..kgwwwwwwwgk', '..kggwwwwwggk', '..kgwwwwwwwgk', '..kggwwwwwggk', '..kgggwwwgggk', '..kggggwggggk', '..kgggggggggk', '..kkkkkkkkkkk', '..kppppppppk', '...kkkkkkkkkk'], { k: '#1d3a22', g: '#357a3c', w: '#a9d977', p: '#efe6cc' }))
texture('item/soap', bottled('#d9c873', '#f0e6a8', '#b39c4c')); texture('item/fungicide', bottled('#3f9fb8', '#7fd0dc', '#2a7089'))
texture('item/seeds', draw(['', '', '', '....dd', '...dbbd...dd', '...dbld..dbbd', '....dd...dbld', '..........dd', '......dd', '.....dbbd', '..dd.dbld..dd', '.dbbd.dd..dbbd', '.dbld.....dbld', '..dd.......dd'], { d: '#4a3520', b: '#8a6a3c', l: '#c4a066' }))

// --- Modelos
const r2 = v => Math.round(v * 100) / 100
const box = (from, to, tex, rotation) => ({ from: from.map(r2), to: to.map(r2), shade_direction_override: 'up', ...(rotation && { rotation }), faces: Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, { uv: [0, 0, 2, 8], texture: tex }])) })
// Raices aereas: llegan hasta el tutor del bloque de al lado; en una pared quedan dentro y no se ven.
const roots = h => [0.25, 0.75].map(k => box([7.5, h * k, -6], [8.5, h * k + 1, 1], '#stem'))
const sheet = (from, to, sides) => ({ from, to, shade_direction_override: 'up', faces: Object.fromEntries(sides.map(f => [f, { uv: [0, 0, 16, 16], texture: '#bloom' }])) })
asset('models/block/bloom', { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, 4, 8], [16, 20, 8], ['north', 'south']), sheet([8, 4, 0], [8, 20, 16], ['east', 'west'])] })
const STEM = '#5f8f45'

for (const genus of Object.keys(blooms)) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/${genus}_${state}`, { parent: own('block/bloom'), textures: { bloom: own(`block/${genus}_${state}`) } })

const plane = angle => ({ from: [-8, 0, 8], to: [24, 32, 8], shade_direction_override: 'up', rotation: { origin: [8, 8, 8], axis: 'y', angle }, faces: Object.fromEntries(['north', 'south'].map(f => [f, { uv: [0, 0, 16, 16], texture: '#cross' }])) })
asset('models/block/big_cross', { ambientocclusion: false, textures: { particle: '#cross' }, elements: [plane(45), plane(-45)] })

// Las mismas, bajadas para entrar en una maceta pequena: PotBlock.SINK.
const SINK = 7
const lowered = (width, height) => [45, -45].map(angle => ({ from: [8 - width / 2, -SINK, 8], to: [8 + width / 2, height - SINK, 8], shade_direction_override: 'up', rotation: { origin: [8, 8, 8], axis: 'y', angle }, faces: Object.fromEntries(['north', 'south'].map(f => [f, { uv: [0, 0, 16, 16], texture: '#cross' }])) }))
asset('models/block/low_cross', { ambientocclusion: false, textures: { particle: '#cross' }, elements: lowered(16, 16) })
asset('models/block/low_big_cross', { ambientocclusion: false, textures: { particle: '#cross' }, elements: lowered(32, 32) })
asset('models/block/low_bloom', { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, 4 - SINK, 8], [16, 20 - SINK, 8], ['north', 'south']), sheet([8, 4 - SINK, 0], [8, 20 - SINK, 16], ['east', 'west'])] })
for (const genus of Object.keys(blooms)) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/low_${genus}_${state}`, { parent: own('block/low_bloom'), textures: { bloom: own(`block/${genus}_${state}`) } })

/** Dos planos cruzados si esta suelta; contra un soporte, plana como una enredadera y con otra de perfil. */
function vanillaLook(name, p) {
	const climbs = p.habit === 'climber' || p.habit === 'shingle', parts = []
	for (const level of levels(p)) for (const look of looks) {
		const drawn = sprites[name](p.unstable ? level : undefined), suffix = (p.unstable ? `_${level}` : '') + (look === 'healthy' ? '' : `_${look}`)
		for (const age of [0, 1, 2, 3]) {
			const put = kind => { const image = drawn[kind]?.[age]; if (image) { texture(`block/${name}/${kind}_${age}${suffix}`, withLook(image, look, Image, kind === 'free')); return own(`block/${name}/${kind}_${age}${suffix}`) } }
			const when = { age: String(age), look, ...(p.unstable && { variegation: String(level) }) }, free = put('free')
			asset(`models/block/${name}/free_${age}${suffix}`, drawn.free[age].width === 32 ? { parent: own('block/big_cross'), textures: { cross: free } } : { parent: 'minecraft:block/cross', textures: { cross: free } })
			asset(`models/block/${name}/low_${age}${suffix}`, { parent: own(drawn.free[age].width === 32 ? 'block/low_big_cross' : 'block/low_cross'), textures: { cross: free } })
			parts.push({ when: { ...when, sunk: 'true' }, apply: { model: own(`block/${name}/low_${age}${suffix}`) } })
			parts.push({ when: { ...when, sunk: 'false', ...(climbs && { support: 'none' }) }, apply: { model: own(`block/${name}/free_${age}${suffix}`) } })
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
		if (look === 'healthy') asset(`models/item/${name}${suffix}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`block/${name}/free_2${suffix}`) } })
	}
	for (const state of ['flower', 'pollinated', 'fruit']) for (const low of [false, true]) parts.push({ when: { bloom: state, sunk: String(low) }, apply: { model: own(`block/${low ? 'low_' : ''}${p.genus}_${state}`) } })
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
	vanillaLook(name, p)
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
for (const name of ['pollen', 'seeds', 'watering_can', 'soap', 'fungicide', 'guide', 'plant_meter']) { asset(`models/item/${name}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`item/${name}`) } }); asset(`items/${name}`, { model: { type: 'minecraft:model', model: own(`item/${name}`) } }) }

// Macetas bonitas
const itself = name => { asset(`items/${name}`, { model: { type: 'minecraft:model', model: own(`item/${name}`) } }); data(`loot_table/blocks/${name}`, { type: 'minecraft:block', pools: [{ rolls: 1, entries: [drop(own(name))] }] }) }
// En la mano y en el inventario, algo mas grandes y centradas.
const shown = { gui: { rotation: [30, 225, 0], translation: [0, 2.5, 0], scale: [0.9, 0.9, 0.9] }, ground: { translation: [0, 3, 0], scale: [0.4, 0.4, 0.4] }, fixed: { translation: [0, 3, 0], scale: [0.8, 0.8, 0.8] } }
for (const [name, pot] of Object.entries(pots)) {
	texture(`block/pot/${name}_side`, pot.side); texture(`block/pot/${name}_top`, pot.top)
	asset(`models/block/${name}`, { parent: 'minecraft:block/block', textures: { side: own(`block/pot/${name}_side`), top: own(`block/pot/${name}_top`), particle: '#side', ...(pot.wood && { wood: pot.wood }) }, elements: pot.elements })
	asset(`models/item/${name}`, { parent: own(`block/${name}`), ...(!pot.wood && { display: shown }) })
	asset(`blockstates/${name}`, { variants: { '': { model: own(`block/${name}`) } } }); itself(name)
}
texture('block/pot/clear_cup', cup.plastic)
cup.roots.forEach((image, i) => { texture(`block/pot/roots_${i}`, image); asset(`models/block/clear_cup_${i}`, { parent: 'minecraft:block/block', textures: { roots: own(`block/pot/roots_${i}`), plastic: own('block/pot/clear_cup'), particle: '#roots' }, elements: cup.elements }) })
asset('models/item/clear_cup', { parent: own('block/clear_cup_0'), display: shown })
asset('blockstates/clear_cup', { variants: Object.fromEntries(cup.roots.map((_, i) => [`roots=${i}`, { model: own(`block/clear_cup_${i}`) }])) }); itself('clear_cup')
const allPots = ['clear_cup', ...Object.keys(pots)]

function recipe(name, unlock, json) {
	data(`recipe/${name}`, json)
	data(`advancement/recipes/${name}`, { parent: 'minecraft:recipes/root', criteria: { has_ingredient: { trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: unlock }] } }, has_the_recipe: { trigger: 'minecraft:recipe_unlocked', conditions: { recipes: own(name) } } }, requirements: [['has_the_recipe', 'has_ingredient']], rewards: { recipes: [own(name)] } })
}
recipe('moss_pole', 'minecraft:moss_block', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['M', 'S', 'M'], key: { M: 'minecraft:moss_block', S: 'minecraft:stick' }, result: { id: own('moss_pole'), count: 4 } })
recipe('planter', 'minecraft:brick', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['BDB', ' B '], key: { B: 'minecraft:brick', D: 'minecraft:dirt' }, result: { id: own('planter') } })
recipe('plant_meter', 'minecraft:copper_ingot', { type: 'minecraft:crafting_shaped', category: 'equipment', pattern: ['C', 'R', 'S'], key: { C: 'minecraft:copper_ingot', R: 'minecraft:redstone', S: 'minecraft:stick' }, result: { id: own('plant_meter') } })
recipe('watering_can', 'minecraft:copper_ingot', { type: 'minecraft:crafting_shaped', category: 'equipment', pattern: ['  C', 'CB '], key: { C: 'minecraft:copper_ingot', B: 'minecraft:bucket' }, result: { id: own('watering_can') } })
const shapeless = (name, ingredients) => recipe(name, ingredients[0], { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients, result: { id: own(name) } })
recipe('clear_cup', 'minecraft:glass_pane', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['GDG', ' G '], key: { G: 'minecraft:glass_pane', D: 'minecraft:dirt' }, result: { id: own('clear_cup'), count: 4 } })
shapeless('terracotta_pot', ['minecraft:flower_pot', 'minecraft:dirt'])
for (const [name, pot] of Object.entries(pots)) if (pot.dye) shapeless(name, ['#araceae:dyeable_pots', `minecraft:${pot.dye}_dye`])
shapeless('face_pot', [own('white_pot'), 'minecraft:ink_sac']); shapeless('leaf_pot', [own('white_pot'), 'minecraft:vine']); shapeless('tile_pot', [own('white_pot'), 'minecraft:lapis_lazuli'])
recipe('basket_pot', 'minecraft:bamboo', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['BDB', 'BBB'], key: { B: 'minecraft:bamboo', D: 'minecraft:dirt' }, result: { id: own('basket_pot') } })
recipe('stand_pot', own('white_pot'), { type: 'minecraft:crafting_shaped', category: 'misc', pattern: [' P ', 'S S'], key: { P: own('white_pot'), S: 'minecraft:stick' }, result: { id: own('stand_pot') } })
// Jabon potasico: potasa y aceite. Fungicida: caldo bordeles, cobre y cal.
recipe('soap', 'minecraft:glass_bottle', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['minecraft:glass_bottle', 'minecraft:charcoal', 'minecraft:wheat_seeds'], result: { id: own('soap') } })
recipe('fungicide', 'minecraft:glass_bottle', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['minecraft:glass_bottle', 'minecraft:copper_nugget', 'minecraft:bone_meal'], result: { id: own('fungicide') } })
recipe('guide', '#araceae:cuttings', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['minecraft:book', '#araceae:cuttings'], result: { id: own('guide') } })
// Cultivo in vitro: la unica forma de conseguir la Thai, como en la vida real.
recipe('monstera_deliciosa_thai', own('monstera_deliciosa'), { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: [own('monstera_deliciosa'), 'minecraft:glass_bottle', 'minecraft:sugar', 'minecraft:diamond'], result: { id: own('monstera_deliciosa_thai') } })

// --- Mundo
const wild = Object.entries(plants).filter(([, p]) => p.wild)
data('worldgen/feature/wild_aroids', { type: 'minecraft:simple_block', to_place: { type: 'minecraft:weighted', entries: wild.flatMap(([name, p]) => {
	const extra = { ...(p.habit === 'climber' || p.habit === 'shingle' ? { support: 'none' } : {}), ...(p.unstable ? { variegation: '1' } : {}), bloom: 'none', look: 'healthy', sunk: 'false' }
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
tag('item/cuttings', Object.keys(plants).map(own))
tag('item/dyeable_pots', ['terracotta_pot', ...Object.keys(pots).filter(name => pots[name].dye)].map(own))
for (const name of ['lectern_books', 'bookshelf_books']) write(`data/minecraft/tags/item/${name}.json`, { values: [own('guide')] })
write('data/minecraft/tags/block/supports_vegetation.json', { values: ['planter', ...allPots].map(own) })
write('data/minecraft/tags/block/mineable/pickaxe.json', { values: [own('planter')] })

// --- Dibujos del libro: letras de una fuente, en el mismo orden que los enum de Java (item/Guide.java).
const constants = file => [...readFileSync(new URL(`../src/main/java/es/hinata/araceae/plant/${file}.java`, import.meta.url), 'utf8').matchAll(file === 'Look' ? /\b([A-Z]{4,})\b(?=[,;])/g : /^\t([A-Z_]+)\(/gm)].map(m => m[1].toLowerCase()).join()
if (constants('Variety') !== Object.keys(plants).join() || constants('Look') !== looks.join()) throw new Error('El orden de las plantas o de los aspectos no es el de Java')
const letters = (first, files) => files.map((file, i) => ({ type: 'bitmap', file: own(file + '.png'), height: 32, ascent: 7, chars: [String.fromCharCode(first + i)] }))
asset('font/guide', { providers: [
	...letters(0xE000, Object.entries(plants).map(([name, p]) => `block/${name}/free_3${p.unstable ? '_1' : ''}`)),
	...letters(0xE100, looks.map(look => `block/monstera_deliciosa/free_3${look === 'healthy' ? '' : '_' + look}`)),
	...letters(0xE200, ['item/watering_can', 'item/soap', 'item/pollen', 'item/plant_meter']),
] })

// --- Textos
const texts = {
	'itemGroup.araceae': ['Araceae', 'Araceae'],
	'block.araceae.moss_pole': ['Moss Pole', 'Tutor de musgo'], 'block.araceae.planter': ['Planter', 'Maceta grande'],
	'item.araceae.pollen': ['Pollen', 'Polen'], 'item.araceae.pollen.of': ['Pollen: %s', 'Polen: %s'], 'item.araceae.seeds': ['Seeds', 'Semillas'], 'item.araceae.seeds.of': ['Seeds: %s', 'Semillas: %s'],
	'message.araceae.age.0': ['rooting', 'enraizando'], 'message.araceae.age.1': ['juvenile', 'juvenil'], 'message.araceae.age.2': ['young', 'joven'], 'message.araceae.age.3': ['adult', 'adulta'],
	'message.araceae.health.good': ['growing well', 'creciendo bien'], 'message.araceae.health.dry': ['dry air: put water nearby', 'aire seco: pon agua cerca'], 'message.araceae.health.sunburnt': ['too much direct sun: give it shade', 'demasiado sol directo: dale sombra'],
	'message.araceae.health.dark': ['too dark to grow', 'sin luz para crecer'], 'message.araceae.health.cold': ['too cold: put it under a roof', 'demasiado frío: ponla bajo techo'], 'message.araceae.health.cramped': ['no room above: it needs two blocks', 'sin sitio arriba: necesita dos bloques'], 'message.araceae.health.albino': ['no green left: prune it with shears', 'no le queda verde: pódala con tijeras'],
	'message.araceae.health.soggy': ['waterlogged: let it dry', 'encharcada: deja que se seque'], 'message.araceae.health.thirsty': ['thirsty: water it', 'tiene sed: riégala'], 'message.araceae.health.weak': ['recovering', 'recuperándose'],
	'message.araceae.health.root_rot': ['root rot: cut it with shears', 'raíz podrida: córtala con tijeras'], 'message.araceae.health.leaf_spot': ['leaf spot: use fungicide or prune', 'hongos: fungicida o poda'],
	'message.araceae.health.spider_mites': ['spider mites: soap, and water nearby', 'araña roja: jabón y agua cerca'], 'message.araceae.health.thrips': ['thrips: use soap', 'trips: échale jabón'], 'message.araceae.health.mealybugs': ['mealybugs: use soap', 'cochinilla: échale jabón'],
	'block.araceae.clear_cup': ['Clear Nursery Cup', 'Vasito transparente'], 'tag.item.araceae.dyeable_pots': ['Dyeable Pots', 'Macetas que se tiñen'],
	'message.araceae.health.rootbound': ['the cup is too small: repot it', 'el vasito se le queda pequeño: trasplántala'], 'message.araceae.pot_too_small': ['It does not fit in that pot', 'No cabe en esa maceta'],
	'message.araceae.can_empty': ['The can is empty: fill it at any water', 'La regadera está vacía: llénala en cualquier agua'], 'message.araceae.wrong_remedy': ['It does not need that', 'No le hace falta eso'],
	'item.araceae.plant_meter': ['Plant Meter', 'Medidor de plantas'],
	'gui.araceae.meter.wild': ['%s, wild', '%s, silvestre'],
	'gui.araceae.meter.water': ['Water', 'Agua'], 'gui.araceae.meter.vigour': ['Vigour', 'Vigor'], 'gui.araceae.meter.light': ['Light', 'Luz'],
	'gui.araceae.meter.air': ['Air', 'Aire'], 'gui.araceae.meter.air.humid': ['Humid', 'Húmedo'], 'gui.araceae.meter.air.dry': ['Dry', 'Seco'], 'gui.araceae.meter.air.freezing': ['Freezing', 'Helado'],
	'gui.araceae.meter.sun': ['Sun', 'Sol'], 'gui.araceae.meter.sun.shade': ['In the shade', 'A la sombra'], 'gui.araceae.meter.sun.direct': ['Direct, it likes it', 'Directo, lo aguanta'], 'gui.araceae.meter.sun.burns': ['Direct, it burns', 'Directo, se quema'],
	'item.araceae.watering_can': ['Watering Can', 'Regadera'], 'item.araceae.soap': ['Insecticidal Soap', 'Jabón potásico'], 'item.araceae.fungicide': ['Copper Fungicide', 'Fungicida de cobre'],
	'tag.item.araceae.cuttings': ['Aroid Cuttings', 'Esquejes de aráceas'], 'item.araceae.guide': ['Aroid Guide', 'Guía de aráceas'],
	'message.araceae.variegation.0': ['%s (reverted)', '%s (casi verde)'], 'message.araceae.variegation.2': ['%s (ghost)', '%s (albina)'],
	'message.araceae.incompatible': ['These two plants cannot be crossed', 'Estas dos plantas no se pueden cruzar'],
}
for (const [name, pot] of Object.entries(pots)) texts[`block.araceae.${name}`] = [pot.en, pot.es]
for (const [key, text] of Object.entries(guide)) texts[`guide.araceae.${key}`] = text
for (const [name, p] of Object.entries(plants)) {
	const plain = p.en.replace(' Variegata', '')
	texts[`guide.araceae.name.${name}`] = [plain, plain]
	texts[`guide.araceae.short.${name}`] = Array(2).fill(plain.split(' ').slice(1).join(' '))
	texts[`guide.araceae.note.${name}`] = notes[name]
}
for (const [name, p] of Object.entries(plants)) texts[`block.araceae.${name}`] = [p.en, es[name] ?? p.en]
for (const key of Object.keys(texts)) if (/^message\.araceae\.(health|age)\./.test(key)) texts[key] = texts[key].map(t => t[0].toUpperCase() + t.slice(1))
;['en_us', 'es_es'].forEach((lang, i) => asset(`lang/${lang}`, Object.fromEntries(Object.entries(texts).map(([k, v]) => [k, v[i]]))))
