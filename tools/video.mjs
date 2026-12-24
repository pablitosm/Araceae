// Monta el video de presentacion.   node tools/video.mjs <tomas> <salida.mp4> <ffmpeg> <fuente>
// tomas: lo que deja  ARACEAE_VIDEO=all ARACEAE_VIDEO_DIR=<tomas> ./gradlew runClientGameTest ; fuente: carpeta con assets/minecraft sacada del cliente, para los rotulos.
// La casa de la primera toma y la ultima:  node tools/house.mjs <carpeta> <repo> 200  y ARACEAE_VIDEO_HOUSE=<carpeta>/data/casa/function/construir.mcfunction
// La musica se compone aqui mismo: no hay derechos de nadie.
import { execFile, execFileSync } from 'node:child_process'
import { existsSync, mkdirSync, readFileSync, readdirSync, writeFileSync } from 'node:fs'
import { promisify } from 'node:util'
import { Image } from './png.mjs'
const [shots, out, ffmpeg, font] = process.argv.slice(2), FPS = 30, CROSS = 0.4, run = promisify(execFile)
const work = out.replace(/\.mp4$/, '-partes'); mkdirSync(work, { recursive: true })

/** Toma, y sus rotulos: [titulo, frase, desde, hasta] en fotogramas. */
const FILM = [
	['house', [['Araceae', '70 plantas de interior para Minecraft', 8, 125, true]]],
	['pool', [['Llena tu casa de plantas', 'Todas existen en la vida real']]],
	['plants', [['70 plantas', 'Monsteras, filodendros, anturios y potos', 0, 84], ['70 plantas', 'Palmeras, ficus y dracenas', 84, 164], ['70 plantas', 'Helechos, calateas, suculentas y flores', 164, 240]]],
	['wild', [['Búscalas en la naturaleza', 'Sobre todo en la selva; también en pantanos, sabanas y bosques']]],
	['grow', [['Crecen hoja a hoja', 'Cada una a su manera; las trepadoras suben por el tutor']]],
	['water', [['Riégalas', 'Con sed se ponen mustias; con demasiada agua se pudren']]],
	['light', [['Vigila la luz', 'Con poca se ponen amarillas; el sol directo las quema']]],
	['ill', [['Se ponen enfermas', 'Raíz podrida, hongos, araña roja y cochinilla']]],
	['cure', [['Todo tiene cura', 'Fungicida, jabón o tijeras, según el mal']]],
	['cut', [['Saca esquejes', 'Corta con las tijeras y planta cada trozo en un vasito']]],
	['cross', [['Cruza sus flores', 'Lleva el polen de una a otra y consigue híbridos']]],
	['pots', [['24 macetas', 'De barro, esmaltadas, de mimbre, con patas o con carita']]],
	['books', [['El medidor y la guía te lo cuentan todo', '']]],
	['end', [['Araceae', 'Fabric · Minecraft 26.4.1', 20, 165, true]]],
]

// --- Rotulos con la letra del juego
const glyphs = {}
for (const p of JSON.parse(readFileSync(`${font}/assets/minecraft/font/include/default.json`, 'utf8')).providers) {
	if (p.type !== 'bitmap') continue
	const file = `${font}/assets/minecraft/textures/${p.file.replace('minecraft:', '')}`
	if (!existsSync(file)) continue
	const head = readFileSync(file), W = head.readUInt32BE(16), H = head.readUInt32BE(20), data = execFileSync(ffmpeg, ['-v', 'error', '-i', file, '-f', 'rawvideo', '-pix_fmt', 'rgba', '-'], { maxBuffer: 1 << 26 })
	const rows = p.chars.map(r => [...r]), w = W / rows[0].length, h = H / rows.length
	rows.forEach((row, r) => row.forEach((c, k) => {
		if (c === '\0' || glyphs[c]) return
		const dots = []; let wide = 0
		for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) if (data[((r * h + y) * W + k * w + x) * 4 + 3] > 127) { dots.push([x, y - p.ascent]); wide = Math.max(wide, x + 1) }
		glyphs[c] = { dots, wide: wide + 1 }
	}))
}
glyphs[' '] = { dots: [], wide: 4 }
const width = (text, k) => [...text].reduce((n, c) => { if (!glyphs[c]) throw Error('sin letra ' + c); return n + glyphs[c].wide * k }, -k)
function write(image, text, x, base, k, color) {
	for (const [dx, c] of [[k, [20, 26, 18, 230]], [0, color]]) {
		let at = x
		for (const ch of text) { for (const [gx, gy] of glyphs[ch].dots) for (let j = 0; j < k; j++) for (let i = 0; i < k; i++) image.set(at + gx * k + i + dx, base + gy * k + j + dx, color === c ? color : c); at += glyphs[ch].wide * k }
	}
}
function caption(path, title, phrase, big) {
	const image = new Image(1920, 1080), a = big ? 16 : 6, b = big ? 5 : 4, w = Math.max(width(title, a), phrase ? width(phrase, b) : 0), y0 = big ? 380 : 28
	const h = phrase ? (big ? 7 * a + 7 * b + 100 : 7 * a + 7 * b + 62) : 7 * a + 40, x0 = Math.round(960 - w / 2) - (big ? 60 : 36), x1 = 1920 - x0
	for (let y = y0; y < y0 + h; y++) for (let x = x0; x < x1; x++) {
		const edge = Math.min(x - x0, x1 - 1 - x), rim = Math.min(y - y0, y0 + h - 1 - y)
		if (edge < 6 && rim < 6) continue
		image.set(x, y, edge < 6 || rim < 6 ? [126, 168, 92, 215] : [18, 28, 20, 175])
	}
	const pad = big ? 36 : 22
	write(image, title, Math.round(960 - width(title, a) / 2), y0 + pad + 7 * a, a, [250, 248, 236, 255])
	if (phrase) write(image, phrase, Math.round(960 - width(phrase, b) / 2), y0 + h - pad, b, [196, 222, 160, 255])
	image.save(path)
}

// --- Musica: acordes suaves, un arpegio de cuerda pulsada y una melodia de cinco notas
function music(path, seconds) {
	const R = 44100, N = Math.ceil(seconds * R), L = new Float32Array(N), Rr = new Float32Array(N), bars = Math.round((seconds - 4) / 3.1), bar = (seconds - 4) / bars, hz = m => 440 * 2 ** ((m - 69) / 12)
	let seed = 7; const rnd = () => (seed = (seed * 16807) % 2147483647) / 2147483647
	const add = (i, v, pan) => { if (i >= 0 && i < N) { L[i] += v * (1 - pan); Rr[i] += v * pan } }
	const pluck = (t, note, gain, pan, bright = 0.5) => {
		// La cuerda mide un numero entero de muestras y medio: se lee un poco mas deprisa o despacio para que afine.
		const size = Math.round(R / hz(note) - 0.5), rate = (size + 0.5) * hz(note) / R, ring = new Float32Array(size), from = Math.round(t * R); let low = 0
		for (let i = 0; i < size; i++) { low += (rnd() * 2 - 1 - low) * bright; ring[i] = low }
		const long = Math.min(R * 2.6, N - from), string = new Float32Array(Math.ceil(long * rate) + 2)
		for (let i = 0, k = 0; i < string.length; i++) { const next = (k + 1) % size; string[i] = ring[k]; ring[k] = (string[i] + ring[next]) * 0.498; k = next }
		for (let i = 0; i < long; i++) { const p = i * rate, j = Math.floor(p), v = string[j] + (string[j + 1] - string[j]) * (p - j); add(from + i, v * gain * Math.min(1, i / 60) * (1 - i / long), pan) }
	}
	const pad = (t, long, note, gain) => { const from = Math.round(t * R), n = Math.round(long * R); for (let i = 0; i < n; i++) { const u = i / R, e = Math.min(1, u / 0.9, (long - u) / 0.9), f = hz(note) * 2 * Math.PI; add(from + i, gain * e * (Math.sin(f * u) + 0.6 * Math.sin(f * 1.003 * u + 1) + 0.18 * Math.sin(f * 2 * u)), 0.5) } }
	const CHORDS = [[48, 55, 59, 64], [45, 52, 55, 60], [41, 48, 52, 57], [43, 50, 57, 59], [40, 47, 55, 59], [45, 52, 55, 60], [41, 48, 52, 57], [43, 50, 55, 62]], FIVE = [72, 74, 76, 79, 81, 84]
	const TUNE = [[0, 2], [3, 3], [4, 4], [6, 3]], ANSWER = [[0, 2], [2, 1], [5, 0]]
	for (let b = 0; b < bars; b++) {
		const chord = CHORDS[b % 8], t = b * bar, e = bar / 8
		pad(t, bar + 0.8, chord[0] - 12 + (chord[0] < 43 ? 12 : 0), 0.05); chord.slice(1).forEach(n => pad(t, bar + 0.8, n, 0.022))
		;[0, 2, 1, 3, 2, 3, 1, 2].forEach((c, i) => pluck(t + i * e + rnd() * 0.012, chord[c] + 12, (b < 2 ? 0.1 : 0.15) * (i % 4 ? 0.8 : 1), 0.35 + 0.3 * rnd(), 0.4))
		if (b >= 2) for (const [i, n] of b % 2 ? ANSWER : TUNE) pluck(t + i * e, FIVE[(n + (b >> 2) % 3) % 6], 0.24, 0.58, 0.62)
	}
	;[48, 55, 60, 64, 67, 72].forEach((n, i) => pluck(bars * bar + i * 0.09, n, 0.2, 0.3 + i * 0.08, 0.5)); pad(bars * bar, 3.8, 48, 0.05); pad(bars * bar, 3.8, 55, 0.025); pad(bars * bar, 3.8, 64, 0.022)
	// Un poco de sala.
	for (const [side, combs] of [[L, [1557, 1617, 1491, 1422]], [Rr, [1580, 1640, 1514, 1445]]]) {
		const dry = side.slice(), wet = new Float32Array(N)
		for (const d of combs) { const line = new Float32Array(N); for (let i = 0; i < N; i++) { line[i] = dry[i] + (i >= d ? line[i - d] * 0.8 : 0); wet[i] += line[i] * 0.25 } }
		for (const d of [225, 556]) { const line = new Float32Array(d); for (let i = 0; i < N; i++) { const o = line[i % d], v = wet[i] + o * 0.5; line[i % d] = v; wet[i] = o - v * 0.5 } }
		for (let i = 0; i < N; i++) side[i] = dry[i] * 0.8 + wet[i] * 0.22
	}
	let peak = 0; for (let i = 0; i < N; i++) peak = Math.max(peak, Math.abs(L[i]), Math.abs(Rr[i]))
	const wav = Buffer.alloc(44 + N * 4); wav.write('RIFF'); wav.writeUInt32LE(36 + N * 4, 4); wav.write('WAVEfmt ', 8); wav.writeUInt32LE(16, 16); wav.writeUInt16LE(1, 20); wav.writeUInt16LE(2, 22); wav.writeUInt32LE(R, 24); wav.writeUInt32LE(R * 4, 28); wav.writeUInt16LE(4, 32); wav.writeUInt16LE(16, 34); wav.write('data', 36); wav.writeUInt32LE(N * 4, 40)
	for (let i = 0; i < N; i++) { const fade = Math.min(1, i / R, (N - i) / (R * 1.5)); wav.writeInt16LE(Math.round(L[i] / peak * 26000 * fade), 44 + i * 4); wav.writeInt16LE(Math.round(Rr[i] / peak * 26000 * fade), 46 + i * 4) }
	writeFileSync(path, wav)
}

// --- Montaje: cada toma con sus rotulos, y luego todas fundidas
async function part([name, captions]) {
	const frames = readdirSync(`${shots}/${name}`).filter(f => /^\d+\.png$/.test(f)).length, args = ['-v', 'error', '-y', '-framerate', `${FPS}`, '-i', `${shots}/${name}/%04d.png`], graph = []
	let last = '0:v'
	captions.forEach(([title, phrase, from = 5, to = frames, big = false], i) => {
		const file = `${work}/${name}-${i}.png`; caption(file, title, phrase, big)
		args.push('-framerate', `${FPS}`, '-loop', '1', '-t', `${frames / FPS}`, '-i', file)
		const more = captions.length > 1, a = from / FPS, b = Math.min(to, frames) / FPS
		graph.push(`[${i + 1}:v]format=rgba,fade=in:st=${a}:d=${more && i ? 0.12 : 0.3}:alpha=1${name === 'end' ? '' : `,fade=out:st=${b - (more && i < captions.length - 1 ? 0.12 : 0.4)}:d=${more && i < captions.length - 1 ? 0.12 : 0.3}:alpha=1`}[c${i}]`, `[${last}][c${i}]overlay=enable='between(t,${a},${b})'[v${i}]`)
		last = `v${i}`
	})
	await run(ffmpeg, [...args, '-filter_complex', graph.join(';'), '-map', `[${last}]`, '-frames:v', `${frames}`, '-c:v', 'libx264', '-preset', 'ultrafast', '-crf', '8', '-pix_fmt', 'yuv444p', '-threads', '3', `${work}/${name}.mkv`])
	return frames / FPS
}
const film = FILM.filter(([name]) => existsSync(`${shots}/${name}`)), long = []
for (let i = 0; i < film.length; i += 3) long.push(...await Promise.all(film.slice(i, i + 3).map(part)))
const total = long.reduce((a, b) => a + b) - CROSS * (film.length - 1); music(`${work}/musica.wav`, total)
let at = 0, last = '0:v'; const graph = []
for (let i = 1; i < film.length; i++) { at += long[i - 1] - CROSS; graph.push(`[${last}][${i}:v]xfade=transition=fade:duration=${CROSS}:offset=${at.toFixed(3)}[x${i}]`); last = 'x' + i }
graph.push(`[${last}]fade=in:st=0:d=0.5,fade=out:st=${(total - 0.9).toFixed(3)}:d=0.9,format=yuv420p[v]`)
await run(ffmpeg, ['-v', 'error', '-y', ...film.flatMap(([name]) => ['-i', `${work}/${name}.mkv`]), '-i', `${work}/musica.wav`, '-filter_complex', graph.join(';'), '-map', '[v]', '-map', `${film.length}:a`, '-c:v', 'libx264', '-preset', 'medium', '-crf', '19', '-r', `${FPS}`, '-c:a', 'aac', '-b:a', '192k', '-movflags', '+faststart', '-threads', '8', out])
console.log(total.toFixed(1), 's', film.map(([n], i) => n + ' ' + long[i].toFixed(1)).join(', '))
