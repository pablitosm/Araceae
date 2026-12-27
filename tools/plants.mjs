// Escribe texturas, modelos y datos de todas las plantas.   node tools/plants.mjs
import { copyFileSync, mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { dirname } from 'node:path'
import { book, care } from './book.mjs'
import { bookArt } from './bookart.mjs'
import * as can from './can.mjs'
import { guide, notes } from './guide.mjs'
import { orchids } from './orchids.mjs'
import { fills, hollow, items as pottingItems, pottingArt, tables, texts as pottingTexts } from './potting.mjs'
import { homes, places, trader } from './wild.mjs'
import { Image } from './png.mjs'
import { clearPots, families, pots, rooted, roots } from './pots.mjs'
import { houseplants, leafy, orchidBloom, paradise } from './houseplants.mjs'
import { tender, vanilla } from './vanilla.mjs'
import { bloom, looks, piece, sprites as aroids, withLook } from './sprites.mjs'

// Con ARACEAE_OUT se escribe en otra carpeta, para probar.
const ROOT = process.env.ARACEAE_OUT ?? new URL('../src/main/resources/', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1')
const ID = 'araceae'
const own = name => `${ID}:${name}`
for (const dir of [`assets/${ID}`, 'data']) rmSync(ROOT + dir, { recursive: true, force: true })
const write = (path, json) => { mkdirSync(dirname(ROOT + path), { recursive: true }); writeFileSync(ROOT + path, JSON.stringify(json, null, '\t') + '\n') }
const asset = (path, json) => write(`assets/${ID}/${path}.json`, json)
const data = (path, json) => write(`data/${ID}/${path}.json`, json)
const texture = (path, image) => image.save(`${ROOT}assets/${ID}/textures/${path}.png`)

const sprites = { ...aroids, ...houseplants }

// --- Catalogo. Donde sale cada una esta en wild.mjs. bloom: su flor, si no es la del grupo; stem: color de las raices aereas.
const plants = {
	monstera_deliciosa: { en: 'Monstera deliciosa', group: 'monstera', habit: 'climber' },
	monstera_deliciosa_albo: { en: 'Monstera deliciosa Albo Variegata', group: 'monstera', habit: 'climber', unstable: true },
	monstera_deliciosa_aurea: { en: 'Monstera deliciosa Aurea Variegata', group: 'monstera', habit: 'climber', unstable: true },
	monstera_deliciosa_thai: { en: 'Monstera deliciosa Thai Constellation', group: 'monstera', habit: 'climber' },
	monstera_adansonii: { en: 'Monstera adansonii', group: 'monstera', habit: 'climber' },
	monstera_obliqua: { en: 'Monstera obliqua', group: 'monstera', habit: 'climber' },
	monstera_dubia: { en: 'Monstera dubia', group: 'monstera', habit: 'shingle' },
	philodendron_erubescens: { en: 'Philodendron erubescens', group: 'philodendron', habit: 'climber' },
	philodendron_pink_princess: { en: 'Philodendron Pink Princess', group: 'philodendron', habit: 'climber', unstable: true },
	philodendron_gloriosum: { en: 'Philodendron gloriosum', group: 'philodendron', habit: 'creeper' },
	philodendron_melanochrysum: { en: 'Philodendron melanochrysum', group: 'philodendron', habit: 'climber' },
	philodendron_verrucosum: { en: 'Philodendron verrucosum', group: 'philodendron', habit: 'climber', stem: '#8f3f35' },
	philodendron_glorious: { en: 'Philodendron Glorious', group: 'philodendron', habit: 'creeper' },
	philodendron_splendid: { en: 'Philodendron Splendid', group: 'philodendron', habit: 'climber', stem: '#7a4a38' },
	anthurium_clarinervium: { en: 'Anthurium clarinervium', group: 'anthurium', habit: 'rosette' },
	anthurium_warocqueanum: { en: 'Anthurium warocqueanum', group: 'anthurium', habit: 'rosette' },
	alocasia_reginula: { en: 'Alocasia reginula Black Velvet', group: 'alocasia', habit: 'rosette' },
	epipremnum_aureum: { en: 'Epipremnum aureum', group: 'epipremnum', habit: 'climber' },
	epipremnum_marble_queen: { en: 'Marble Queen Pothos', group: 'epipremnum', habit: 'climber' },
	epipremnum_neon: { en: 'Neon Pothos', group: 'epipremnum', habit: 'climber' },
	epipremnum_pinnatum: { en: 'Cebu Blue Pothos', group: 'epipremnum', habit: 'climber' },
	scindapsus_pictus: { en: 'Satin Pothos', group: 'aroid', habit: 'climber' },
	syngonium_podophyllum: { en: 'Arrowhead Vine', group: 'aroid', habit: 'climber' },
	philodendron_hederaceum: { en: 'Heartleaf Philodendron', group: 'philodendron', habit: 'climber' },
	philodendron_brasil: { en: 'Philodendron Brasil', group: 'philodendron', habit: 'climber' },
	zamioculcas_zamiifolia: { en: 'ZZ Plant', group: 'dracaena', habit: 'rosette' },
	spathiphyllum_wallisii: { en: 'Peace Lily', group: 'aroid', habit: 'rosette', bloom: 'white' },
	aglaonema_commutatum: { en: 'Chinese Evergreen', group: 'aroid', habit: 'rosette' },
	dieffenbachia_seguine: { en: 'Dumb Cane', group: 'aroid', habit: 'rosette' },
	caladium_bicolor: { en: 'Caladium', group: 'aroid', habit: 'rosette' },
	anthurium_andraeanum: { en: 'Flamingo Flower', group: 'anthurium', habit: 'rosette', bloom: 'red' },
	chamaedorea_elegans: { en: 'Parlour Palm', group: 'palm', habit: 'upright' },
	howea_forsteriana: { en: 'Kentia Palm', group: 'palm', habit: 'upright' },
	dypsis_lutescens: { en: 'Areca Palm', group: 'palm', habit: 'upright' },
	rhapis_excelsa: { en: 'Lady Palm', group: 'palm', habit: 'upright' },
	phoenix_roebelenii: { en: 'Pygmy Date Palm', group: 'palm', habit: 'upright' },
	nephrolepis_exaltata: { en: 'Boston Fern', group: 'fern', habit: 'rosette' },
	adiantum_raddianum: { en: 'Maidenhair Fern', group: 'fern', habit: 'rosette' },
	asplenium_nidus: { en: "Bird's Nest Fern", group: 'fern', habit: 'rosette' },
	platycerium_bifurcatum: { en: 'Staghorn Fern', group: 'fern', habit: 'rosette' },
	phlebodium_aureum: { en: 'Blue Star Fern', group: 'fern', habit: 'rosette' },
	asparagus_setaceus: { en: 'Asparagus Fern', group: 'fern', habit: 'rosette' },
	dracaena_trifasciata: { en: 'Snake Plant', group: 'dracaena', habit: 'rosette' },
	dracaena_laurentii: { en: 'Snake Plant Laurentii', group: 'dracaena', habit: 'rosette' },
	dracaena_fragrans: { en: 'Corn Plant', group: 'dracaena', habit: 'upright' },
	dracaena_reflexa: { en: 'Song of India', group: 'dracaena', habit: 'upright' },
	dracaena_marginata: { en: 'Dragon Tree', group: 'dracaena', habit: 'upright' },
	chlorophytum_comosum: { en: 'Spider Plant', group: 'dracaena', habit: 'rosette' },
	ficus_elastica: { en: 'Rubber Plant', group: 'tree', habit: 'upright' },
	ficus_tineke: { en: 'Rubber Plant Tineke', group: 'tree', habit: 'upright' },
	ficus_lyrata: { en: 'Fiddle Leaf Fig', group: 'tree', habit: 'upright' },
	ficus_benjamina: { en: 'Weeping Fig', group: 'tree', habit: 'upright' },
	strelitzia_reginae: { en: 'Bird of Paradise', group: 'tree', habit: 'upright', bloom: 'paradise' },
	pachira_aquatica: { en: 'Money Tree', group: 'tree', habit: 'upright' },
	heptapleurum_arboricola: { en: 'Umbrella Tree', group: 'tree', habit: 'upright' },
	goeppertia_orbifolia: { en: 'Calathea Orbifolia', group: 'leafy', habit: 'rosette' },
	goeppertia_insignis: { en: 'Rattlesnake Plant', group: 'leafy', habit: 'rosette' },
	maranta_leuconeura: { en: 'Prayer Plant', group: 'leafy', habit: 'rosette' },
	begonia_maculata: { en: 'Polka Dot Begonia', group: 'leafy', habit: 'rosette' },
	pilea_peperomioides: { en: 'Chinese Money Plant', group: 'leafy', habit: 'rosette' },
	peperomia_argyreia: { en: 'Watermelon Peperomia', group: 'leafy', habit: 'rosette' },
	tradescantia_zebrina: { en: 'Inch Plant', group: 'trailing', habit: 'creeper' },
	hoya_carnosa: { en: 'Wax Plant', group: 'trailing', habit: 'climber' },
	hedera_helix: { en: 'English Ivy', group: 'trailing', habit: 'climber' },
	aloe_vera: { en: 'Aloe Vera', group: 'succulent', habit: 'rosette' },
	crassula_ovata: { en: 'Jade Plant', group: 'succulent', habit: 'rosette' },
	echeveria_elegans: { en: 'Echeveria', group: 'succulent', habit: 'rosette' },
	haworthiopsis_attenuata: { en: 'Zebra Haworthia', group: 'succulent', habit: 'rosette' },
	phalaenopsis_amabilis: { en: 'Moth Orchid', group: 'orchid', habit: 'rosette' },
	streptocarpus_ionanthus: { en: 'African Violet', group: 'flower', habit: 'rosette' },
	...Object.fromEntries(Object.entries(orchids).map(([name, { en }]) => [name, { en, group: 'orchid', habit: 'rosette' }])),
}
const es = {
	monstera_deliciosa: 'Costilla de Adán (Monstera deliciosa)', epipremnum_aureum: 'Poto (Epipremnum aureum)',
	epipremnum_marble_queen: 'Poto Marble Queen',
	epipremnum_neon: 'Poto neón',
	epipremnum_pinnatum: 'Poto Cebu Blue',
	scindapsus_pictus: 'Poto satinado',
	syngonium_podophyllum: 'Singonio',
	philodendron_hederaceum: 'Filodendro de corazón',
	philodendron_brasil: 'Filodendro Brasil',
	zamioculcas_zamiifolia: 'Zamioculca',
	spathiphyllum_wallisii: 'Espatifilo',
	aglaonema_commutatum: 'Aglaonema',
	dieffenbachia_seguine: 'Diefenbaquia',
	caladium_bicolor: 'Caladio',
	anthurium_andraeanum: 'Anturio rojo',
	chamaedorea_elegans: 'Palmera de salón',
	howea_forsteriana: 'Kentia',
	dypsis_lutescens: 'Palmera areca',
	rhapis_excelsa: 'Palmera china',
	phoenix_roebelenii: 'Palmera enana',
	nephrolepis_exaltata: 'Helecho de Boston',
	adiantum_raddianum: 'Culantrillo',
	asplenium_nidus: 'Nido de ave',
	platycerium_bifurcatum: 'Cuerno de alce',
	phlebodium_aureum: 'Helecho azul',
	asparagus_setaceus: 'Esparraguera',
	dracaena_trifasciata: 'Sansevieria',
	dracaena_laurentii: 'Sansevieria Laurentii',
	dracaena_fragrans: 'Palo de Brasil',
	dracaena_reflexa: 'Canción de la India',
	dracaena_marginata: 'Drácena marginata',
	chlorophytum_comosum: 'Cinta',
	ficus_elastica: 'Ficus de goma',
	ficus_tineke: 'Ficus Tineke',
	ficus_lyrata: 'Ficus lira',
	ficus_benjamina: 'Ficus benjamina',
	strelitzia_reginae: 'Ave del paraíso',
	pachira_aquatica: 'Pachira',
	heptapleurum_arboricola: 'Cheflera',
	goeppertia_orbifolia: 'Calathea orbifolia',
	goeppertia_insignis: 'Calathea cascabel',
	maranta_leuconeura: 'Maranta',
	begonia_maculata: 'Begonia maculata',
	pilea_peperomioides: 'Pilea',
	peperomia_argyreia: 'Peperomia sandía',
	tradescantia_zebrina: 'Tradescantia',
	hoya_carnosa: 'Flor de cera',
	hedera_helix: 'Hiedra',
	aloe_vera: 'Aloe vera',
	crassula_ovata: 'Planta de jade',
	echeveria_elegans: 'Echeveria',
	haworthiopsis_attenuata: 'Haworthia cebra',
	phalaenopsis_amabilis: 'Orquídea',
	streptocarpus_ionanthus: 'Violeta africana',
	...Object.fromEntries(Object.entries(orchids).map(([name, { es }]) => [name, es])),
}

// --- Texturas
const speckled = (size, colors, seed = 1) => { const i = new Image(size, size); for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) i.set(x, y, colors[(x * 7 + y * 13 + x * y * seed) % colors.length]); return i }
const levels = p => p.unstable ? [0, 1, 2] : [1]
const stems = {}
const stemTexture = color => stems[color] ??= (() => {
	const n = color.slice(1), c = [1, 3, 5].map(i => parseInt(color.slice(i, i + 2), 16)), shade = k => c.map(v => Math.min(255, Math.round(v * k)))
	texture(`block/stem_${n}`, vanilla(speckled(16, [c, shade(0.88), shade(1.08), c, shade(0.94)])))
	return own(`block/stem_${n}`)
})()
const blooms = { // espata, espadice, fruto verde, fruto maduro y, si no es una espata, la forma
	monstera: ['#f2ecd0', '#e8dfa0', '#6f9a4a', '#c9c65a'], philodendron: ['#c96a6a', '#f3ead6', '#8fa860', '#e0a05a'],
	anthurium: ['#9aa65a', '#7a4f86', '#6f8a4a', '#e2762f'], alocasia: ['#dfe8c4', '#f2edd8', '#6a9448', '#cf3b2b'], epipremnum: ['#e6e2a6', '#d8c870', '#7a9a4a', '#d9843a'],
	aroid: ['#e9efd2', '#efe3a8', '#7a9a4a', '#d9643a'], white: ['#f8f8ee', '#f1ecc0', '#7a9a4a', '#c9b45a'], red: ['#d93a2c', '#f4dc8a', '#8fa060', '#d9843a'],
	palm: ['#efd98a', '#d8b45a', '#6f9a4a', '#a8402e', 'spray'], fern: ['#f2f2e6', '#e6e2c0', '#6f9a4a', '#5a2a3a', 'spray'], dracaena: ['#f4f0dc', '#e2d8a8', '#7a9a4a', '#e08a2e', 'spray'],
	tree: ['#f3efe0', '#e6d27a', '#7a9a4a', '#8a3a4a', 'spray'], leafy: ['#f7dfe6', '#efc75a', '#8aa860', '#b06a4a', 'star'], trailing: ['#f3c6d6', '#c2476a', '#7a9a4a', '#3a3450', 'star'],
	succulent: ['#f08a4a', '#f3c65a', '#8aa860', '#a86a3a', 'spray'], flower: ['#e6a4dc', '#f5d84a', '#8aa860', '#b08a4a', 'star'],
}
const shades = (color, ...ks) => { const c = [1, 3, 5].map(i => parseInt(color.slice(i, i + 2), 16)); return ks.map(k => c.map(v => Math.min(255, Math.round(v * k)))) }
const flowerArt = {}
for (const [kind, [spathe, spadix, unripe, ripe, shape = 'flower']] of Object.entries(blooms)) {
	const [a, b] = shades(spathe, 1, 0.8), [y] = shades(spadix, 1), berry = color => { const [x, y, z] = shades(color, 1.12, 1, 0.78); return { x, y, z } }
	for (const [state, art] of Object.entries({ flower: bloom(shape, { a, b, y }), pollinated: bloom('fruit', berry(unripe)), fruit: bloom('fruit', berry(ripe)) })) {
		flowerArt[`${kind}_${state}`] = vanilla(art, { petals: true })
		texture(`block/${kind}_${state}`, flowerArt[`${kind}_${state}`])
	}
}
// Las orquideas llevan cada una su vara, que sale de la tierra.
const sprays = Object.keys(plants).filter(name => plants[name].group === 'orchid')
for (const name of sprays) { plants[name].bloom = name; for (const state of ['flower', 'pollinated', 'fruit']) texture(`block/${name}/${state}`, vanilla(orchidBloom(name, state), { petals: true })) }
for (const state of ['flower', 'pollinated', 'fruit']) texture(`block/paradise_${state}`, vanilla(paradise(state), { petals: true }))
const draw = (rows, colors, size = 16) => { const i = new Image(size, size); rows.forEach((row, y) => [...row].forEach((ch, x) => colors[ch] && i.set(x, y, colors[ch]))); return i }
texture('item/pollen', draw(['', '', '', '.......o', '......oyo..o', '.....oyyyo.yo', '..o..oyyyyo', '.oyo.oywyyyo', '..o.oyywwyyo', '...oyyyyyyyyo', '..oyywyyyyoyyo', '..oyyyyyoyyyyo', '...oooyyyyyoo', '......ooooo'], { o: '#b98a22', y: '#efcf4a', w: '#fbefa0' }))
texture('item/watering_can', can.flat); texture('item/watering_can_3d', can.skin)
const bottled = (body, light, dark) => draw(['', '......bbb', '......bbb', '......ggg', '......g.g', '.....g...g', '....gllllgg', '...glwllcccg', '...glwlccccg', '...glllcccdg', '...gllccccdg', '...glcccccdg', '....gcccddg', '.....ggggg'], { b: '#8a6443', g: '#a9c4cf', w: '#ffffff', l: light, c: body, d: dark })
texture('item/plant_meter', draw(['', '....kkkkkkk', '...kcccccccm', '...kcwwwwwcm', '...kcwwrwgcm', '...kcwrwwgcm', '...kcwwkwwcm', '...kcccccccm', '....mmmmmmm', '......ks', '......ks', '......ks', '......ks', '......ks', '.......k'], { k: '#5f3323', c: '#c4694a', m: '#7d3d2a', w: '#efe6cc', r: '#b8332c', g: '#5c9a3a', s: '#b9bcc0' }))
texture('gui/potting_table', pottingArt)
for (const [name, image] of Object.entries(pottingItems)) texture(`item/${name}`, image)
// El libro del medidor y sus fotos, que hace tools/photos.mjs. Las fotos se suavizan al ampliarlas.
texture('gui/plant_book', bookArt)
mkdirSync(`${ROOT}assets/${ID}/textures/gui/photo`, { recursive: true })
for (const name of [...Object.keys(plants).flatMap(name => [name + '_home', name + '_wild']), ...['thirst', 'sunburn', 'pale', 'bugs', 'cups', 'pots'].map(name => `guide_${name}_home`)]) {
	const photo = `${ROOT}assets/${ID}/textures/gui/photo/${name}.png`
	copyFileSync(new URL(`./photos/${name}.png`, import.meta.url), photo)
	writeFileSync(photo + '.mcmeta', '{"texture": {"blur": true, "clamp": true}}\n')
}
texture('item/guide', draw(['', '...kkkkkkkkk', '..kgggggggggk', '..kgggwggwggk', '..kggwwggwwgk', '..kgwwwwwwwgk', '..kggwwwwwggk', '..kgwwwwwwwgk', '..kggwwwwwggk', '..kgggwwwgggk', '..kggggwggggk', '..kgggggggggk', '..kkkkkkkkkkk', '..kppppppppk', '...kkkkkkkkkk'], { k: '#1d3a22', g: '#357a3c', w: '#a9d977', p: '#efe6cc' }))
texture('item/album', draw(['', '...kkkkkkkkk', '..kddbbbbbbbk', '..kdbbbbbbbbk', '..kdbwwwwwwbk', '..kdbwssssgbk', '..kdbwsgsggbk', '..kdbwggGggbk', '..kdbwgGgGgbk', '..kdbwwwwwwbk', '..kdbbbbbbbbk', '..kdbbyyyybbk', '..kkkkkkkkkkk', '..kppppppppk', '...kkkkkkkkkk'], { k: '#4a2416', b: '#a4552f', d: '#7d3d22', w: '#fffdf5', s: '#9fd0e0', g: '#357a3c', G: '#8fc95c', y: '#e3b94e', p: '#efe6cc' }))
texture('item/soap', bottled('#d9c873', '#f0e6a8', '#b39c4c'))
// El icono del rincon acogedor: un corazon con dos hojitas.
texture('mob_effect/cozy', draw(['', '......gg...gg', '.....gLLg.gLLg', '.....gLLLgLLLg', '......gggggggg', '...rrrr..g.rrrr', '..rppppr.grppppr', '..rpwpppprpppppr', '..rpppppppppppdr', '..rpppppppppppdr', '...rppppppppddr', '....rppppppddr', '.....rppppddr', '......rppddr', '.......rddr', '........rr'].map(row => row.padEnd(18, '.')), { g: '#3f6b2a', L: '#7fae4a', r: '#7a2630', p: '#e0596b', w: '#ffd3d8', d: '#b23c50' }, 18))
// La mariposa del rincon acogedor, blanca porque el color se lo pone el juego: con las alas abiertas y a medio cerrar.
const wings = { w: '#ffffff', s: '#c8c8c8', k: '#4a4a4a' }
texture('particle/butterfly_0', draw(['', 'ww....ww', 'wsw..wsw', 'wwwkkwww', '.wwkkww.', '.wskksw.', '.ww..ww.'], wings, 8))
texture('particle/butterfly_1', draw(['', '..w..w..', '..ww.ww.', '..swkws.', '...wkw..', '...skw..', '...w.w..'], wings, 8))
asset('particles/butterfly', { textures: [own('butterfly_0'), own('butterfly_1')] })
const SEED_COLORS = { d: '#4a3520', b: '#8a6a3c', l: '#c4a066' }
const SEEDS = ['', '', '', '', '', '', '', '..dd', '.dbbd', '.dbld', '..dd..dd', '.....dbbd', '.dd..dbld..dd', 'dbbd..dd..dbbd', 'dbld......dbld', '.dd........dd']
texture('item/seeds', draw(['', '', '', '....dd', '...dbbd...dd', '...dbld..dbbd', '....dd...dbld', '..........dd', '......dd', '.....dbbd', '..dd.dbld..dd', '.dbbd.dd..dbbd', '.dbld.....dbld', '..dd.......dd'], SEED_COLORS))

// --- Modelos
const sheet = (from, to, sides) => ({ from, to, shade_direction_override: 'up', faces: Object.fromEntries(sides.map(f => [f, { uv: [0, 0, 16, 16], texture: '#bloom' }])) })
asset('models/block/bloom', { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, 4, 8], [16, 20, 8], ['north', 'south']), sheet([8, 4, 0], [8, 20, 16], ['east', 'west'])] })
const STEM = '#5f8f45'

for (const kind of Object.keys(blooms)) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/${kind}_${state}`, { parent: own('block/bloom'), textures: { bloom: own(`block/${kind}_${state}`) } })


// Las mismas, bajadas para entrar en una maceta pequena: PotBlock.SINK.
const SINK = 7
asset('models/block/low_bloom', { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, 4 - SINK, 8], [16, 20 - SINK, 8], ['north', 'south']), sheet([8, 4 - SINK, 0], [8, 20 - SINK, 16], ['east', 'west'])] })
// En una trepadora agarrada sale del tallo, que va pegado al soporte.
asset('models/block/held_bloom', { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, 1, 3.6], [16, 17, 3.6], ['north', 'south']), { ...sheet([8, 1, 0.6], [8, 17, 11.6], []), faces: { east: { uv: [16, 0, 5, 16], texture: '#bloom' }, west: { uv: [5, 0, 16, 16], texture: '#bloom' } } }] })
// Agarradas solo florecen las trepadoras.
const heldKinds = new Set(Object.values(plants).filter(p => ['climber', 'shingle'].includes(p.habit)).map(p => p.bloom ?? p.group))
for (const kind of Object.keys(blooms).filter(kind => heldKinds.has(kind))) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/held_${kind}_${state}`, { parent: own('block/held_bloom'), textures: { bloom: own(`block/${kind}_${state}`) } })
for (const [prefix, y] of [['', 0], ['low_', -SINK]]) {
	asset(`models/block/${prefix}spray`, { ambientocclusion: false, textures: { particle: '#bloom' }, elements: [sheet([0, y, 8], [16, y + 16, 8], ['north', 'south']), sheet([8, y, 0], [8, y + 16, 16], ['east', 'west'])] })
	for (const name of sprays) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/${prefix}${name}_${state}`, { parent: own(`block/${prefix}spray`), textures: { bloom: own(`block/${name}/${state}`) } })
}
for (const kind of Object.keys(blooms)) for (const state of ['flower', 'pollinated', 'fruit']) asset(`models/block/low_${kind}_${state}`, { parent: own('block/low_bloom'), textures: { bloom: own(`block/${kind}_${state}`) } })

/** El dibujo sano con los colores de vanilla. En estas, lo blanco son flores. */
const PETALS = ['spathiphyllum_wallisii', 'anthurium_andraeanum', 'phalaenopsis_amabilis', 'streptocarpus_ionanthus', ...Object.keys(orchids)]
const colored = (name, image, light) => vanilla(image, { petals: PETALS.includes(name), light })
const opaque = (image, x, y) => image.data[(y * image.width + x) * 4 + 3] > 0
/** Lo que ocupa el dibujo: [x0, y0, x1, y1], o nada si esta vacio. */
function bounds(image) {
	let box
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) if (opaque(image, x, y)) box = box ? [Math.min(box[0], x), box[1], Math.max(box[2], x + 1), y + 1] : [x, y, x + 1, y + 1]
	return box
}
/** Las hojas miran a la derecha del tallo, que el modelo las gira. */
function facingRight(image) {
	const [x0, , x1] = bounds(image)
	if (x0 + x1 >= image.width) return image
	const out = new Image(image.width, image.height)
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) { const i = (y * image.width + x) * 4; if (image.data[i + 3]) out.set(image.width - 1 - x, y, [...image.data.subarray(i, i + 3)]) }
	return out
}
/** Dibujos distintos de hoja por edad, y como mucho cuantos se miran para elegirlos. */
const PIECES = [2, 3, 4, 6], LIGHT = [1, 0.92, 1.06]
/** La planta desmontada: por edad, sus hojas sueltas y su tallo o tronco. */
function apart(name, level) {
	const draw = only => { piece.only = only; const drawn = (leafy[name] ?? sprites[name])(level); piece.only = null; return drawn }
	const stem = draw(-1), kinds = { free: [[], [], [], []], ...(stem.held && { held: [[], [], [], []] }) }
	for (let i = 0; i < 10; i++) {
		const drawn = draw(i)
		for (const [kind, ages] of Object.entries(kinds)) ages.forEach((found, age) => {
			const image = drawn[kind][age]
			if (image && bounds(image) && found.length < PIECES[age]) found.push(colored(name, kind === 'free' ? facingRight(image) : image, LIGHT[i % 3]))
		})
	}
	const trunk = kind => stem[kind]?.map(image => image && bounds(image) ? colored(name, image) : null)
	return { ...kinds, trunk: trunk('free'), stem: trunk('held') }
}
// El tronco: dos planos cruzados, con el eje en el centro porque las hojas giran a su alrededor.
for (const [prefix, drop] of [['', 0], ['low_', SINK]]) for (const size of [16, 32]) asset(`models/block/${prefix}trunk_${size}`, { ambientocclusion: false, textures: { particle: '#trunk' }, elements: [38, -52].map(angle => ({
	from: [8 - size / 2, -drop, 8], to: [8 + size / 2, size - drop, 8], shade_direction_override: 'up', rotation: { origin: [8, 8, 8], axis: 'y', angle: angle < -45 ? angle + 90 : angle }, ...(angle < -45 && { from: [8, -drop, 8 - size / 2], to: [8, size - drop, 8 + size / 2] }),
	faces: Object.fromEntries((angle < -45 ? ['east', 'west'] : ['north', 'south']).map(f => [f, { uv: [0, 0, 16, 16], texture: '#trunk' }])),
})) })
/** Lo que ocupa cada dibujo de las plantas, para dibujarlas y para la caja a la que se apunta: PlantDrawing. */
const drawings = {}
function drawing(p, climbs, { trunk, stem, ...leaves }) {
	const none = [16, 0, 0, 0, 0], spray = p.group === 'orchid', kind = p.bloom ?? p.group
	const flowers = up => ['flower', 'pollinated', 'fruit'].map(state => {
		const image = p.bloom === 'paradise' ? paradise(state) : spray ? orchidBloom(p.bloom, state) : flowerArt[`${kind}_${state}`], [x0, y0, x1, y1] = bounds(image)
		return [image.width, x0, y0 - up, x1, y1 - up]
	})
	const whole = found => [0, 1, 2, 3].map(age => found?.[age] ?? none)
	return { flat: p.habit === 'shingle', ...leaves, trunk: whole(trunk), ...(climbs && { stem: whole(stem) }), bloom: flowers(p.bloom === 'paradise' || spray ? 0 : 4), ...(climbs && { held_bloom: flowers(1) }) }
}
/** El tallo es un modelo normal; las hojas las pone una a una LeavesModel, que lee de la planta cuantas y cuales tiene. */
/** Las semillas llevan al lado una hoja de su planta: la mas grande que cabe entera, para reconocerlas de un vistazo.
 * Las orquideas, que tienen todas la misma hoja, llevan sus flores: el trozo de vara que mas tiene. */
function seeds(name, p) {
	const image = draw(SEEDS, SEED_COLORS), room = 11
	const size = leaf => { const [x0, y0, x1, y1] = bounds(leaf); return [x1 - x0, y1 - y0] }
	const filled = leaf => leaf.data.filter((v, i) => i % 4 === 3 && v).length
	const all = apart(name, p.unstable ? 1 : undefined).free.flat()
	const flowers = () => {
		const spray = vanilla(orchidBloom(name, 'flower'), { petals: true }), crops = []
		for (let top = 0; top <= 16 - room; top++) for (let left = 0; left <= 16 - room; left++) {
			const crop = new Image(room, room)
			for (let y = 0; y < room; y++) for (let x = 0; x < room; x++) { const at = ((top + y) * 16 + left + x) * 4; if (spray.data[at + 3]) crop.set(x, y, [...spray.data.slice(at, at + 3)]) }
			crops.push(crop)
		}
		return crops.sort((a, b) => filled(b) - filled(a))[0]
	}
	const fit = p.group === 'orchid' && name !== 'ludisia_discolor' ? flowers() : all.filter(leaf => size(leaf).every(side => side <= room)).sort((a, b) => filled(b) - filled(a))[0]
	if (!fit) throw new Error('Sin hoja para las semillas: ' + name)
	const [x0, y0, x1] = bounds(fit)
	for (let y = 0; y < room; y++) for (let x = x0; x < x1; x++) {
		const at = ((y0 + y) * fit.width + x) * 4
		if (y0 + y < fit.height && fit.data[at + 3]) image.set(16 - x1 + x, y, [...fit.data.slice(at, at + 3)])
	}
	texture(`item/seeds/${name}`, image)
	asset(`models/item/seeds/${name}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`item/seeds/${name}`) } })
}
/** El icono del mod, el que sale en la lista de mods: una hoja de monstera de frente, mitad verde y mitad crema. */
const ICON = [ // Media hoja, del nervio hacia fuera.
	'..####..', '.#######', '########', '###.####', '###.....', '########', '########', '##.#####', '####....', '#######.', '#######.', '##.###..', '###.....', '#####...', '####....', '##......', '#.......']
function icon() {
	const size = 24, zoom = 8, middle = 11, top = 3, image = new Image(size * zoom, size * zoom), leaf = {}
	ICON.forEach((row, y) => [...row].forEach((ch, i) => {
		if (ch === '#') [-1, 1].forEach((side, k) => { const vein = (y + 1) % 4 === 2 && i < 5, edge = row[i + 1] !== '#'; leaf[[middle + side * (i + 1), top + y + Math.floor(i / 3)]] = (k ? ['#f3ecc4', '#dccf97', '#c9b978'] : ['#5fa544', '#3f8536', '#2f6b2f'])[vein ? 0 : edge ? 2 : 1] })
	}))
	for (let y = 1; y < top + ICON.length + 1; y++) leaf[[middle, y]] = y < top + 2 ? '#4c7a35' : '#a9cf72'
	for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) {
		if (Math.min(x, size - 1 - x) + Math.min(y, size - 1 - y) < 2) continue
		const far = Math.hypot(x - 11.5, y - 11.5), color = leaf[[x, y]] ?? (leaf[[x - 1, y - 1]] ? '#12251a' : far < 7 ? '#35664a' : far < 11 ? '#2c573f' : '#244934')
		for (let v = 0; v < zoom; v++) for (let u = 0; u < zoom; u++) image.set(x * zoom + u, y * zoom + v, color)
	}
	image.save(`${ROOT}assets/${ID}/icon.png`)
}
function vanillaLook(name, p) {
	const climbs = p.habit === 'climber' || p.habit === 'shingle', parts = [], boxes = {}
	for (const level of levels(p)) {
		const plant = apart(name, p.unstable ? level : undefined), icon = sprites[name](p.unstable ? level : undefined).free, tail = p.unstable ? `_${level}` : ''
		texture(`block/${name}/free_2${tail}`, colored(name, icon[2]))
		for (const look of looks) if (look === 'healthy' || name === 'monstera_deliciosa') texture(`block/${name}/free_3${tail}${look === 'healthy' ? '' : '_' + look}`, withLook(colored(name, icon[3]), look, Image, true))
		asset(`models/item/${name}${tail}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`block/${name}/free_2${tail}`) } })
		for (const look of looks) {
			const suffix = tail + (look === 'healthy' ? '' : `_${look}`)
			for (const kind of climbs ? ['free', 'held'] : ['free']) plant[kind].forEach((images, age) => images.forEach((image, i) => {
				const worn = withLook(image, look, Image, kind === 'free'), box = bounds(worn), at = ((boxes[kind] ??= [])[age] ??= [])
				texture(`block/${name}/${kind}_${age}_${i}${suffix}`, worn)
				if (look === 'healthy') texture(`block/${name}/${kind}_${age}_${i}${suffix}_tender`, tender(worn))
				at[i] = at[i] ? [image.width, ...[0, 1].map(k => Math.min(at[i][k + 1], box[k])), ...[2, 3].map(k => Math.max(at[i][k + 1], box[k]))] : [image.width, ...box]
			}))
			for (const age of [0, 1, 2, 3]) {
				const when = { age: String(age), look, ...(p.unstable && { variegation: String(level) }) }, trunk = plant.trunk[age]
				if (trunk) {
					(boxes.trunk ??= [])[age] = [trunk.width, ...bounds(trunk)]
					const path = `block/${name}/trunk_${age}${suffix}`
					texture(path, withLook(trunk, look, Image, false, true))
					for (const low of [false, true]) { const model = low ? path.replace('trunk', 'low_trunk') : path; asset('models/' + model, { parent: own(`block/${low ? 'low_' : ''}trunk_${trunk.width}`), textures: { trunk: own(path) } }); parts.push({ when: { ...when, sunk: String(low), ...(climbs && !low && { support: 'none' }) }, apply: { model: own(model) } }) }
				}
				if (!climbs) continue
				if (plant.stem[age]) (boxes.stem ??= [])[age] = [plant.stem[age].width, ...bounds(plant.stem[age])]
				const image = plant.stem[age], big = image.width === 32, [x0, x1, v] = big ? [-8, 24, 8] : [0, 16, 16], path = `block/${name}/stem_${age}${suffix}`
				texture(path, withLook(image, look, Image, false, true))
				asset('models/' + path, { ambientocclusion: false, textures: { particle: own(path), front: own(path) }, elements: [
					{ from: [x0, 0, 1], to: [x1, 16, 1], shade_direction_override: 'up', faces: { south: { uv: [0, 0, 16, v], texture: '#front' }, north: { uv: [16, 0, 0, v], texture: '#front' } } },
					// De perfil, el mismo tallo.
					{ from: [8, 0, 0], to: [8, 16, 2], shade_direction_override: 'up', faces: Object.fromEntries(['east', 'west'].map(f => [f, { uv: big ? [7.5, 0, 8.5, 8] : [7, 0, 9, 16], texture: '#front' }])) },
				] })
				for (const [side, y] of Object.entries(TURNS)) parts.push({ when: { ...when, support: side }, apply: turned(own(path), y) })
			}
		}
	}
	parts.unshift({ apply: { 'fabric:type': own('leaves'), plant: own(name), variegated: !!p.unstable, ...(climbs && { roots: stemTexture(p.stem ?? STEM) }), ...(p.bloom === 'paradise' && { flower: own('block/paradise') }) } })
	drawings[name] = drawing(p, climbs, boxes)
	// La flor del ave del paraiso, tan grande como la planta, la pone LeavesModel.
	for (const state of p.bloom === 'paradise' ? [] : ['flower', 'pollinated', 'fruit']) {
		const kind = `${p.bloom ?? p.group}_${state}`
		for (const low of [false, true]) parts.push({ when: { bloom: state, sunk: String(low), ...(climbs && !low && { support: 'none' }) }, apply: [0, 90, 180, 270].map(y => turned(own(`block/${low ? 'low_' : ''}${kind}`), y)) })
		if (climbs) for (const [side, y] of Object.entries(TURNS)) parts.push({ when: { bloom: state, support: side }, apply: turned(own(`block/held_${kind}`), y) })
	}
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
	seeds(name, p)
}
asset('drawings', drawings)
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
/** Lo de dentro de una maceta, un pelo por encima de la tierra que lleva dibujada; PLAIN deja ver esa. */
for (const [name, image] of [['empty', hollow], ...Object.entries(fills)]) {
	texture(`block/pot/fill_${name}`, image)
	for (const [size, from, to, y] of [['small', 4, 12, 9.02], ['tall', 4, 12, 16.02], ['large', 2, 14, 16.02]]) asset(`models/block/fill_${size}_${name}`, { textures: { fill: own(`block/pot/fill_${name}`), particle: '#fill' }, elements: [{ from: [from, y, from], to: [to, y, to], faces: { up: { uv: [from, from, to, to], texture: '#fill' } } }] })
}
const filled = (name, size) => asset(`blockstates/${name}`, { multipart: [{ apply: { model: own(`block/${name}`) } }, ...['empty', ...Object.keys(fills)].map(fill => ({ when: { fill }, apply: { model: own(`block/fill_${size}_${fill}`) } }))] })
for (const name of ['moss_pole', 'planter']) {
	if (name === 'planter') filled(name, 'large')
	else asset(`blockstates/${name}`, { variants: { '': { model: own(`block/${name}`) } } })
	data(`loot_table/blocks/${name}`, { type: 'minecraft:block', pools: [{ rolls: 1, entries: [drop(own(name))] }] })
}
asset('models/item/moss_pole', { parent: 'minecraft:block/block', textures: { moss: 'minecraft:block/moss_block', particle: '#moss' }, elements: [cube([6, 0, 6], [10, 16, 10], '#moss')] })
asset('items/moss_pole', { model: { type: 'minecraft:model', model: own('item/moss_pole') } })
asset('items/planter', { model: { type: 'minecraft:model', model: own('block/planter') } })
asset('models/item/watering_can', { parent: 'minecraft:item/generated', textures: { layer0: own('item/watering_can') } }); asset('models/item/watering_can_in_hand', can.model)
asset('items/watering_can', { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: ['gui'], model: { type: 'minecraft:model', model: own('item/watering_can') } }], fallback: { type: 'minecraft:model', model: own('item/watering_can_in_hand') } } })
icon()
{ const model = name => ({ type: 'minecraft:model', model: own(`item/${name}`) }); asset('models/item/seeds', { parent: 'minecraft:item/generated', textures: { layer0: own('item/seeds') } }); asset('items/seeds', { model: { type: 'minecraft:select', property: 'minecraft:component', component: own('variety'), cases: Object.keys(plants).map(name => ({ when: name, model: model(`seeds/${name}`) })), fallback: model('seeds') } }) }
for (const name of ['pollen', 'soap', 'guide', 'album', 'plant_meter', 'bark', 'perlite']) { asset(`models/item/${name}`, { parent: 'minecraft:item/generated', textures: { layer0: own(`item/${name}`) } }); asset(`items/${name}`, { model: { type: 'minecraft:model', model: own(`item/${name}`) } }) }

// El deposito de riego: cobre, cristal y dentro el agua que quede, en cuatro alturas.
const tank = new Image(16, 16), tankWater = new Image(16, 16)
for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
	const edge = x === 4 || x === 11, shine = x === 6 && y > 4 && y < 10 || x === 7 && y > 4 && y < 7
	tank.set(x, y, shine ? [255, 255, 255, 170] : edge ? [205, 226, 234, 190] : [214, 232, 240, 40])
	tankWater.set(x, y, (x * 5 + y * 3) % 11 === 0 ? '#5f93e0' : (x * 3 + y * 7) % 13 === 0 ? '#3a69bd' : '#4a7fd6')
}
texture('block/drip_tank_glass', tank); texture('block/drip_tank_water', tankWater)
for (let level = 0; level < 5; level++) asset(`models/block/drip_tank_${level}`, { parent: 'minecraft:block/block', textures: { copper: 'minecraft:block/copper_block', glass: own('block/drip_tank_glass'), water: own('block/drip_tank_water'), particle: '#copper' }, elements: [
	cube([3, 0, 3], [13, 2, 13], '#copper'), cube([3, 12, 3], [13, 14, 13], '#copper'), cube([6, 14, 6], [10, 15, 10], '#copper'),
	...(level ? [cube([4.5, 2, 4.5], [11.5, 2 + level * 2.25, 11.5], '#water')] : []),
	{ from: [4, 2, 4], to: [12, 12, 12], faces: Object.fromEntries(['north', 'south', 'east', 'west'].map(f => [f, { texture: '#glass' }])) },
] })
asset('blockstates/drip_tank', { variants: Object.fromEntries(Array.from({ length: 33 }, (_, water) => [`water=${water}`, { model: own(`block/drip_tank_${Math.ceil(water / 8)}`) }])) })
asset('items/drip_tank', { model: { type: 'minecraft:model', model: own('block/drip_tank_2') } })
data('loot_table/blocks/drip_tank', { type: 'minecraft:block', pools: [{ rolls: 1, entries: [drop(own('drip_tank'))] }] })

// La planta seca de las macetas; en las pequenas, 7 pixeles mas abajo, y 10 en el vasito.
for (const [model, down] of [['dead_plant', 0], ['low_dead_plant', 7], ['cup_dead_plant', 10]]) asset(`models/block/${model}`, { ambientocclusion: false, textures: { cross: 'minecraft:block/dead_bush', particle: '#cross' }, elements: [
	{ from: [0.8, -down, 8], to: [15.2, 16 - down, 8], rotation: { origin: [8, 8, 8], axis: 'y', angle: 45, rescale: true }, shade: false, faces: { north: { uv: [0, 0, 16, 16], texture: '#cross' }, south: { uv: [0, 0, 16, 16], texture: '#cross' } } },
	{ from: [8, -down, 0.8], to: [8, 16 - down, 15.2], rotation: { origin: [8, 8, 8], axis: 'y', angle: 45, rescale: true }, shade: false, faces: { west: { uv: [0, 0, 16, 16], texture: '#cross' }, east: { uv: [0, 0, 16, 16], texture: '#cross' } } },
] })
asset('blockstates/dead_plant', { variants: { 'cup=false,sunk=false': { model: own('block/dead_plant') }, 'cup=false,sunk=true': { model: own('block/low_dead_plant') }, 'cup=true': { model: own('block/cup_dead_plant') } } })
data('loot_table/blocks/dead_plant', { type: 'minecraft:block', pools: [{ rolls: { type: 'minecraft:uniform', min: 0, max: 2 }, entries: [drop('minecraft:stick')] }] })

// Macetas bonitas
const itself = name => { asset(`items/${name}`, { model: { type: 'minecraft:model', model: own(`item/${name}`) } }); data(`loot_table/blocks/${name}`, { type: 'minecraft:block', pools: [{ rolls: 1, entries: [drop(own(name))] }] }) }
// En la mano y en el inventario, algo mas grandes y centradas.
const shown = { gui: { rotation: [30, 225, 0], translation: [0, 2.5, 0], scale: [0.9, 0.9, 0.9] }, ground: { translation: [0, 3, 0], scale: [0.4, 0.4, 0.4] }, fixed: { translation: [0, 3, 0], scale: [0.8, 0.8, 0.8] } }
for (const [name, pot] of Object.entries(pots)) {
	texture(`block/pot/${name}_side`, pot.side); texture(`block/pot/${name}_top`, pot.top)
	asset(`models/block/${name}`, { parent: 'minecraft:block/block', textures: { side: own(`block/pot/${name}_side`), top: own(`block/pot/${name}_top`), particle: '#side', ...(pot.wood && { wood: pot.wood }) }, elements: pot.elements })
	asset(`models/item/${name}`, { parent: own(`block/${name}`), ...(!pot.wood && { display: shown }) })
	filled(name, pot.wood ? 'tall' : 'small'); itself(name)
}
texture('block/pot/void', hollow)
roots.forEach((image, i) => texture(`block/pot/roots_${i}`, image))
for (const [fill, image] of Object.entries(fills)) [0, 1, 2, 3].forEach(i => texture(`block/pot/roots_${fill}_${i}`, rooted(i, image)))
for (const [name, pot] of Object.entries(clearPots)) {
	if (pot.texture) texture(`block/pot/${name}`, pot.texture)
	const outer = pot.wood ?? own(`block/pot/${name}`), model = image => ({ parent: 'minecraft:block/block', textures: { roots: own(`block/pot/${image}`), outer, particle: '#outer' }, elements: [pot.inner, ...pot.outer] })
	const inside = ['plain', ...Object.keys(fills)].flatMap(fill => roots.map((_, i) => [fill, i, fill === 'plain' ? `${i}` : `${fill}_${i}`]))
	for (const [, , image] of inside) asset(`models/block/${name}_${image}`, model(`roots_${image}`))
	asset(`models/block/${name}_empty`, pot.dark ? model('void') : { parent: 'minecraft:block/block', textures: { outer, particle: '#outer' }, elements: pot.outer })
	asset(`models/item/${name}`, { parent: own(`block/${name}_empty`), display: pot.scale ? { ...shown, gui: { ...shown.gui, translation: [0, 3.5, 0], scale: [pot.scale, pot.scale, pot.scale] } } : shown })
	asset(`blockstates/${name}`, { variants: Object.fromEntries([...inside.map(([fill, i, image]) => [`fill=${fill},roots=${i}`, { model: own(`block/${name}_${image}`) }]), ...roots.map((_, i) => [`fill=empty,roots=${i}`, { model: own(`block/${name}_empty`) }])]) })
	itself(name)
}
const allPots = [...Object.keys(clearPots), ...Object.keys(pots)]

// La mesa, el saquito de sustrato y la planta que se lleva en la mano: la maceta debajo y la planta encima.
for (const [part, model] of Object.entries(tables)) asset(`models/block/potting_table_${part}`, model)
asset('blockstates/potting_table', { variants: Object.fromEntries(Object.entries(TURNS).flatMap(([side, y]) => ['single', 'left', 'right'].map(part => [`facing=${side},part=${part}`, turned(own(`block/potting_table_${part}`), y)]))) })
asset('models/item/potting_table', { parent: own('block/potting_table_whole'), display: { gui: { rotation: [30, 205, 0], translation: [0, -0.5, 0], scale: [0.46, 0.46, 0.46] }, firstperson_righthand: { rotation: [0, 205, 0], translation: [0, 0, 0], scale: [0.3, 0.3, 0.3] }, fixed: { rotation: [0, 180, 0], scale: [0.45, 0.45, 0.45] } } })
itself('potting_table')
data('loot_table/blocks/potting_table', { type: 'minecraft:block', pools: [{ rolls: 1, condition: { type: 'minecraft:survives_explosion' }, entries: ['single', 'left'].map(part => drop(own('potting_table'), { condition: { type: 'minecraft:match_block', blocks: own('potting_table'), state: { part } } })) }] })
asset('models/item/substrate', { parent: 'minecraft:item/generated', textures: { layer0: own('item/substrate_bag'), layer1: own('item/substrate_fill') } })
asset('items/substrate', { model: { type: 'minecraft:model', model: own('item/substrate'), tints: [{ type: 'minecraft:constant', value: -1 }, { type: 'minecraft:custom_model_data', index: 0, default: 0x523828 }] } })
/** En la mano las dos piezas llevan la misma escala, para que encajen. */
const hand = (lift, scale) => ({ firstperson_righthand: { rotation: [0, 25, 0], translation: [0, 1 + lift, 0], scale: [scale, scale, scale] }, thirdperson_righthand: { rotation: [0, 0, 0], translation: [0, 3 + lift, 1], scale: [scale, scale, scale] } })
const low = { ...hand(0, 0.4), gui: { rotation: [30, 225, 0], translation: [0, -2.5, 0], scale: [0.62, 0.62, 0.62] }, ground: { translation: [0, 1, 0], scale: [0.35, 0.35, 0.35] }, fixed: { translation: [0, -2, 0], scale: [0.6, 0.6, 0.6] } }
const high = { ...hand(4.5, 0.55), gui: { translation: [0, 3, 0], scale: [0.8, 0.8, 0.8] }, ground: { translation: [0, 5, 0], scale: [0.4, 0.4, 0.4] }, fixed: { translation: [0, 4, 0], scale: [0.7, 0.7, 0.7] } }
/** El vasito, mas arriba, para que la planta le llegue. */
const raised = lift => Object.fromEntries(Object.entries(low).map(([place, t]) => [place, { ...t, translation: [t.translation[0], t.translation[1] + lift * t.scale[1], t.translation[2]] }]))
for (const name of ['planter', ...allPots]) asset(`models/item/held/${name}`, { parent: own(`block/${clearPots[name] ? `${name}_1` : name}`), display: clearPots[name]?.lift ? raised(clearPots[name].lift) : low })
asset('models/item/held/roots', { parent: 'minecraft:item/generated', textures: { layer0: own('item/roots') }, display: { firstperson_righthand: { rotation: [0, 25, 0], translation: [0, 4.5, 0], scale: [0.55, 0.55, 0.55] }, thirdperson_righthand: { translation: [0, 7.5, 1], scale: [0.55, 0.55, 0.55] } } })
for (const [name, p] of Object.entries(plants)) asset(`models/item/held/${name}`, { parent: own(`item/${name}${p.unstable ? '_1' : ''}`), display: high })
const picked = (index, names, fallback) => ({ type: 'minecraft:select', property: 'minecraft:custom_model_data', index, cases: names.map(name => ({ when: name, model: { type: 'minecraft:model', model: own(`item/held/${name}`) } })), fallback: { type: 'minecraft:model', model: own(`item/held/${fallback}`) } })
asset('items/planted', { model: { type: 'minecraft:composite', models: [picked(0, ['planter', ...allPots], 'roots'), picked(1, Object.keys(plants), 'monstera_deliciosa')] } })

function recipe(name, unlock, json) {
	data(`recipe/${name}`, json)
	data(`advancement/recipes/${name}`, { parent: 'minecraft:recipes/root', criteria: { has_ingredient: { trigger: 'minecraft:inventory_changed', conditions: { items: [{ items: unlock }] } }, has_the_recipe: { trigger: 'minecraft:recipe_unlocked', conditions: { recipes: own(name) } } }, requirements: [['has_the_recipe', 'has_ingredient']], rewards: { recipes: [own(name)] } })
}
recipe('moss_pole', 'minecraft:moss_block', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['M', 'S', 'M'], key: { M: 'minecraft:moss_block', S: 'minecraft:stick' }, result: { id: own('moss_pole'), count: 4 } })
recipe('planter', 'minecraft:brick', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['B B', 'BBB'], key: { B: 'minecraft:brick' }, result: { id: own('planter') } })
recipe('plant_meter', 'minecraft:copper_ingot', { type: 'minecraft:crafting_shaped', category: 'equipment', pattern: ['C', 'R', 'S'], key: { C: 'minecraft:copper_ingot', R: 'minecraft:redstone', S: 'minecraft:stick' }, result: { id: own('plant_meter') } })
recipe('watering_can', 'minecraft:iron_ingot', { type: 'minecraft:crafting_shaped', category: 'equipment', pattern: ['  I', 'IB '], key: { I: 'minecraft:iron_ingot', B: 'minecraft:bucket' }, result: { id: own('watering_can') } })
const shapeless = (name, ingredients) => recipe(name, ingredients[0], { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients, result: { id: own(name) } })
recipe('clear_cup', 'minecraft:glass_pane', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['G G', ' G '], key: { G: 'minecraft:glass_pane' }, result: { id: own('clear_cup'), count: 4 } })
recipe('orchid_pot', 'minecraft:glass_pane', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['G G', 'GGG'], key: { G: 'minecraft:glass_pane' }, result: { id: own('orchid_pot'), count: 2 } })
shapeless('orchid_ceramic_pot', [own('white_pot'), 'minecraft:flint'])
recipe('orchid_basket', 'minecraft:string', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: [' T ', 'S S', 'SSS'], key: { T: 'minecraft:string', S: 'minecraft:stick' }, result: { id: own('orchid_basket') } })
shapeless('terracotta_pot', ['minecraft:flower_pot'])
for (const [name, pot] of Object.entries(pots)) if (pot.dye) shapeless(name, ['#araceae:dyeable_pots', `minecraft:${pot.dye}_dye`])
// Los premios no se fabrican, pero se copian: el que tienes y una de barro dan dos.
for (const [name, pot] of Object.entries(pots)) if (pot.prize) recipe(name, own(name), { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: [own(name), pot.prize === 'complete' ? 'minecraft:gold_ingot' : own('terracotta_pot'), ...(pot.prize === 'complete' ? [own('terracotta_pot')] : [])], result: { id: own(name), count: 2 } })
shapeless('face_pot', [own('white_pot'), 'minecraft:ink_sac']); shapeless('leaf_pot', [own('white_pot'), 'minecraft:vine']); shapeless('tile_pot', [own('white_pot'), 'minecraft:lapis_lazuli'])
recipe('basket_pot', 'minecraft:bamboo', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: ['B B', 'BBB'], key: { B: 'minecraft:bamboo' }, result: { id: own('basket_pot') } })
recipe('stand_pot', own('white_pot'), { type: 'minecraft:crafting_shaped', category: 'misc', pattern: [' P ', 'S S'], key: { P: own('white_pot'), S: 'minecraft:stick' }, result: { id: own('stand_pot') } })
recipe('potting_table', 'minecraft:flower_pot', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: [' F ', 'PPP', 'S S'], key: { F: 'minecraft:flower_pot', P: '#minecraft:planks', S: 'minecraft:stick' }, result: { id: own('potting_table') } })
recipe('bark', '#minecraft:logs', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['#minecraft:logs'], result: { id: own('bark'), count: 4 } })
recipe('perlite', 'minecraft:gravel', { type: 'minecraft:smelting', category: 'misc', cookingtime: 200, experience: 0.1, ingredient: 'minecraft:gravel', result: { id: own('perlite') } })
// Jabon potasico: potasa y aceite.
recipe('soap', 'minecraft:glass_bottle', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['minecraft:glass_bottle', 'minecraft:charcoal', 'minecraft:wheat_seeds'], result: { id: own('soap') } })
recipe('drip_tank', 'minecraft:copper_ingot', { type: 'minecraft:crafting_shaped', category: 'misc', pattern: [' C ', 'GBG', ' C '], key: { C: 'minecraft:copper_ingot', G: 'minecraft:glass', B: 'minecraft:bucket' }, result: { id: own('drip_tank') } })
recipe('album', '#araceae:cuttings', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['minecraft:book', 'minecraft:paper', '#araceae:cuttings'], result: { id: own('album') } })
recipe('guide', '#araceae:cuttings', { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: ['minecraft:book', '#araceae:cuttings'], result: { id: own('guide') } })
// Cultivo in vitro: la unica forma de conseguir la Thai, como en la vida real.
recipe('monstera_deliciosa_thai', own('monstera_deliciosa'), { type: 'minecraft:crafting_shapeless', category: 'misc', ingredients: [own('monstera_deliciosa'), 'minecraft:glass_bottle', 'minecraft:sugar', 'minecraft:diamond'], result: { id: own('monstera_deliciosa_thai') } })

// --- Logros. Los del album los da Album.award, y con ellos las macetas de premio.
const goals = {}
function goal(name, parent, icon, [title, about], criteria, { frame, loot, hidden, any } = {}) {
	goals[name] = { title, about }
	data(`advancement/${name}`, { ...(parent && { parent: own(parent) }), criteria, ...(any && { requirements: [Object.keys(criteria)] }), display: { icon: { id: icon }, title: { translate: `advancements.araceae.${name}.title` }, description: { translate: `advancements.araceae.${name}.description` }, ...(frame && { frame }), ...(hidden && { hidden }), ...(!parent && { background: 'minecraft:gui/advancements/backgrounds/husbandry', show_toast: false, announce_to_chat: false }) }, ...(loot && { rewards: { loot: own(`advancement/${name}`) } }) })
	if (loot) data(`loot_table/advancement/${name}`, { type: 'minecraft:advancement_reward', pools: [{ rolls: 1, entries: [{ type: 'minecraft:item', name: loot }] }] })
}
const has = items => ({ has: { trigger: 'minecraft:inventory_changed', conditions: { items: [{ items }] } } }), given = { done: { trigger: 'minecraft:impossible' } }
// O el esqueje en la mano, o sembrarla: lo da SeedItem.
const hasOrSows = items => ({ ...has(items), sown: { trigger: 'minecraft:impossible' } })
const rests = amplifier => ({ rests: { trigger: 'minecraft:effects_changed', conditions: { effects: { [own('cozy')]: amplifier ? { amplifier: { min: amplifier } } : {} } } } })
goal('root', null, own('monstera_deliciosa'), [['Araceae', 'Araceae'], ['Get your first cutting', 'Consigue tu primer esqueje']], has('#' + own('cuttings')))
goal('substrate', 'root', own('potting_table'), [['Getting Your Hands Dirty', 'Manos en la tierra'], ['Mix a substrate at the potting table', 'Prepara un sustrato en la mesa']], has(own('substrate')))
goal('cozy', 'root', own('white_pot'), [['Home Sweet Home', 'Hogar, verde hogar'], ['Rest near 5 different plants of your own, all looking good', 'Descansa junto a 5 plantas tuyas distintas y con buena cara']], rests(0))
goal('butterflies', 'cozy', 'minecraft:oxeye_daisy', [['Visitors', 'Visitas'], ['Bring butterflies or fireflies with 10 different plants', 'Atrae mariposas o luciérnagas con 10 plantas distintas']], rests(1))
goal('greenhouse', 'butterflies', own('drip_tank'), [['Urban Jungle', 'Selva en casa'], ['Rest near 15 different plants', 'Descansa junto a 15 plantas distintas']], rests(2), { frame: 'goal' })
goal('variegated', 'root', own('monstera_deliciosa_albo'), [['Half and Half', 'Mitad y mitad'], ['Get an Albo, an Aurea or a Pink Princess', 'Consigue una Albo, una Aurea o una Pink Princess']], hasOrSows(Object.keys(plants).filter(name => plants[name].unstable).map(own)), { any: true })
goal('hybrid', 'root', own('philodendron_glorious'), [['Something New', 'Algo nuevo'], ['Get a hybrid: Glorious or Splendid', 'Consigue un híbrido: Glorious o Splendid']], hasOrSows([own('philodendron_glorious'), own('philodendron_splendid')]), { any: true })
goal('album/first', 'root', own('album'), [['Say Cheese', 'Sonríe'], ['Put a plant in your album', 'Guarda una planta en tu álbum']], given)
const memberOf = family => Object.keys(plants).filter(name => plants[name].group === family)
// En filas de tres: cada una cuelga de la anterior solo para que la pestana no sea una columna larguisima.
Object.keys(families).forEach((family, i, all) => {
	const [first] = memberOf(family), count = memberOf(family).length, group = guide['group.' + family]
	goal(`album/${family}`, i % 3 ? `album/${all[i - 1]}` : 'album/first', own(first), [group, count > 1 ? [`Have the whole family in your album: ${count} plants`, `Ten a toda la familia en el álbum: ${count} plantas`] : ['Have it in your album', 'Tenla en el álbum']], given, { loot: own(`album_${family}_pot`), frame: 'goal' })
})
goal('album/complete', 'album/first', own('golden_pot'), [['The Whole Collection', 'La colección completa'], [`Fill the album: all ${Object.keys(plants).length} plants`, `Llena el álbum: las ${Object.keys(plants).length} plantas`]], given, { loot: own('golden_pot'), frame: 'challenge' })

// --- Mundo
for (const [place, { biomes, every, cave, plants: here }] of Object.entries(places)) {
	data(`worldgen/feature/wild_${place}`, { type: own('wild_patch'), plants: Object.entries(here).map(([plant, [weight, ...rare]]) => ({ plant, weight, ...(rare.length && { rare }) })) })
	data(`worldgen/placed_feature/wild_${place}`, { feature: own(`wild_${place}`), placement: cave ? [
		{ type: 'minecraft:count', count: cave }, { type: 'minecraft:in_square' }, { type: 'minecraft:height_range', height: { type: 'minecraft:uniform', min_inclusive: { above_bottom: 0 }, max_inclusive: { absolute: 256 } } },
		{ type: 'minecraft:environment_scan', direction_of_search: 'down', max_steps: 12, allowed_search_condition: { type: 'minecraft:matching_block_tag', tag: 'minecraft:air' }, target_condition: { type: 'minecraft:solid' } },
		{ type: 'minecraft:offset', x: 0, y: 1, z: 0 }, { type: 'minecraft:biome' },
	] : [{ type: 'minecraft:rarity_filter', chance: every }, { type: 'minecraft:in_square' }, { type: 'minecraft:heightmap', heightmap: 'MOTION_BLOCKING_NO_LEAVES' }, { type: 'minecraft:biome' }] })
}
const tag = (path, values) => data(`tags/${path}`, { values })
// Dejan pasar la luz pero paran el sol: cristal tintado de color, alfombras y trampillas de toldo.
tag('block/shade', [...['white', 'light_gray', 'gray', 'black', 'brown', 'red', 'orange', 'yellow', 'lime', 'green', 'cyan', 'light_blue', 'blue', 'purple', 'magenta', 'pink'].map(color => `minecraft:${color}_stained_glass`), '#minecraft:wool_carpets', '#minecraft:trapdoors'])
for (const [place, { biomes }] of Object.entries(places)) tag(`worldgen/biome/wild_${place}`, biomes.map(biome => biome[0] === '#' ? biome : 'minecraft:' + biome))
if (/PLACES = List.of\((.*?)\)/.exec(readFileSync(new URL('../src/main/java/es/hinata/araceae/registry/ModWorldgen.java', import.meta.url), 'utf8'))[1].replaceAll('"', '') !== Object.keys(places).join(', ')) throw new Error('Los sitios de wild.mjs no son los de ModWorldgen')
for (const [kind, { uses, plants: sold }] of Object.entries(trader)) {
	for (const [name, count] of Object.entries(sold)) data(`villager_trade/wandering_trader/${name}`, { wants: { id: 'minecraft:emerald', count }, gives: { id: own(name) }, max_uses: uses, reputation_discount: 0.05 })
	write(`data/minecraft/tags/villager_trade/wandering_trader/${kind}.json`, { values: Object.keys(sold).map(name => own(`wandering_trader/${name}`)) })
}
for (const name of Object.keys(plants)) if (!homes[name]) throw new Error('No se sabe donde sale ' + name)
tag('worldgen/biome/humid', ['#minecraft:is_jungle', '#minecraft:is_river', '#minecraft:is_beach', 'minecraft:swamp', 'minecraft:mangrove_swamp', 'minecraft:lush_caves', 'minecraft:mushroom_fields'])
for (const [kind, values] of Object.entries({ soil: ['#minecraft:dirt'], bark: [own('bark')], moss: ['#minecraft:moss_blocks', 'minecraft:moss_carpet', 'minecraft:pale_moss_carpet', 'minecraft:vine'], perlite: [own('perlite')], charcoal: ['minecraft:charcoal'], sand: ['#minecraft:sand'] })) tag(`item/mix/${kind}`, values)
write('data/minecraft/tags/block/mineable/axe.json', { values: [own('potting_table')] })
tag('item/cuttings', Object.keys(plants).map(own))
tag('item/dyeable_pots', ['terracotta_pot', ...Object.keys(pots).filter(name => pots[name].dye)].map(own))
for (const name of ['lectern_books', 'bookshelf_books']) write(`data/minecraft/tags/item/${name}.json`, { values: [own('guide')] })
write('data/minecraft/tags/block/supports_vegetation.json', { values: ['planter', ...allPots].map(own) })
write('data/minecraft/tags/block/mineable/pickaxe.json', { values: [own('planter')] })

// --- Dibujos del libro: letras de una fuente, en el mismo orden que los enum de Java (item/Guide.java).
const constants = file => [...readFileSync(new URL(`../src/main/java/es/hinata/araceae/plant/${file}.java`, import.meta.url), 'utf8').matchAll(file === 'Look' ? /\b([A-Z]{4,})\b(?=[,;])/g : /^\t([A-Z_]+)\(/gm)].map(m => m[1].toLowerCase()).join()
if (constants('Variety') !== Object.keys(plants).join() || constants('Look') !== looks.join()) throw new Error('El orden de las plantas o de los aspectos no es el de Java')
// Las altas, y solo ellas, llevan de adultas un dibujo de 32x32.
for (const [, name, tall] of readFileSync(new URL('../src/main/java/es/hinata/araceae/plant/Variety.java', import.meta.url), 'utf8').matchAll(/^\t([A-Z_]+)\(Group\..*(true|false)\)[,;]/gm)) if ((sprites[name.toLowerCase()](1).free[3].width === 32) !== (tall === 'true') && !name.endsWith('GLORIOSUM') && !name.endsWith('GLORIOUS')) throw new Error('No cuadra lo alta que es ' + name)
const letters = (first, files) => files.map((file, i) => ({ type: 'bitmap', file: own(file + '.png'), height: 32, ascent: 7, chars: [String.fromCharCode(first + i)] }))
asset('font/guide', { providers: [
	...letters(0xE000, Object.entries(plants).map(([name, p]) => `block/${name}/free_3${p.unstable ? '_1' : ''}`)),
	...letters(0xE100, looks.map(look => `block/monstera_deliciosa/free_3${look === 'healthy' ? '' : '_' + look}`)),
	...letters(0xE200, ['item/watering_can', 'item/soap', 'item/pollen', 'item/plant_meter']),
] })

// --- Textos
const texts = {
	...pottingTexts,
	'itemGroup.araceae': ['Araceae', 'Araceae'],
	'block.araceae.moss_pole': ['Moss Pole', 'Tutor de musgo'], 'block.araceae.planter': ['Planter', 'Maceta grande'],
	'item.araceae.pollen': ['Pollen', 'Polen'], 'item.araceae.pollen.of': ['Pollen: %s', 'Polen: %s'], 'item.araceae.seeds': ['Seeds', 'Semillas'], 'item.araceae.seeds.of': ['Seeds: %s', 'Semillas: %s'],
	'message.araceae.age.0': ['rooting', 'enraizando'], 'message.araceae.age.1': ['juvenile', 'juvenil'], 'message.araceae.age.2': ['young', 'joven'], 'message.araceae.age.3': ['adult', 'adulta'],
	'message.araceae.health.good': ['growing well', 'creciendo bien'], 'message.araceae.health.dry': ['healthy: with water nearby it grows faster', 'está sana: con agua cerca crece más rápido'], 'message.araceae.health.sunburnt': ['too much direct sun: give it shade', 'demasiado sol directo: dale sombra'],
	'message.araceae.health.dark': ['too dark to grow', 'sin luz para crecer'], 'message.araceae.health.cold': ['too cold: put it under a roof', 'demasiado frío: ponla bajo techo'], 'message.araceae.health.cramped': ['no room above: it needs two blocks', 'sin sitio arriba: necesita dos bloques'],
	'message.araceae.health.thirsty': ['thirsty: water it', 'tiene sed: riégala'], 'message.araceae.health.weak': ['recovering', 'recuperándose'], 'message.araceae.health.healing': ['recovering from the sun', 'recuperándose del sol'],
	'message.araceae.health.bugs': ['little bugs: use soap', 'tiene bichitos: échale jabón'], 'effect.araceae.cozy': ['Cozy Corner', 'Rincón acogedor'],
	'block.araceae.clear_cup': ['Clear Nursery Cup', 'Vasito transparente'], 'tag.item.araceae.dyeable_pots': ['Dyeable Pots', 'Macetas que se tiñen'],
	'block.araceae.dead_plant': ['Dead Plant', 'Planta seca'],
	'message.araceae.health.rootbound': ['the cup is too small: repot it', 'el vasito se le queda pequeño: trasplántala'], 'message.araceae.too_small_to_cut': ['Too small to cut: let it grow first', 'Aún es pequeña para cortarla: deja que crezca'], 'message.araceae.pot_too_small': ['It does not fit in that pot', 'No cabe en esa maceta'],
	'message.araceae.can_empty': ['The can is empty: fill it at any water', 'La regadera está vacía: llénala en cualquier agua'], 'message.araceae.wrong_remedy': ['It does not need that', 'No le hace falta eso'],
	'message.araceae.named': ['%s. %s', '%s. %s'], 'message.araceae.blank_tag': ['Write a name on the tag at an anvil first', 'Antes escribe un nombre en la etiqueta con un yunque'],
	'gui.araceae.light.spot': ['This spot', 'Este hueco'], 'gui.araceae.light.here': ['Where you stand', 'Donde estás'],
	'gui.araceae.light.good': ['Good: it needs %s or more', 'Bien: pide %s o más'], 'gui.araceae.light.sunny': ['Good: it can take the sun', 'Bien: aguanta el sol directo'],
	'gui.araceae.light.dark': ['Too little: it needs %s', 'Muy poca: pide %s o más'], 'gui.araceae.light.burns': ['Too much: direct sun burns it', 'Te pasas: el sol la quema'],
	'item.araceae.plant_meter': ['Plant Meter', 'Medidor de plantas'],
	'gui.araceae.meter.wild': ['%s, wild', '%s, silvestre'],
	'gui.araceae.meter.water': ['Water', 'Agua'], 'gui.araceae.meter.vigour': ['Vigour', 'Vigor'], 'gui.araceae.meter.light': ['Light', 'Luz'],
	'gui.araceae.meter.air': ['Air', 'Aire'], 'gui.araceae.meter.air.humid': ['Humid', 'Húmedo'], 'gui.araceae.meter.air.dry': ['Dry', 'Seco'], 'gui.araceae.meter.air.freezing': ['Freezing', 'Helado'],
	'gui.araceae.meter.sun': ['Sun', 'Sol'], 'gui.araceae.meter.sun.shade': ['In the shade', 'A la sombra'], 'gui.araceae.meter.sun.direct': ['Direct: fine', 'Directo: bien'], 'gui.araceae.meter.sun.burns': ['Direct: it burns', 'Directo: quema'],
	'gui.araceae.book.today': ['How it is today', 'Cómo está hoy'], 'gui.araceae.book.likes': ['What it likes', 'Lo que le gusta'], 'gui.araceae.book.more': ['Soil and home', 'Tierra y casa'], 'gui.araceae.book.story': ['Its story', 'Su historia'],
	'gui.araceae.book.photo.home': ['At home', 'En casa'], 'gui.araceae.book.photo.wild': ['In the wild', 'En la naturaleza'],
	'gui.araceae.book.family': ['Family: ', 'Familia: '], 'gui.araceae.book.origin': ['From: ', 'Origen: '], 'gui.araceae.book.size': ['Height: ', 'Altura: '],
	'gui.araceae.book.light': ['Light', 'Luz'], 'gui.araceae.book.water': ['Watering', 'Riego'], 'gui.araceae.book.air': ['Humidity', 'Humedad'], 'gui.araceae.book.warmth': ['Temperature', 'Temperatura'], 'gui.araceae.book.soil': ['Soil', 'Tierra'], 'gui.araceae.book.pets': ['Pets and children', 'Mascotas y niños'],
	'gui.araceae.book.needs': ['In your world', 'En tu mundo'], 'gui.araceae.book.needs.light': ['Light %s or more', 'Luz %s o más'], 'gui.araceae.book.needs.water': ['Water %s or more', 'Agua %s o más'],
	'gui.araceae.book.needs.air.humid': ['Water nearby', 'Agua cerca'], 'gui.araceae.book.needs.air.any': ['Any air, no frost', 'Cualquier aire, sin helar'], 'gui.araceae.book.needs.sun.shade': ['Out of direct sun', 'Sin sol directo'], 'gui.araceae.book.needs.sun.any': ['Direct sun is fine', 'Aguanta sol directo'],
	'gui.araceae.book.fact': ['Did you know?', '¿Sabías que...?'], 'gui.araceae.book.source': ['Source: Wikipedia', 'Fuente: Wikipedia'],
	'item.araceae.watering_can': ['Watering Can', 'Regadera'], 'item.araceae.soap': ['Insecticidal Soap', 'Jabón potásico'],
	'tag.item.araceae.cuttings': ['Plant Cuttings', 'Esquejes'], 'item.araceae.guide': ['Plant Guide', 'Guía de plantas'],
	'message.araceae.variegation.0': ['%s (reverted)', '%s (casi verde)'], 'message.araceae.variegation.2': ['%s (ghost)', '%s (albina)'],
	'item.araceae.album': ["Collector's Album", 'Álbum de coleccionista'], 'block.araceae.drip_tank': ['Drip Tank', 'Depósito de riego'],
	'message.araceae.tank': ['Waterings left: %s of %s', 'Riegos que quedan: %s de %s'],
	'message.araceae.album.added': ['%s is in your album: %s of %s', '%s, al álbum: %s de %s'], 'message.araceae.album.already': ['You already have this one: %s of %s', 'Esta ya la tienes: %s de %s'],
	'message.araceae.album.wild': ['It is wild: grow one of your own', 'Es silvestre: cultiva una tuya'], 'message.araceae.album.small': ['Not an adult yet', 'Aún no es adulta'],
	'message.araceae.album.sick': ['It does not look its best: help it first', 'No está en su mejor momento: cuídala antes'], 'message.araceae.album.complete': ['Your album is complete: all %s plants!', '¡Álbum completo: las %s plantas!'],
	'gui.araceae.album.empty': ['Your first photo', 'Tu primera foto'], 'gui.araceae.album.last': ['The latest one', 'La última'], 'gui.araceae.album.count': ['%s of %s plants', '%s de %s plantas'], 'gui.araceae.album.complete': ['Complete!', '¡Completo!'],
	'gui.araceae.album.prize': ['Complete the family and you get: %s', 'Con la familia completa te llevas: %s'],
	'gui.araceae.album.missing': ['%s. %s', '%s. %s'], 'gui.araceae.album.day': ['%s: day %s', '%s: día %s'], 'gui.araceae.album.since': ['Yours since day %s', 'Tuya desde el día %s'],
	'message.araceae.incompatible': ['These two plants cannot be crossed', 'Estas dos plantas no se pueden cruzar'],
}
for (const [name, { title, about }] of Object.entries(goals)) { texts[`advancements.araceae.${name}.title`] = title; texts[`advancements.araceae.${name}.description`] = about }
for (const [name, pot] of Object.entries(clearPots)) if (pot.en) texts[`block.araceae.${name}`] = [pot.en, pot.es]
for (const [name, pot] of Object.entries(pots)) texts[`block.araceae.${name}`] = [pot.en, pot.es]
for (const [key, text] of Object.entries(guide)) texts[`guide.araceae.${key}`] = text
for (const [name, p] of Object.entries(plants)) {
	// Las de coleccion van por su nombre cientifico; las de casa, por el comun, y el cientifico en la nota.
	const common = name in houseplants, plain = p.en.replace(' Variegata', '')
	texts[`guide.araceae.name.${name}`] = [plain, common ? es[name] : plain]
	texts[`guide.araceae.short.${name}`] = common ? [plain, es[name]] : Array(2).fill(plain.split(' ').slice(1).join(' '))
	texts[`guide.araceae.note.${name}`] = notes[name]
	// En el libro de cuero el nombre cientifico ya sale bajo la foto.
	texts[`guide.araceae.home.${name}`] = homes[name]
	const latin = name[0].toUpperCase() + name.slice(1).replace('_', ' ') + '. '
	texts[`guide.araceae.tip.${name}`] = notes[name].map(text => text.startsWith(latin) ? text.slice(latin.length) : text)
}
for (const name of Object.keys(plants)) {
	const { min, size, name: latin, family, origin, about, fact, ...likes } = book[name], page = { name: [latin, latin], size: [size, size], family, origin, about, fact, warmth: [`${min} °C or more.`, `${min} °C o más.`] }
	for (const [need, code] of Object.entries(likes)) page[need] = care[need][code]
	for (const [part, text] of Object.entries(page)) texts[`book.araceae.${name}.${part}`] = text
}
for (const [name, p] of Object.entries(plants)) texts[`block.araceae.${name}`] = [p.en, es[name] ?? p.en]
for (const key of Object.keys(texts)) if (/^message\.araceae\.(health|age)\./.test(key)) texts[key] = texts[key].map(t => t[0].toUpperCase() + t.slice(1))
;['en_us', 'es_es'].forEach((lang, i) => asset(`lang/${lang}`, Object.fromEntries(Object.entries(texts).map(([k, v]) => [k, v[i]]))))
