// El dibujo del libro del medidor, todo en una hoja de 512x512. MeterScreen sabe donde esta cada pieza.
import { Image, rgb } from './png.mjs'

const sheet = new Image(512, 512)
const mix = (a, b, t) => rgb(a).map((v, i) => Math.round(v + (rgb(b)[i] - v) * t))
const noise = (x, y) => { const s = Math.sin(x * 127.1 + y * 311.7) * 43758.5453; return s - Math.floor(s) }
const rect = (x, y, w, h, color) => { for (let j = y; j < y + h; j++) for (let i = x; i < x + w; i++) sheet.set(i, j, color) }
/** Rectangulo con las esquinas comidas. */
const round = (x, y, w, h, r, color) => { for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) { const dx = Math.max(r - i, i - (w - 1 - r), 0), dy = Math.max(r - j, j - (h - 1 - r), 0); if (dx + dy <= r || dx * dx + dy * dy <= r * r) sheet.set(x + i, y + j, typeof color === 'function' ? color(i, j) : color) } }
const draw = (x, y, rows, colors) => rows.forEach((row, j) => [...row].forEach((ch, i) => colors[ch] && sheet.set(x + i, y + j, colors[ch])))

// --- Tapa de cuero verde, 300x200, con pespunte y esquinas doradas.
const [W, H, MID] = [300, 200, 150]
round(0, 0, W, H, 4, '#18281c')
round(1, 1, W - 2, H - 2, 3, (i, j) => mix(i < 1 || j < 1 ? '#5a8059' : '#3a5c40', '#27402c', noise(i >> 1, j >> 1) * 0.45 + (i > W - 5 || j > H - 5 ? 0.5 : 0)))
rect(MID - 7, 1, 14, H - 2, '#2b4530'); for (const x of [MID - 8, MID + 7]) rect(x, 1, 1, H - 2, '#1f3324')
for (let i = 14; i < W - 14; i++) if (i % 5 < 3 && Math.abs(i - MID) > 9) { sheet.set(i, 3, '#c9a24a'); sheet.set(i, H - 4, '#a98235') }
for (let j = 14; j < H - 14; j++) if (j % 5 < 3) { sheet.set(3, j, '#c9a24a'); sheet.set(W - 4, j, '#a98235') }
for (let j = 0; j < 13; j++) for (let i = 0; i + j < 13; i++) {
	if (i + j < 2) continue
	const color = i + j === 12 || i + j === 2 || !i || !j ? '#8a6424' : i === 1 || j === 1 ? '#f4dc8c' : (i - j) % 4 === 0 && i + j > 5 ? '#b98d35' : '#dcb556'
	for (const [x, y] of [[i, j], [W - 1 - i, j], [i, H - 1 - j], [W - 1 - i, H - 1 - j]]) sheet.set(x, y, color)
}
// --- Hojas: el canto del taco a los lados y el papel, mas oscuro hacia el lomo.
rect(6, 6, W - 12, H - 11, '#7d6340')
for (let i = 0; i < 4; i++) { const c = i % 2 ? '#d9c79c' : '#efe2be'; rect(7 + i, 7, 1, H - 14 + i % 2, c); rect(W - 8 - i, 7, 1, H - 14 + i % 2, c) }
for (let i = 0; i < 3; i++) rect(9, H - 9 + i, W - 18, 1, i % 2 ? '#d9c79c' : '#c6b083')
for (let y = 6; y < H - 9; y++) for (let x = 10; x < W - 10; x++) {
	const spine = Math.abs(x - MID + 0.5), edge = Math.min(x - 10, W - 11 - x, y - 6, H - 10 - y)
	let c = mix('#f7edd2', '#e6d3a6', Math.max(0, 1 - spine / 16) ** 1.6 * 0.95 + (edge < 5 ? (5 - edge) * 0.07 : 0) + noise(x >> 1, y >> 1) * 0.1)
	if (noise(x * 3, y * 7) > 0.996) c = mix('#e6d3a6', '#b99a68', 0.35)
	if (spine < 1) c = rgb('#a58a5c')
	sheet.set(x, y, c)
}
// Ramita palida para las esquinas sin flecha, como un sello en el papel: mirando a cada lado.
const sprig = ['.............oo..', '............oooo.', '......oo....oooo.', '.....oooo..s.oo..', '.....oooo.s......', '..oo..oo.s..ooo..', '.oooo..s.s.ooooo.', '.oooo...ss..ooo..', '..oo.s.s..s......', '......ss.s..oo...', '.oo....s...oooo..', 'oooo..s.s..oooo..', '.oo.ss....s.oo...', '....s............', '...s.............', '..s..............']
sprig.forEach((row, j) => [...row].forEach((ch, i) => { if (ch !== '.') for (const x of [360 + 16 - i, 380 + i]) sheet.set(x, 200 + j, ch === 'o' ? '#dfd6a9' : '#d3c493') }))

// --- Foto instantanea, 126x108: hueco de 118x88 en 4,4, y sombra.
const [PX, PY] = [320, 0]
for (let j = 2; j < 110; j++) for (let i = 2; i < 128; i++) sheet.set(PX + i, PY + j, [70, 48, 24, 70])
rect(PX, PY, 126, 108, '#d8ccb0'); rect(PX, PY, 125, 107, '#fffdf5'); rect(PX + 3, PY + 3, 120, 90, '#cfc3a6')
// --- Celo, 34x10.
for (let j = 0; j < 10; j++) for (let i = 0; i < 34; i++) if (!((i === 0 || i === 33) && j % 2)) sheet.set(320 + i, 114 + j, [...mix('#efdc9a', '#d8bd6a', noise(i >> 1, j) * 0.6), 190])

// --- Cintas del lado, 18x24: apagada y elegida.
;[['#c4694a', '#8d4430', '#e08a68'], ['#d2a23a', '#94701f', '#eec25e'], ['#4d8f95', '#2e6065', '#74b3b6'], ['#8a6aa5', '#5d4573', '#b294c9'], ['#6f9a4a', '#466a2c', '#9cc471']].forEach(([base, dark, light], n) => [0, 1].forEach(on => {
	const x = 320 + n * 20, y = 128 + on * 26, w = on ? 18 : 14
	for (let j = 0; j < 24; j++) for (let i = 0; i < w; i++) {
		if (i > w - 1 - (4 - Math.abs(Math.abs(j - 11.5) - 7.5) * 0.0) && Math.abs(j - 11.5) < i - (w - 5)) continue
		sheet.set(x + i, y + j, j === 0 || j === 23 ? dark : j === 1 ? light : mix(base, dark, (i < 3 ? 0.45 - i * 0.15 : 0) + noise(i, j) * 0.16 + (on ? 0 : 0.2)))
	}
}))

// --- Iconos de 11x11, en fila cada 12.
const K = { k: '#5a4028', b: '#4a7fd6', B: '#8db4ee', d: '#2f569c', r: '#c4473c', R: '#ec8b7c', D: '#8a2b26', y: '#e6b83a', Y: '#fbe28a', o: '#b9842a', g: '#5c9a3a', G: '#93c768', e: '#3a6a28', w: '#fffdf5', s: '#b8c4c9', S: '#8a989f', t: '#c4694a', T: '#8d4430', m: '#6b4a2e', p: '#8a6443' }
const icons = [
	['.....d', '.....d', '....dbd', '....dbd', '...dbbbd', '..dbBbbbd', '..dBbbbbd', '..dBbbbbd', '..dbBbbbd', '...dbbbd', '....ddd'], // 0 agua
	['', '..DD...DD', '.DrrD.DrrD', 'DrRRrDrrrrD', 'DrRrrrrrrrD', 'DrrrrrrrrrD', '.DrrrrrrrD', '..DrrrrrD', '...DrrrD', '....DrD', '.....D'], // 1 vigor
	['.....o', '.o...o...o', '..o.ooo.o', '...oyyyo', '..oyYYyyo', 'oooyYyyyooo', '..oyyyyyo', '...oyyyo', '..o.ooo.o', '.o...o...o', '.....o'], // 2 luz
	['', '....SSS', '...SwwwS', '.SSwwwwwSS', 'SwwwwwwwwwS', 'SwwwwwwwssS', '.SSSSSSSSS', '..b...b...b', '.b...b...b', '...b...b', '..b...b'], // 3 aire
	['kkkkkkkkkkk', 'kBBBBkBBBYk', 'kBwBBkBBYyk', 'kwBBBkBBBYk', 'kBBBBkBBBBk', 'kkkkkkkkkkk', 'kBBwBkBBBBk', 'kBwBBkBwBBk', 'kGGGGkGGGGk', 'kkkkkkkkkkk', 'kpppppppppk'], // 4 ventana
	['....SSS', '...SwwwS', '...SwwwS', '...SwrwS', '...SwrwS', '...SwrwS', '...SwrwS', '..SwrrrwS', '..SwrRrwS', '..SwrrrwS', '...SSSSS'], // 5 termometro
	['.....e', '..ee.e.ee', '..eGeeeGe', '...eeGee', '.TTTTTTTTT', '.TttttttTT', '..TmmmmmT', '..TttttT', '..TttttT', '...TttT', '...TTTT'], // 6 tierra
	['...kk.kk', '..kppkppk', '..kppkppk', 'kk.kk.kk.kk', 'kpk.....kpk', 'kpk.kkk.kpk', '.k.kpppk.k', '..kpppppk', '..kpppppk', '..kppkppk', '...kk.kk'], // 7 animales
	['', '.........ee', '........eGe', '.......eGe', '.ee...eGe', '.eGe.eGe', '..eGeGe', '...eGe', '....e'], // 8 bien
	['', '.DD.....DD', '.DrD...DrD', '..DrD.DrD', '...DrDrD', '....DrD', '...DrDrD', '..DrD.DrD', '.DrD...DrD', '.DD.....DD'], // 9 mal
	['....kkk', '..kkBBBkk', '..kBwwBBk', '.kBwBBBBBk', '.kBwBBBBBk', '.kBBBBBBBk', '..kBBBBBk', '..kkBBBkkk', '....kkk.kpk', '.........kpk', '..........k'], // 10 lupa
	['.......TT', '......T..T', 'TT...T...T', '.TTTTTTTT.T', '..TtttttT.T', '...TttttT.T', '...TttttTT', '...TttttT', '...TttttT', '...TTTTTT'], // 11 regadera
	['', '.kkkk.kkkk', 'kwwwwkwwwwk', 'kwSSwkwSSwk', 'kwwwwkwwwwk', 'kwSSwkwSSwk', 'kwwwwkwwwwk', 'kwSSwkwSwwk', 'kwwwwkwwwwk', '.kkkk.kkkk', '.....k'], // 12 libro
	['..k.....k', '...k...k', '...kkkkk', 'k.kDrDrDk.k', '.kDrrDrrDk', '..DrrDrrD', 'kkDkrDrkDkk', '..DrrDrrD', '.kDrkDkrDk', 'k..DrDrD..k', '....DDD'], // 13 bicho
	['........eee', '.....eeeGGe', '...eeGGGGGe', '..eGGGGeGGe', '.eGGGGeGGe', '.eGGGeGGGe', 'eGGGeGGGe', 'eGGeGGGe', '.eeGGee', '.keee', 'k'], // 14 hoja
	['...SSSSS', '..SssssSS', '..SsssssSS', '..SSSkpSSS', '.....kpk', '.....kpk', '.....kpk', '.....kpk', '.....kpk', '.....kpk', '......k'], // 15 martillo
]
icons.forEach((rows, n) => draw(320 + n * 12, 184, rows, K))
// --- Flechas de pasar pagina, 16x10: normal y senalada.
const arrow = ['..........aa', '..........aca', 'aaaaaaaaaaacca', 'accccccccccccca', 'acccccccccccccca', 'accccccccccccca', 'aaaaaaaaaaacca', '..........aca', '..........aa']
;[['#a58a5c', '#d9c79c'], ['#3a6a28', '#93c768']].forEach(([a, c], n) => { draw(320 + n * 20, 200, arrow, { a, c }); draw(320 + n * 20, 212, arrow.map(row => [...row.padEnd(16, '.')].reverse().join('')), { a, c }) })

// --- Adorno bajo los titulos, 126x7.
for (let i = 0; i < 126; i++) if (Math.abs(i - 63) > 11) { const far = Math.abs(i - 63); if (far < 52 || i % 3 === 0) sheet.set(i, 211, '#b99a68') }
draw(52, 208, ['..ee.......ee......', '.eGGe.....eGGe.....', 'eGGGGe.T.eGGGGe....', '.eeeeeTtTeeeee.....', '..eGGe.T.eGGe......', '...ee.....ee.......'].map(r => r.padStart(21, '.')), K)
// --- Barra, 126x8, con el fondo hundido.
round(0, 220, 126, 8, 1, '#8a6d45'); rect(1, 221, 124, 6, '#d6c294'); rect(1, 221, 124, 1, '#b99f6c')
// --- Notas pegadas, 126x40: verde si va bien, rosa si no.
;[['#dcebb4', '#b5cd84', '#9ab567'], ['#f8d3bd', '#e6a98c', '#cf8767']].forEach(([paper, low, line], n) => {
	const y = 232 + n * 46
	for (let j = 2; j < 42; j++) for (let i = 2; i < 126; i++) sheet.set(i + 1, y + j, [70, 48, 24, 60])
	rect(0, y, 126, 40, line); for (let j = 0; j < 39; j++) for (let i = 0; i < 125; i++) sheet.set(i, y + j, mix(paper, low, Math.max(0, j - 26) / 30 + noise(i >> 1, j >> 1) * 0.08))
	for (let k = 0; k < 9; k++) for (let i = 0; i <= 8 - k; i++) sheet.set(125 - k, y + 39 - i, i === 8 - k ? line : low)
})
// --- Ficha de cartulina, 126x66, para lo que pide en el juego.
for (let j = 2; j < 73; j++) for (let i = 2; i < 126; i++) sheet.set(i + 1, 326 + j, [70, 48, 24, 60])
rect(0, 326, 126, 71, '#c6b083'); rect(0, 326, 125, 70, '#fffaea'); rect(0, 338, 125, 1, '#e08a68'); for (const y of [350, 361, 372, 383]) rect(0, y, 125, 1, '#cfdde0')

export const bookArt = sheet
