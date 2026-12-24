// Las plantas de interior de toda la vida. Las de hoja ancha se montan con hojas dibujadas; palmeras, helechos y cintas, a trazos.
import { Image } from './png.mjs'
import { bush, butter, climber, deep, each, gold, green, leaves, line, lime, loose, luck, pale, piece, pink, pothos, stamp } from './sprites.mjs'

const tones = (h, l, m, d, k, s, more) => ({ h, l, m, d, k, s, ...more })
const neon = tones('#e2f27a', '#c6e24c', '#a6cc3a', '#83ac30', '#5f8428', '#a8c84a')
const blue = tones('#a3c9bd', '#7daa9f', '#5f8d86', '#466f6b', '#315352', '#6d9488', { v: '#bcdad0', w: '#8fb9ae' })
const satinDark = tones('#5f9a6c', '#447f58', '#336848', '#254f38', '#193828', '#6d9a5a')
const silvery = tones('#dbe8dc', '#c4d6c8', '#a9c0b0', '#8aa596', '#6b8878', '#9db5a4')
const arrowhead = tones('#d3ecb0', '#aed78c', '#86bb6a', '#5f9a52', '#41753e', '#9cc37a')
const sweetheart = tones('#63a842', '#458c36', '#33702f', '#255528', '#1a3d20', '#5d8f3c')
const limeStripe = tones('#e4ef7c', '#cde055', '#b0c645', '#8ca63a', '#68802e', '#b0c645')
const waxy = tones('#7fc04a', '#549a36', '#3c7d2e', '#2b6127', '#1d4520', '#4b7a30')
const glossy = tones('#5fae4c', '#3f8f40', '#2f7337', '#22582c', '#183f22', '#4f8f42')
const spathe = tones('#ffffff', '#f2f4e6', '#dbe2cc', '#bcc8ac', '#8fa07f', '#6fa04c')
const flamingo = tones('#f77a6a', '#e0402f', '#c02c25', '#96201f', '#6b1719', '#5f9440')
const aglaonema = tones('#5b9a58', '#cfdcc0', '#3f7a48', '#2c5f39', '#1d442a', '#8fb07c', { w: '#dfe8d2' })
const dumb = tones('#4f9a3f', '#f0efc0', '#d9e09a', '#2f7434', '#1f5226', '#8fb86a', { w: '#f7f6d6' })
const caladium = tones('#4f9a48', '#ee7f9c', '#d9547a', '#2f7038', '#1f5029', '#c76b80', { w: '#f9b9c6' })
const palm = tones('#8cc850', '#64a83e', '#478a34', '#33702d', '#245526', '#7a9a48')
const kentia = tones('#5fa048', '#43843a', '#326b32', '#25532a', '#1a3d21', '#6b8a42')
const areca = tones('#b4d85a', '#88be46', '#63a03a', '#478132', '#336428', '#d8b84a')
const fern = tones('#a0d858', '#74bc42', '#529c36', '#3a7c2e', '#295e27', '#6a8a38')
const maiden = tones('#b6e07a', '#8fcb5c', '#6cae49', '#4d8c3b', '#376a2f', '#2c211d')
const nest = tones('#b8e05c', '#8fca46', '#6bae3a', '#4c8d32', '#366d2a', '#5c4228')
const staghorn = tones('#b2cc92', '#8db276', '#6d965f', '#527a4b', '#3b5d39', '#8a6a42')
const bluestar = tones('#a4ccb0', '#7cb096', '#5b917c', '#427262', '#2f564b', '#8a7a4a')
const snake = tones('#8fae7c', '#5f8a5a', '#48724a', '#2f5438', '#20402b', '#48724a')
const corn = tones('#6cb844', '#dfe07a', '#bccb5a', '#357a30', '#255a26', '#8a7352')
const song = tones('#f3ec94', '#e2d868', '#6fa040', '#4a7f34', '#355f2a', '#8a7352')
const dragon = tones('#8aa850', '#64883f', '#46763c', '#a8404e', '#66283a', '#94805f')
const spider = tones('#f6f6dc', '#6cb84a', '#dfe6b4', '#4f9a3c', '#336f2d', '#9cc06a')
const rubber = tones('#6a8f58', '#3f6640', '#2c4d34', '#1f3a29', '#15281d', '#8a4a40')
const tinekeLight = tones('#fbf3d0', '#f1e6b4', '#e0d198', '#c4b47a', '#9c8c58', '#c98a80')
const fiddle = tones('#93cc50', '#5fa53c', '#448831', '#316a29', '#224d21', '#c3d98a')
const weeping = tones('#8ccc50', '#5fae3e', '#458f34', '#32702c', '#245325', '#8b7a5c')
const paddle = tones('#76b95a', '#4f9a48', '#397e3d', '#2a6232', '#1d4726', '#a9cc7a')
const money = tones('#94d454', '#66b840', '#489835', '#33782c', '#245a26', '#6fa53e')
const umbrella = tones('#74bc48', '#4b9a3a', '#377c31', '#286029', '#1c4620', '#7fa84c')
const orbifolia = tones('#a9d6a4', '#5fa86c', '#478e58', '#357245', '#245433', '#7da870', { v: '#cfe8c6' })
const rattlesnake = tones('#b4dc72', '#8cc254', '#7ab048', '#5a9040', '#3f6c32', '#a9c878', { v: '#2f5f34' })
const maranta = tones('#7cc06a', '#4c9450', '#3a7a42', '#2a5e35', '#1c4327', '#d0485a', { v: '#d8465a', w: '#c4e39a' })
const coin = tones('#a4dc6a', '#74bf4a', '#559f3c', '#3f7f33', '#2d6029', '#8cba58', { w: '#e6f5c4' })
const watermelon = tones('#d2e4d2', '#4b9058', '#377848', '#285d38', '#1b4329', '#a8434c', { v: '#c2dcc6' })
const polka = tones('#6f9a62', '#46734a', '#365c3e', '#26442f', '#7a2f3a', '#a5484c', { w: '#f4f4ec' })
const zebrina = tones('#cfd6da', '#7f5a8c', '#a9b8b4', '#5c3a6c', '#40264e', '#9a5f8e')
const hoya = tones('#79a868', '#5a8f58', '#457648', '#335c38', '#234329', '#8a7a4c')
const ivy = tones('#5f9a4c', '#3f7c3c', '#2f6432', '#224c28', '#17361d', '#6f8a4c', { w: '#dfe6b8' })
const aloe = tones('#a9cf9a', '#7db27c', '#5c9566', '#447850', '#305a3c', '#5c9566')
const jade = tones('#a5d47c', '#73b25a', '#549448', '#a8503c', '#3a6b34', '#8f7350')
const echeveria = tones('#d5e8dc', '#a9ccbc', '#86b0a4', '#c98a98', '#5f8a82', '#86b0a4')
const haworthia = tones('#e4eee0', '#4a8050', '#386a42', '#285234', '#1b3b26', '#386a42')
const orchidLeaf = tones('#7cb858', '#569a46', '#417f3a', '#30642f', '#224a24', '#6d8a4a')
const orchid = tones('#fdeaf6', '#f3b6dc', '#e283c0', '#c25a9c', '#8f3c72', '#7a8f4a', { w: '#f7d84a' })
const violet = tones('#b79af0', '#8f68dc', '#734cc0', '#563795', '#3d276c', '#6d8a4a', { w: '#f7d84a' })
const violetLeaf = tones('#79a85a', '#568a48', '#42713c', '#315831', '#213f24', '#8a6f62')

Object.assign(leaves, {
	marble: leaves.plain,
	lance: ['.h.m.', 'hlwmd', 'hwlmd', 'hlwmd', 'hwlmd', 'hlwd.', '.lmd.', '..k..'],
	lanceSmall: ['.h.m', 'hwmd', 'hlwd', '.md.', '.k..'],
	lanceHuge: ['...hh.dd...', '..hhl.wdd..', '.hhlwswldd.', '.hhwlswwld.', 'hhlwwslwwdd', 'hhwlwswwldd', 'hhlwwslwwdd', 'hhwlwswwldd', '.hhwwslwdd.', '.hhlwswldd.', '..hhwswdd..', '...hhsdd...', '....hsd....', '.....k.....'],
	glossy: ['.h.m.', 'hlsmd', 'hlsmd', 'hlsmd', 'hlsmd', '.lsd.', '.lsd.', '..k..'],
	glossySmall: ['.h.', 'hlm', 'hlm', 'lmd', '.k.'],
	heart: ['.hh.hh.', 'hlwlwlh', 'hwlslwd', 'hlwswld', '.dlsld.', '..dsd..', '...k...'],
	heartTiny: ['h.h.', 'hwld', '.ld.', '..k.'],
	rubberHuge: ['....hh...', '...hllm..', '..hhlsmm.', '.hhllsmmd', '.hhllsmmd', '.hhllsmmd', '.hhllsmmd', '.hhllsmmd', '..hllsmd.', '..hllsmd.', '...hlsd..', '.....k...'],
	rubber: ['..h..', '.hlm.', 'hlsmd', 'hlsmd', 'hlsmd', 'hlsmd', '.lsd.', '..k..'],
	rubberSmall: ['.h..', 'hlm.', 'hlmd', 'hlmd', '.md.'],
	fiddleHuge: ['...hh.mm...', '.hhhl.mmmd.', 'hhhllsmmmmd', 'hhsllsmmsmd', 'hhhlssmmmmd', '.hhllsssmd.', '..hslsmsd..', '..hhlsmmd..', '..hslsmsd..', '...hlsmd...', '....lsd....', '.....k.....'],
	fiddle: ['.hl.mm.', 'hhlsmmd', 'hhlsmmd', '.hlsmd.', '.hlsmd.', '..lsd..', '...k...'],
	paddleHuge: ['....h....', '...hlm...', '..hhlsm..', '.hhllsmm.', '.hhllsmmd', 'hhlllsmmd', 'hhlllsmmd', '...llsmmd', 'hhlllsmm.', 'hhlllsmmd', '.hhllsm..', '.hhllsmmd', '..hllsmd.', '...hlsd..', '....ls...', '.....k...'],
	paddle: ['..h..', '.hlm.', 'hhsmd', 'hhsmd', 'hhsmd', '.hsmd', '.hsd.', '..k..'],
	round: ['..hll..', '.hvlvm.', 'hllslmd', 'hvvsvvd', 'hllslmd', '.vvsvv.', '.lmsmd.', '...k...'],
	roundSmall: ['.hl..', 'hvsvd', 'llsmd', '.vsv.', '..k..'],
	rattle: ['..h..', '.hlm.', 'hvsvd', 'hlsmd', 'hvsvd', 'hlsmd', 'hvsvd', '.lsd.', '..k..'],
	rattleSmall: ['.h..', 'hvsd', 'hlsd', '.vsd', '..k.'],
	prayer: ['..hl...', '.hlvmm.', 'hvlvlvd', 'hdvvvdd', 'hvlvlvd', '.dvvvd.', '..lvd..', '...k...'],
	prayerSmall: ['.hl..', 'hvsvd', 'lwswd', '.vsv.', '..k..'],
	coin: ['.hhl.', 'hhllm', 'hlwlm', 'llmmd', '.mmd.'],
	coinSmall: ['.hl.', 'hlwm', 'lmmd', '.md.'],
	melon: ['..hl...', '.lhlhm.', 'hlhlhmd', 'lhlhlhd', 'lhlhlhd', '.hlhmd.', '..lmd..', '...k...'],
	melonSmall: ['.lh..', 'lhlhd', 'lhlhd', '.hmd.', '..k..'],
	wing: ['.hl....', 'hhlwm..', 'hwllmm.', 'hllwlmd', '.hlllmd', '..wlwmd', '...llmd', '.....dk'],
	wingSmall: ['hl...', 'hwlm.', '.llwd', '..lmd', '...dk'],
	stripe: ['.hlm.', 'hhldm', 'hhldm', 'hhldm', '.hld.', '..k..'],
	stripeSmall: ['.hl.', 'hldm', 'hldm', '.ld.'],
	wax: ['.hl..', 'hhlm.', 'hllmd', 'hllmd', '.lmd.', '..k..'],
	waxSmall: ['.hl.', 'hllm', 'llmd', '.md.'],
	ivy: ['..w.w..', 'w.hlm.w', 'whllmmw', '.hllmd.', '..wmw..', '...k...'],
	ivySmall: ['w.w.', 'hlmw', '.md.', '.k..'],
	sword: ['..w.', '.wlw', 'whlw', 'wddw', 'whlw', 'whlw', 'wddw', 'whlw', 'wddw', 'whlw', 'whlw', 'wddw', '.lw.'],
	swordMid: ['..w.', '.wlw', 'whlw', 'wddw', 'whlw', 'wddw', 'whlw', 'whlw', 'wddw', '.lw.'],
	swordSmall: ['.w.', 'whw', 'wdw', 'whw', '.d.'],
	drop: ['.h.', 'hlm', 'lmd', '.d.'],
	bead: ['hl', 'ld'],
	fat: ['.hh.', 'hllm', 'hlmd', '.dd.'],
	violetLeaf: ['.hll.', 'hhlmm', 'hlsmd', 'llsmd', '.lmd.', '..k..'],
	spathe: ['..h..', '.hlm.', 'hhlmd', 'hllmd', '.lmd.'],
	flamingo: ['.hl.l.', 'hhllmd', 'hlgmmd', '.lgmd.', '..md..'],
	cattleya: ['.hh.hh.', 'hlhhhlh', 'hllkllh', '.hkwkh.', '..kkk..', '..mkm..'],
	vandaTiny: ['.h.', 'hl.', '.lh', 'hl.', '.s.'],
	vanda: ['.hhh.', 'hhlhh', '.lkl.', 'hhkhh', 'hl.lh'],
	pod: ['.h.', 'hlm', 'hlm', 'lmd', '.k.'],
	jewel: ['..lhl..', '.vlvlv.', 'lvlvlvl', 'mvlvlvm', 'mvlvlvm', '.vmvmv.', '..mvm..', '...k...'],
	jewelSmall: ['.lvl.', 'lvlvl', 'mvlvm', '.mvm.', '..k..'],
	nobile: ['.hhh.', 'hhlhh', '.lkl.', 'hh.hh'],
	dancer: ['.d.', 'dkd', 'hlh', 'lll'],
	cymbidium: ['.h.h.', 'hhhhh', '.hwh.', 'hwkwh', '..k..'],
	slipper: ['..hhh..', '.hhwhh.', '.hlwlh.', 'mllmllm', 'm.mhm.m', '..mmd..', '..ddk..'],
	orchid: ['.hh.hh.', 'hhl.lhh', 'hllwllh', '.mmwmm.', '..mdm..'],
	violet: ['.hl.', 'hlwm', 'lwmd', '.md.'],
})
flamingo.g = '#f4dc8a'

// --- Trazos. Todos salen de la raiz, abajo en el centro, y se curvan hasta su punta.
const SIZES = [16, 16, 16, 32], REACH = [7, 11, 15, 30]
const F = { flip: true }
const canvas = (age, tall) => new Image(age === 3 && !tall ? 16 : SIZES[age], age === 3 && !tall ? 16 : SIZES[age])
const rootOf = image => [image.width / 2 - 0.5, image.height - 1]
const curve = ([x0, y0], [x1, y1], sag) => t => { const cx = x0 + (x1 - x0) * 0.35, cy = Math.min(y0, y1) - sag, u = 1 - t; return [u * u * x0 + 2 * u * t * cx + t * t * x1, u * u * y0 + 2 * u * t * cy + t * t * y1] }
const put = (image, x, y, color) => image.set(Math.round(x), Math.round(y), color)

const darker = c => ({ ...c, h: c.l, l: c.m, m: c.d, d: c.k })
/** Pinta algo aparte y lo posa con una sombra alrededor, para que no se mezcle con lo de detras. */
function layer(image, shade, paint) {
	const top = new Image(image.width, image.height), on = (im, x, y) => x >= 0 && y >= 0 && x < im.width && y < im.height && im.data[(y * im.width + x) * 4 + 3]
	paint(top)
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) {
		const i = (y * image.width + x) * 4
		if (on(top, x, y)) image.set(x, y, [...top.data.subarray(i, i + 3)])
		else if (on(image, x, y) && (on(top, x, y + 1) || on(top, x - 1, y) || on(top, x + 1, y))) image.set(x, y, shade)
	}
}
/** Cinta. width, en la parte ancha; edge, color de los bordes; bands, rayas atravesadas. */
function blade(image, from, to, { width = 2, sag = 3, t: c, edge, middle, bands, blunt } = {}) {
	const at = curve(from, to, sag), n = 80, flip = to[0] < from[0] ? -1 : 1
	for (let i = 0; i <= n; i++) {
		const t = i / n, [x, y] = at(t), [x2, y2] = at(Math.min(1, t + 0.02)), dx = x2 - x, dy = y2 - y, len = Math.hypot(dx, dy) || 1
		const w = width * (blunt ? (t > 0.9 ? 0.5 : 1) : Math.min(1, 0.55 + t * 1.6) * Math.min(1, (1 - t) * 2.4)), half = Math.max(0, (w - 1) / 2)
		for (let o = -half; o <= half + 0.01; o += 0.5) {
			const side = half ? o / half : 0, rim = Math.abs(side) > 0.95 && half >= 0.75
			let color = side < -0.3 ? c.h : side > 0.3 ? c.d : c.l
			if (middle && Math.abs(side) < 0.5) color = middle
			if (bands && Math.floor(y) % bands === 0 && !rim) color = c.d
			if (edge && rim) color = edge
			put(image, x + (dy / len) * o * -flip, y + (dx / len) * o * flip, t > 0.97 ? c.k : color)
		}
	}
}
/** Fronda: un nervio con foliolos a los dos lados. leaf, largo; gap, separacion; lean, cuanto miran a la punta; bare, tallo sin hojas. */
function frond(image, from, to, { leaf = 3, gap = 2, lean = 0.7, sag = 4, bare = 0.15, t: c, stem = c.s, droop = 0.3, fat = false } = {}) {
	const at = curve(from, to, sag), length = Math.hypot(to[0] - from[0], to[1] - from[1]) * 1.12, n = Math.max(2, Math.round(length / gap))
	for (let i = 0; i <= 60; i++) put(image, ...at(i / 60), i / 60 < bare ? c.d : stem)
	for (let i = 0; i <= n; i++) {
		const t = bare + (1 - bare) * i / n, [x, y] = at(t), [x2, y2] = at(Math.min(1, t + 0.03)), [x1, y1] = at(t - 0.03), len = Math.hypot(x2 - x1, y2 - y1) || 1, tx = (x2 - x1) / len, ty = (y2 - y1) / len
		const size = leaf * Math.min(1, 0.45 + 2.2 * (t - bare)) * Math.min(1, 0.35 + (1 - t) * 2.2)
		for (const side of [-1, 1]) for (let j = 1; j <= Math.max(1, Math.round(size)); j++) {
			const px = x + (-ty * side + tx * lean) * j, py = y + (tx * side + ty * lean) * j + droop * j * j / Math.max(3, leaf), up = tx * side < 0 || tx * side === 0 && side < 0
			const color = j >= size - 0.5 ? (up ? c.h : c.m) : up ? c.l : c.d
			put(image, px, py, color); if (fat && j > 1) put(image, px + 1, py, up ? c.l : c.m)
		}
	}
}
/** Puntas repartidas en abanico, primero las de atras. fall, cuanto caen las de fuera. */
function fan(image, count, { spread = 1.2, reach, fall = 0.35, from = rootOf(image), jitter = 0.12 }) {
	const tips = []
	for (let i = 0; i < count; i++) {
		// Suelta, cada punta cae donde quiere y no siempre llega igual de lejos.
		const k = loose() ? 0.12 + luck(i * 5 + 11) * 0.88 : count === 1 ? 0.15 : i / (count - 1) * 2 - 1, a = k * spread, far = reach * (loose() ? 0.62 + luck(i * 5 + 12) * 0.38 : 1 - (i % 2 ? jitter : 0))
		tips.push([Math.min(image.width - 1, Math.max(0, from[0] + Math.sin(a) * far)), Math.max(0, from[1] - Math.cos(a) * far + Math.abs(k) ** 2 * fall * reach), Math.abs(k)])
	}
	return loose() ? tips : tips.sort((a, b) => a[2] - b[2])
}
const stages = make => ({ free: [0, 1, 2, 3].map(make) })
/** Mata de frondas. */
const ferny = (c, { tall, counts = [3, 4, 6, 8], spread = 1.25, fall = 0.3, sag = 3, scale = 1, bunch = 1, ...options }) => stages(age => {
	const image = canvas(age, tall), reach = Math.min(REACH[age], image.height - 1) * scale
	each(fan(image, counts[age], { spread, reach, fall }), ([x, y, k], i) => layer(image, c.k, top => frond(top, rootOf(image), [x, y], { t: i % 2 ? darker(c) : c, sag: sag * (0.4 + k) * image.height / 16, ...options, leaf: options.leaf * [0.6, 0.8, 1, tall ? 1.7 : 1][age] })), bunch)
	return image
})
/** Mata de cintas. */
const strappy = (c, { counts = [3, 4, 6, 8], spread = 1.1, fall = 0.3, sag = 3, width = 2, scale = 1, shaded = true, bunch = 1, ...options }) => stages(age => {
	const image = canvas(age), reach = [7, 11, 14, 15][age] * scale
	each(fan(image, Math.max(counts[age], loose() ? bunch * 6 : 0), { spread, reach, fall }), ([x, y, k], i) => layer(image, c.k, top => blade(top, rootOf(image), [x, y], { t: i % 2 && shaded ? darker(c) : c, sag: sag * k, width: Math.max(1, width * [0.6, 0.8, 1, 1][age]), ...options })), bunch)
	return image
})
function trunk(image, color, dark, top, width = 1, x = image.width / 2 - 1) {
	if (loose()) return
	for (let y = image.height - 1; y >= top; y--) for (let i = 0; i < width; i++) image.set(x + i, y, y % 4 === 0 || i === width - 1 && width > 1 ? dark : color)
}
/** Tronco con cabezas de cintas: [x, y, tamano]. */
const headed = (c, { counts, width, sag = 2, fall = 0.7, spread = 2, bark = c.s, thick = 2, heads, bunch = 4, ...options }) => stages(age => {
	const image = canvas(age, true), whole = [[[7.5, 12, 7]], [[7.5, 10, 8]], [[7.5, 8, 8]], heads][age]
	// En el juego, un solo tronco con las cabezas a distinta altura: asi las hojas pueden girar a su alrededor.
	const list = piece.only === null ? whole : loose() ? [whole[piece.only % whole.length]].map(([, y, reach]) => [image.width / 2 - 0.5, y, reach * 1.25]) : [[image.width / 2 - 1, Math.min(...whole.map(h => h[1])), 0]]
	if (!loose()) for (const [x, y] of list) { const mid = [image.width / 2 - 1, Math.max(y, image.height * 0.72)]; for (const o of age === 3 && thick > 1 ? [0, 1] : [0]) { line(image, [image.width / 2 - 1 + o, image.height - 1], [mid[0] + o, Math.round(mid[1])], o ? '#5f4a35' : bark); line(image, [mid[0] + o, Math.round(mid[1])], [Math.round(x) + o, Math.round(y)], o ? '#5f4a35' : bark) } }
	for (const [x, y, reach] of list) each(fan(image, Math.max(counts[age], loose() ? bunch * 6 : 0), { spread, reach, fall, from: [x, y] }), ([tx, ty, k]) => blade(image, [x, y], [tx, ty], { t: c, sag: sag * k, width: age === 3 ? width : Math.max(1, width * 0.7), ...options }), bunch)
	return image
})
/** Mata de hojas dibujadas en 16x16; flower, lo que lleva encima desde joven. */
const clump = (c, small, mid, flower) => {
	const w = n => leaves[n][0].length, h = n => leaves[n].length
	const lists = [
		[[small, 7 - w(small), 8], [small, 9, 10, { flip: true }]],
		[[small, 1, 7], [small, 15 - w(small), 6, { flip: true }], [small, Math.floor((15 - w(small)) / 2), 3]],
		[[mid, Math.floor((15 - w(mid)) / 2), 1], [mid, 0, 5], [mid, 16 - w(mid), 4, { flip: true }]],
		[[mid, Math.floor((15 - w(mid)) / 2), 0], [mid, 0, 2], [mid, 16 - w(mid), 1, { flip: true }], [small, 1, 15 - h(small)], [mid, 15 - w(mid), 15 - h(mid), { flip: true }], [small, 6, 15 - h(small) - 1]],
	]
	return stages(age => {
		const image = loose() && flower?.[age] && piece.only === Math.min(5, lists[age].length) ? canvas(age) : bush(lists[age], c), flowers = flower?.[age] ?? [], first = Math.min(5, lists[age].length)
		// Suelta, solo una, para que no salgan mas flores que hojas.
		flowers.forEach(([name, x0, y, tone], i) => {
			if (piece.only !== null && (i > (w(name) < 5 ? 1 : 0) || piece.only !== first)) return
			const x = loose() ? 8 + i * 3 : x0
			line(image, [7, 15], [x + Math.floor(w(name) / 2), y + h(name) - 1], tone.s); stamp(image, name, x, y, tone)
		})
		return image
	})
}
/** Arbolito: tronco, ramas cortas y hojas. big, hojas de adulta como [dibujo, x, y, opciones] en 32x32. */
const tree = (c, { small, mid, big, bark = '#8b7355', dark = '#6a563f', top = 6, white, light }) => {
	const w = n => leaves[n][0].length, h = n => leaves[n].length, F = { flip: true }, hue = list => list.map(([n, x, y, o], i) => [n, x, y, { ...o, light, white: typeof white === 'function' ? white(i) : white }])
	const young = [
		[12, [[small, 7 - w(small), 8], [small, 9, 7, F]]],
		[8, [[small, 7 - w(small), 9], [small, 9, 7, F], [small, 6, 2]]],
		[5, [[mid, 7 - w(mid), 7], [mid, 9, 5, F], [mid, Math.floor((15 - w(mid)) / 2), 0]]],
		[top, big],
	]
	return stages(age => {
		const image = canvas(age, true), x0 = image.width / 2 - 1, [y0, whole] = young[age], drop = Math.round((luck(4) - 0.5) * image.height * 0.3)
		const list = piece.only === null ? whole : hue(whole).slice(piece.only, piece.only < 0 ? 0 : piece.only + 1).map(([n, x, y, o]) => [n, Math.round(Math.min(image.width - w(n), image.width / 2 + Math.max(1, Math.abs(x + w(n) / 2 - image.width / 2) * (0.7 + luck(5) * 0.4) - w(n) / 2))), Math.max(0, Math.min(image.height * 0.72 - h(n), y + drop)), o].map(v => typeof v === 'number' ? Math.round(v) : v))
		trunk(image, bark, dark, y0, age === 3 ? 2 : 1)
		for (const [n, x, y] of list) { const cx = x + Math.floor(w(n) / 2), cy = y + h(n) - 2; line(image, [x0, Math.min(image.height - (age === 3 ? 7 : 3), cy + (age === 3 ? 4 : 2))], [cx, cy], c.d) }
		for (const [n, x, y, o] of piece.only === null ? hue(list) : list) stamp(image, n, x, y, c, o)
		return image
	})
}
/** Hojas en mano: varios foliolos desde un punto. */
function hand(image, x, y, count, reach, c, width = 2, spread = 1.7) { for (let i = 0; i < count; i++) { const k = count === 1 ? 0.15 : i / (count - 1) * 2 - 1, tx = x + Math.sin(k * spread) * reach, ty = Math.max(0, y - Math.cos(k * spread) * reach + k * k * 0.35 * reach); blade(image, [x, y], [tx, ty], { t: c, sag: Math.abs(k), width }) } }
const handed = (c, { counts, width, bark, dark, spots, spread, braided }) => stages(age => {
	const image = canvas(age, true), x0 = image.width / 2 - 1, whole = [[[7, 11, 5]], [[5, 11, 5], [10, 7, 5]], [[3, 11, 5], [12, 10, 5], [7, 5, 6]], spots][age], mid = image.width / 2
		// Suelta, a la derecha y a la altura que toque.
		const list = piece.only === null ? whole : whole.slice(piece.only, piece.only < 0 ? 0 : piece.only + 1).map(([x, y, reach]) => [Math.round(mid + Math.max(1, Math.abs(x - mid) * (0.7 + luck(5) * 0.35))), Math.round(Math.max(3, y + (luck(4) - 0.5) * image.height * 0.2)), reach * (0.8 + luck(6) * 0.3)])
	if (bark) trunk(image, bark, dark, [13, 11, 9, 15][age], age === 3 ? 3 : 1)
	if (braided && age === 3 && !loose()) for (let y = 16; y < 32; y++) image.set(x0 + [0, 1, 2, 1][y % 4], y, dark)
	for (const [x, y] of list) line(image, [x0, bark ? Math.min(image.height - 1, [14, 12, 10, 17][age]) : image.height - 1], [x, y], c.s)
	for (const [x, y, reach] of list) hand(image, x, y, counts[age], reach, c, age === 3 ? width : 1, spread)
	return image
})
const rows = (picture, tone) => { const image = new Image(16, 16); picture.forEach((row, y) => [...row].forEach((ch, x) => tone[ch] && image.set(x, y + 16 - picture.length, tone[ch]))); return image }

const mirrored = (half, c) => { const other = { h: 'l', l: 'm', m: 'd', d: 'd', k: 'k', s: 's', w: 'w' }, image = new Image(16, 16); half.forEach((row, y) => [...row].forEach((ch, x) => { if (ch !== '.') { image.set(x, y + 16 - half.length, c[ch]); image.set(15 - x, y + 16 - half.length, c[other[ch]]) } })); return image }
/** Sansevieria: espadas tiesas con rayas. */
const swords = (c, edge) => { const t = { ...c, w: edge ?? c.m }, S = 'sword', M = 'swordMid', T = 'swordSmall'; return { free: [
	[[T, 4, 10], [T, 9, 11, F]], [[M, 6, 5], [T, 2, 10], [T, 11, 9, F]], [[M, 9, 5, F], [M, 2, 6], [S, 6, 2]], [[S, 10, 2, F], [S, 6, 0], [M, 2, 5], [M, 7, 6, F], [T, 13, 10, F]],
].map(list => { const image = new Image(16, 16); each(list, ([n, x, y, o]) => stamp(image, n, loose() ? 7 + Math.floor(luck(1) * 6) : x, y + (loose() ? Math.floor(luck(2) * 4) : 0), t, o)); return image }) } }

/** Culantrillo: tallos negros y abaniquitos. */
const maidenhair = () => stages(age => {
	const image = canvas(age), n = [3, 4, 6, 8][age]
	const tips = fan(image, n, { spread: 1.15, reach: [6, 10, 13, 14][age], fall: 0.35 })
	each(tips, ([x, y, k]) => { const at = curve(rootOf(image), [x, y], 3 * k); for (let i = 0; i <= 40; i++) put(image, ...at(i / 40), maiden.s) })
	each(tips, ([x, y, k]) => { const at = curve(rootOf(image), [x, y], 3 * k); for (const t of [0.5, 0.75, 1]) { const [a, b] = at(t); stamp(image, 'drop', Math.round(a) - (t === 0.75 ? 3 : 0), Math.round(b) - 1, maiden) } })
	return image
})
/** Cuerno de alce: un escudo pardo abajo y cuernos que se abren. */
const antlers = { free: [
	['...h....', '....h..h', '.....hhl', '......lm', '.....sdd'], ['.h...h..', '..h..h..', '..hl.hl.', '...hlhl.', '....hllm', '.....hlm', '.....ssd', '....sddd'],
	['...h...h', 'h..hl.hl', '.hl.hlhl', '..hl.hl.', 'h..hlhl.', '.hl.hllm', '..hlhllm', '...hllmm', '....ssdd', '...sssdd', '...sdddk'],
	['...h...h', '.h.hl..h', '.hl.h.hl', 'h.hlhlhl', 'hl.hlhl.', '.hl.hll.', '..hl.hlm', 'h..hlhlm', 'hl..hllm', '.hllhllm', '..hhllmm', '....hllm', '....ssdd', '...ssddd', '...sdddk', '....ddkk'],
].map(half => mirrored(half, { ...staghorn, s: '#a98a5c', d: '#7d6040' })) }
/** Orquidea: hojas tumbadas y una vara arqueada. */
const moth = () => stages(age => {
	const image = canvas(age)
	each([[[4, 12], [11, 12]], [[2, 11], [13, 10]], [[1, 11], [14, 11], [4, 9]], [[0, 11], [15, 11], [3, 9], [12, 9]]][age], ([x, y]) => blade(image, rootOf(image), [x, y], { t: orchidLeaf, width: 3, sag: 1 }))
	if (age > 1 && piece.only === null) spray(image, spikes.phalaenopsis_amabilis, age)
	return image
})
/** La vara de una orquidea con sus flores o sus frutos. En el icono sale siempre; en el juego, solo cuando florece. */
function spray(image, { to, spots, flower, petals, stem, sag = 4 }, age = 3, state = 'flower') {
	const at = curve([7, 15], to[age - 2], sag)
	for (let i = 0; i <= 40; i++) put(image, ...at(i / 40), stem)
	for (const [x, y] of spots[age - 2]) state === 'flower' ? stamp(image, flower, x, y, petals) : stamp(image, 'pod', x + 1, y, pods[state])
	return image
}
export const orchidBloom = (name, state) => spray(new Image(16, 16), spikes[name], 3, state)
/** Las demas orquideas: hojas en cintas, o cañas. */
const orchidOf = (t, tips, { width = 2, sag = 2, name, cane }) => () => stages(age => {
	const image = canvas(age)
	each(tips[age], ([x, y]) => { if (cane) line(image, rootOf(image), [x, y], cane); blade(image, cane ? [x, y + 3] : rootOf(image), [x, y], { t, width, sag }); if (cane) for (let k = 1; k < 3; k++) { put(image, x + k, y + 2 * k, t.l); put(image, x - k, y + 2 * k + 1, t.m) } })
	if (age > 1 && piece.only === null) spray(image, spikes[name], age)
	return image
})
const fan4 = [[[4, 11], [11, 11]], [[2, 9], [13, 9]], [[1, 9], [14, 8], [5, 7]], [[0, 9], [15, 8], [4, 6], [11, 6]]]
/** Las mismas hojas, mas bajas, para que asomen las flores. */
const lower = (tips, by) => tips.map(list => list.map(([x, y]) => [x, Math.min(13, y + by)]))
const grassy = [[[5, 9], [10, 9]], [[3, 6], [12, 6]], [[1, 6], [13, 5], [5, 3]], [[0, 7], [15, 7], [4, 2], [11, 2]]]
const silverLeaf = tones('#c4d6c4', '#5f8a68', '#9ab8a0', '#3f6a50', '#5c3a4c', '#7a5a68')
const schilleriana = tones('#fbe0ee', '#f2b4d2', '#e59abf', '#cc78a4', '#9a4f78', '#7a5a68', { w: '#fff3b0' })
const ruffled = tones('#f9d4f0', '#e79ad8', '#d678c4', '#b4509e', '#7d2f6c', '#6d8a4a', { w: '#f7c93a' })
const vandaBlue = tones('#b9bcfb', '#9ea2f2', '#8488e4', '#6a6cd0', '#3d3a8c', '#6d8a4a', { w: '#f3efff' })
const nobile = tones('#fbe3f3', '#f4bfe0', '#e693cb', '#c46aa8', '#6b1f4e', '#8a8a4a', { w: '#fff0c0' })
const dancer = tones('#fff27a', '#fbd92e', '#e6b820', '#a8701e', '#7a4a1c', '#7a8f4a', { w: '#fff8b8' })
const lowianum = tones('#d2e07c', '#bcd070', '#9ab850', '#76943c', '#b0302a', '#6d8a4a', { w: '#f7efc8' })
const slipper = tones('#fbfbe8', '#c8d47a', '#b98a48', '#8f5f30', '#64401f', '#5c4a38', { w: '#6b3a2a' })
const jewel = tones('#5a3540', '#48293a', '#3b202e', '#2b1720', '#1d0f16', '#8a4a50', { v: '#84454a' })
const pods = { pollinated: tones('#b4cc7a', '#8aa860', '#6f9048', '#567238', '#3f5528', '#6d8a4a'), fruit: tones('#cfa866', '#a8834a', '#8a683a', '#6b4e2b', '#4a351d', '#7a5a34') }
/** Las varas de cada una, de joven y de adulta: donde acaban y donde van las flores. */
const spikes = {
	phalaenopsis_amabilis: { flower: 'orchid', petals: orchid, stem: orchid.s, sag: 5, to: [[11, 4], [13, 4]], spots: [[[7, 1]], [[9, 4], [1, 2], [5, 0]]] },
	phalaenopsis_schilleriana: { flower: 'orchid', petals: schilleriana, stem: '#7a4a58', to: [[12, 4], [14, 5]], spots: [[[8, 2]], [[9, 5], [5, 0], [0, 3]]] },
	cattleya_labiata: { flower: 'cattleya', petals: ruffled, stem: '#6d8a4a', to: [[8, 4], [9, 4]], spots: [[[5, 0]], [[2, 4], [7, 0]]] },
	vanda_coerulea: { flower: 'vanda', petals: vandaBlue, stem: '#6d8a4a', to: [[12, 3], [13, 3]], spots: [[[9, 1]], [[11, 1], [6, 0], [8, 6]]] },
	dendrobium_nobile: { flower: 'nobile', petals: nobile, stem: '#a8a85a', sag: 1, to: [[11, 3], [12, 1]], spots: [[[8, 3]], [[10, 0], [5, 3], [9, 6]]] },
	oncidium_sphacelatum: { flower: 'dancer', petals: dancer, stem: '#7a8f4a', to: [[13, 2], [15, 2]], spots: [[[11, 1], [9, 4]], [[13, 0], [9, 0], [13, 5], [6, 3], [9, 6], [2, 5]]] },
	cymbidium_lowianum: { flower: 'cymbidium', petals: lowianum, stem: '#6d8a4a', to: [[12, 4], [14, 6]], spots: [[[9, 2]], [[11, 4], [5, 1], [6, 7]]] },
	paphiopedilum_insigne: { flower: 'slipper', petals: slipper, stem: '#7a4a48', to: [[8, 5], [8, 4]], spots: [[[5, 1]], [[5, 0]]] },
	ludisia_discolor: { flower: 'vandaTiny', petals: spathe, stem: '#8a4a50', sag: 1, to: [[9, 2], [9, 1]], spots: [[[8, 0]], [[8, 0], [6, 3], [9, 5]]] },
}
const jadeTree = () => stages(age => {
	const image = canvas(age), tips = [[[5, 11], [9, 10]], [[4, 9], [10, 8], [7, 6]], [[3, 8], [11, 7], [7, 3], [5, 11]], [[2, 8], [12, 7], [4, 3], [10, 2], [7, 6], [7, 0]]][age]
	if (!loose()) { line(image, [7, 15], [7, 12], jade.s); line(image, [8, 15], [8, 12], '#6f583c') }
	each(tips, ([x, y]) => line(image, [7, 12], [x + 1, y + 2], jade.s))
	each(tips, ([x, y]) => { stamp(image, 'fat', x - 2, y, jade); stamp(image, 'fat', x + 1, y + 1, jade, F) })
	return image
})
const rosette = [
	['......dh', '....dkhl', '....khlk'], ['.......d', '....d.hl', '..d.hkhl', '..hlkhlk', '...khlkm'], ['.......d', '....d.hl', '..d.hlkh', '..hlkhll', '.dkhlkhl', '..hhlkmk', '...kkmkk'],
	['.......d', '....d.hl', '...dhlkh', '.d.hhlkl', '.hlkhlkh', 'd.hlkhll', 'hhlkhlkl', '.khhlkhl', '...kkmkk'],
].map(half => mirrored(half, echeveria))
const spiky = [
	['....w..h', '.....hdw', '......hd'], ['..h..h.w', '...w.h.d', 'h...whdw', '..wdhwhd', '....dwdk'], ['..h..h.h', '..w..w.w', 'h..hh.hd', '.wd.wdhw', '...hdhwd', '.hwdhwdk', '...dkdkk'],
	['...h..hh', 'h..w..wh', '.w..h.hd', '..hdwdhw', 'h..hhdhd', '.wdhdwhw', '...hwdhd', '.hhwdhwd', '..ddkdkk'],
].map(half => mirrored(half, { ...haworthia, h: '#6aa06a', d: '#2f6240', w: '#eef4ea' }))

const boston = { free: [
	['....h..h', '...hlh.l', '...ls.hs', '...h.lsl', '.....dds'], ['.......h', '..h..hls', '.hlh..ls', 'hls.h.hs', 'ls.hslls', 'h.hls.hs', '..l.slls', '..h..lds', '......ds'],
	['.......h', '......hl', '..h..hls', '.hlh..ls', 'hls.h.hs', 'lsh.slls', 's..h.lsl', 'h.hls.hs', '.hlhslls', 'hls..hls', 'ls...lds', 'h.....ds'],
	['.......h', '..h...hl', '.hlh.hls', 'hls.h.ls', 'lsh.slhs', 'sl.h.lsl', 'h.hls.hs', 'l..lslls', '..h.lshs', '.hlhh.ls', 'hlslsl.s', 'ls.l.lss', 'sl...hls', 'h....lds', '......ds'],
].map(half => mirrored(half, { ...fern, s: '#3f7a2e' })) }
const lobed = { free: [
	['....h..h', '...lsh.l', '..h.sl.s', '....lsds', '.....dds'], ['..h.....', '.hlh...h', '.lsl..hl', 'h.sl.hls', 'lhs...ls', '..slh.hs', '...sl..s', '....sdds', '.....dds'],
	['..h.....', '.hlh...h', '.lsl..hl', 'h.sl.hls', 'lhs...ls', '.lslh.hl', '..s..hls', '..lsl.ls', '...sl..s', '....sl.s', '.....sds', '.....dds'],
	['...h...h', '..hlh.hl', '.hlsl.ls', '.lhs.hls', 'h.lsh.ls', 'lhsl..hl', '.lslh.ls', 'h.s..hls', 'lhslh.ls', '.lsl...s', '..sl...s', '...slh.s', '....slds', '.....dss', '......ds'],
].map(half => mirrored(half, bluestar)) }

// La cabeza del ave: pico a la derecha, cresta naranja y lengua azul. El tallo entra por la izquierda.
const bird = ['...o....o....', '.o.oq..oq..b.', '.oq.oq.oq.bb.', '..oq.oooqbb..', '...oqooqbbn..', '.gggroqbbn...', 'sggrrrrrrrkkk', 's.gggrrkk....', 's............']
const birds = { flower: { o: '#ff9a2e', q: '#e8641c', b: '#4a6cf0', n: '#2b3fa8', g: '#5f9a4c', r: '#c2486a', k: '#7d2f4c' }, pollinated: { g: '#5f9a4c', r: '#7a9a4a', k: '#4c7038' }, fruit: { o: '#e8641c', g: '#8a6a42', r: '#6b4c2e', k: '#4a3320' } }
/** Flores del ave del paraiso, en 32x32: tres varas que asoman sobre las hojas. */
export function paradise(state) {
	const image = new Image(32, 32), tones = birds[state]
	for (const [x0, y0, flip] of [[2, 6, true], [18, 4, false], [9, 0, false]]) {
		const foot = flip ? x0 + 12 : x0
		line(image, [15, 31], [foot, y0 + 14], '#4f7f3c'); line(image, [foot, y0 + 14], [foot, y0 + 6], '#6f9f4c')
		bird.forEach((row, y) => [...row].forEach((ch, x) => { const color = ch === 's' ? '#6f9f4c' : state === 'fruit' && ch === 'o' && y < 4 ? null : tones[ch]; if (color) image.set(x0 + (flip ? 12 - x : x), y0 + y, color) }))
	}
	return image
}

/** Todas, con el mismo formato que en sprites.mjs. */
export const houseplants = {
	epipremnum_marble_queen: () => climber(pothos, { small: 'small', mid: 'plain' }, 'marble', pale),
	epipremnum_neon: () => climber(neon, { small: 'small', mid: 'plain' }),
	epipremnum_pinnatum: () => climber(blue, { small: 'glossySmall', mid: 'long' }),
	scindapsus_pictus: () => climber(satinDark, { small: 'small', mid: 'plain' }, 'stars', silvery),
	syngonium_podophyllum: () => climber(arrowhead, { small: 'arrowSmall', mid: 'arrow' }),
	philodendron_hederaceum: () => climber(sweetheart, { small: 'small', mid: 'plain' }),
	philodendron_brasil: () => climber(sweetheart, { small: 'small', mid: 'plain' }, 'middle', limeStripe),
	zamioculcas_zamiifolia: () => ferny(waxy, { counts: [2, 3, 3, 5], spread: 0.85, fall: 0.12, leaf: 1.6, gap: 2.2, lean: 0.8, sag: 1, bare: 0.2, droop: 0 }),
	spathiphyllum_wallisii: () => clump(glossy, 'glossySmall', 'glossy', [, , [['spathe', 9, 0, spathe]], [['spathe', 10, 0, spathe], ['spathe', 1, 1, spathe]]]),
	aglaonema_commutatum: () => clump(aglaonema, 'lanceSmall', 'lance'),
	dieffenbachia_seguine: () => ({ free: [...clump(dumb, 'lanceSmall', 'lance').free.slice(0, 3), bush([['lanceHuge', 10, 0], ['lanceHuge', 0, 4], ['lanceHuge', 21, 3, F], ['lanceHuge', 3, 16], ['lanceHuge', 18, 15, F]], dumb, 32)] }),
	caladium_bicolor: () => clump(caladium, 'heartTiny', 'heart'),
	anthurium_andraeanum: () => clump(glossy, 'small', 'plain', [, , [['flamingo', 9, 0, flamingo]], [['flamingo', 9, 0, flamingo], ['flamingo', 0, 1, flamingo], ['flamingo', 5, 6, flamingo]]]),
	chamaedorea_elegans: () => ferny(palm, { counts: [2, 3, 3, 5], spread: 1, fall: 0.25, leaf: 2.6, gap: 2, sag: 3, bare: 0.35, droop: 0.6 }),
	howea_forsteriana: () => ferny(kentia, { tall: true, counts: [2, 3, 3, 5], spread: 0.85, fall: 0.22, leaf: 3.4, gap: 2.2, sag: 3, bare: 0.42, droop: 0.9 }),
	dypsis_lutescens: () => ferny(areca, { tall: true, counts: [2, 3, 4, 7], spread: 0.8, fall: 0.22, leaf: 2.5, gap: 1.9, sag: 3, bare: 0.36, lean: 1.1 }),
	rhapis_excelsa: () => handed(kentia, { counts: [4, 5, 6, 8], width: 1.6, spread: 1.9, spots: [[15, 9, 9], [6, 13, 8], [25, 12, 8], [10, 21, 7], [22, 22, 7]] }),
	phoenix_roebelenii: () => stages(age => {
		const image = canvas(age, true), y = [13, 12, 11, 15][age], x = image.width / 2 - 0.5
		trunk(image, '#8a6d4a', '#64492f', y, age === 3 ? 3 : 1, Math.floor(x) - (age === 3 ? 1 : 0))
		each(fan(image, [3, 5, 5, 9][age], { spread: 1.75, reach: [6, 8, 9, 15][age], fall: 0.5, from: [x, y] }), ([tx, ty, k]) => layer(image, palm.k, top => frond(top, [x, y], [tx, ty], { t: palm, leaf: age === 3 ? 3 : 1.6, gap: 1.8, lean: 1.1, sag: 3 * k, bare: 0.1 })))
		return image
	}),
	nephrolepis_exaltata: () => boston,
	adiantum_raddianum: maidenhair,
	asplenium_nidus: () => strappy(nest, { counts: [3, 3, 5, 7], spread: 1.1, fall: 0.12, width: 3.4, sag: 2, shaded: false }),
	platycerium_bifurcatum: () => antlers,
	phlebodium_aureum: () => lobed,
	asparagus_setaceus: () => ferny(maiden, { counts: [2, 3, 4, 5], spread: 1.2, fall: 0.25, leaf: 2.6, gap: 2, lean: 0.3, sag: 4, bare: 0.4, stem: fern.d, droop: 0 }),
	dracaena_trifasciata: () => swords(snake),
	dracaena_laurentii: () => swords(snake, gold.l),
	dracaena_fragrans: () => headed(corn, { counts: [4, 5, 7, 9], width: 3.2, middle: corn.l, heads: [[21, 12, 10], [10, 7, 11]] }),
	dracaena_reflexa: () => headed(song, { counts: [4, 6, 7, 8], width: 3.2, middle: song.d, edge: song.l, heads: [[8, 14, 8], [23, 15, 8], [16, 6, 9]] }),
	dracaena_marginata: () => headed(dragon, { counts: [5, 7, 9, 13], bunch: 6, width: 1, spread: 2.2, bands: 3, heads: [[8, 12, 10], [23, 16, 9], [17, 6, 10]] }),
	chlorophytum_comosum: () => strappy(spider, { counts: [4, 6, 8, 10], bunch: 2, spread: 1.6, fall: 0.6, width: 2, sag: 5, shaded: false }),
	ficus_elastica: () => tree(rubber, { small: 'rubberSmall', mid: 'rubber', big: [['rubberHuge', 11, 0], ['rubberHuge', 2, 3], ['rubberHuge', 21, 5, F], ['rubberHuge', 4, 15], ['rubberHuge', 18, 16, F]] }),
	ficus_tineke: () => tree(rubber, { small: 'rubberSmall', mid: 'rubber', white: () => 'rim', light: tinekeLight, big: [['rubberHuge', 11, 0], ['rubberHuge', 2, 3], ['rubberHuge', 21, 5, F], ['rubberHuge', 4, 15], ['rubberHuge', 18, 16, F]] }),
	ficus_lyrata: () => tree(fiddle, { small: 'small', mid: 'fiddle', big: [['fiddleHuge', 10, 0], ['fiddleHuge', 1, 5], ['fiddleHuge', 20, 3, F], ['fiddle', 5, 16], ['fiddleHuge', 18, 14, F]] }),
	ficus_benjamina: () => stages(age => {
		const image = canvas(age, true), s = image.width / 16, spots = [[[6, 9], [9, 10], [7, 7]], [[4, 8], [10, 8], [7, 4], [6, 10], [10, 5]], [[2, 7], [11, 7], [7, 1], [4, 4], [10, 3], [4, 10], [10, 10]],
			[[13, 0], [18, 1], [9, 3], [22, 4], [5, 7], [26, 8], [15, 5], [12, 8], [20, 8], [2, 12], [28, 13], [8, 12], [24, 12], [16, 11], [4, 17], [26, 18], [11, 16], [20, 16], [1, 18], [7, 20], [23, 21]]][age]
		const top = Math.round(6 * s)
		trunk(image, '#b3a184', '#8b7a5c', top, age === 3 ? 2 : 1)
		const twig = piece.only === null ? spots : spots.map(([x, y]) => [Math.round(image.width / 2 + Math.abs(x - image.width / 2) * 0.9), y])
		each(twig, ([x, y]) => line(image, [image.width / 2 - 1, Math.min(image.height - 3, Math.max(top, y + 5))], [x + 1, y + 1], weeping.s), 3)
		each(twig, ([x, y]) => { stamp(image, 'drop', x, y, weeping); stamp(image, 'drop', x + 1, y + 3, weeping, F); stamp(image, 'drop', x - 2, y + 2, weeping) }, 3)
		return image
	}),
	strelitzia_reginae: () => ({ free: [
		bush([['rubberSmall', 3, 7], ['rubberSmall', 9, 9, F]], paddle), bush([['paddle', 1, 4], ['paddle', 9, 2, F]], paddle), bush([['paddle', 5, 0], ['paddle', 0, 3], ['paddle', 11, 4, F]], paddle),
		bush([['paddleHuge', 11, 7], ['paddleHuge', 1, 9], ['paddleHuge', 22, 10, F], ['paddle', 7, 20], ['paddle', 19, 21, F]], paddle, 32)] }),
	pachira_aquatica: () => handed(money, { counts: [3, 5, 5, 6], width: 2.6, bark: '#a08a62', dark: '#77633f', braided: true, spread: 1.8, spots: [[15, 9, 9], [6, 11, 8], [25, 11, 8], [15, 15, 8]] }),
	heptapleurum_arboricola: () => handed(umbrella, { counts: [4, 5, 6, 7], width: 2, bark: '#8f7d5c', dark: '#6b5b40', spread: 2.1, spots: [[15, 7, 7], [6, 9, 7], [25, 10, 7], [9, 18, 7], [23, 20, 7]] }),
	goeppertia_orbifolia: () => clump(orbifolia, 'roundSmall', 'round'),
	goeppertia_insignis: () => clump(rattlesnake, 'rattleSmall', 'rattle'),
	maranta_leuconeura: () => clump(maranta, 'prayerSmall', 'prayer'),
	begonia_maculata: () => clump(polka, 'wingSmall', 'wing'),
	pilea_peperomioides: () => clump(coin, 'coinSmall', 'coin'),
	peperomia_argyreia: () => clump(watermelon, 'melonSmall', 'melon'),
	tradescantia_zebrina: () => clump(zebrina, 'stripeSmall', 'stripe'),
	hoya_carnosa: () => climber(hoya, { small: 'waxSmall', mid: 'wax' }),
	hedera_helix: () => climber(ivy, { small: 'ivySmall', mid: 'ivy' }),
	aloe_vera: () => strappy(aloe, { counts: [3, 5, 5, 7], bunch: 2, spread: 1, fall: 0.05, width: 3.2, sag: 0, shaded: false }),
	crassula_ovata: jadeTree,
	echeveria_elegans: () => ({ free: rosette }),
	haworthiopsis_attenuata: () => ({ free: spiky }),
	phalaenopsis_amabilis: moth,
	phalaenopsis_schilleriana: orchidOf(silverLeaf, [[[4, 12], [11, 12]], [[2, 11], [13, 10]], [[1, 11], [14, 11], [4, 9]], [[0, 11], [15, 11], [3, 9], [12, 9]]], { width: 3, sag: 1, name: 'phalaenopsis_schilleriana' }),
	cattleya_labiata: orchidOf(orchidLeaf, lower([[[5, 10], [10, 10]], [[4, 7], [11, 8]], [[3, 6], [12, 6], [8, 5]], [[2, 6], [13, 6], [5, 4], [11, 4]]], 4), { width: 3, sag: 0, name: 'cattleya_labiata' }),
	vanda_coerulea: orchidOf(palm, fan4, { width: 2, sag: 2, name: 'vanda_coerulea' }),
	dendrobium_nobile: orchidOf(orchidLeaf, lower([[[6, 9], [9, 10]], [[4, 6], [11, 7]], [[3, 4], [12, 5], [8, 2]], [[2, 3], [13, 4], [6, 1], [10, 0]]], 6), { width: 2, sag: 0, cane: '#a8a85a', name: 'dendrobium_nobile' }),
	oncidium_sphacelatum: orchidOf(kentia, lower(grassy, 5), { name: 'oncidium_sphacelatum' }),
	cymbidium_lowianum: orchidOf(palm, lower(grassy, 5), { name: 'cymbidium_lowianum' }),
	paphiopedilum_insigne: orchidOf(orchidLeaf, fan4.map(tips => tips.map(([x, y]) => [x, y + 2])), { width: 2.6, sag: 1, name: 'paphiopedilum_insigne' }),
	ludisia_discolor: () => clump(jewel, 'jewelSmall', 'jewel', loose() || piece.only !== null ? undefined : [, , [['vandaTiny', 8, 0, spathe]], [['vandaTiny', 8, 0, spathe], ['vandaTiny', 5, 2, spathe]]]),
	streptocarpus_ionanthus: () => clump(violetLeaf, 'small', 'violetLeaf', [, , [['violet', 6, 3, violet]], [['violet', 4, 3, violet], ['violet', 8, 2, violet], ['violet', 7, 6, violet]]]),
}

/** Las que en el icono son un dibujo de una pieza, hoja a hoja para el juego. */
export const leafy = {
	nephrolepis_exaltata: () => ferny(fern, { counts: [3, 4, 6, 6], spread: 1.35, fall: 0.45, leaf: 2.4, gap: 1.7, sag: 4, bare: 0.1 }),
	phlebodium_aureum: () => ferny(bluestar, { counts: [2, 3, 5, 6], spread: 1.1, fall: 0.25, leaf: 2.8, gap: 2.4, sag: 3, bare: 0.3, fat: true }),
	platycerium_bifurcatum: () => ({ free: antlers.free.map((image, age) => {
		// Medio dibujo por pieza, mas o menos hundido.
		const out = new Image(16, 16), down = Math.floor(luck(1) * 4)
		if (loose() && piece.only <= age + 1) for (let y = 0; y < 16 - down; y++) for (let x = 8; x < 16; x++) { const i = (y * 16 + x) * 4; if (image.data[i + 3]) out.set(x, y + down, [...image.data.subarray(i, i + 3)]) }
		return out
	}) }),
	echeveria_elegans: () => strappy(echeveria, { counts: [3, 4, 5, 6], bunch: 2, spread: 1.5, fall: 0.1, width: 4.4, sag: 0, scale: 0.7, shaded: false }),
	haworthiopsis_attenuata: () => strappy(haworthia, { counts: [3, 4, 5, 6], bunch: 2, spread: 1.2, fall: 0.05, width: 2.8, sag: 0, scale: 0.85, shaded: false, edge: haworthia.h, bands: 2 }),
}
