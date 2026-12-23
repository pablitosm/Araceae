// Hoja al estilo de vanilla: pocos pixeles, pocos tonos y sin ruido. Peciolo arriba y punta abajo.
import { Image, rgb } from './png.mjs'

const mix = (a, b, t) => a.map((v, i) => Math.round(v + (b[i] - v) * t))
const hash = (x, y, seed) => { let h = Math.imul(x * 374761393 + y * 668265263 + seed * 69069, 1274126177); h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967296 }

/** Que pixeles son claros. dx: lado con signo; level: 0 casi verde, 1 a medias, 2 albina. */
const patterns = {
	// Media hoja y algun parche al otro lado.
	sector: (dx, py, level, seed) => level === 2 || hash(Math.floor((dx + 8) / 3), Math.floor(py / 3), seed) > (level ? (dx > 0 ? 0.3 : 0.75) : 0.88),
	// Motas sueltas por toda la hoja.
	stars: (dx, py, level, seed) => hash(Math.floor((dx + 8) / 2), Math.floor(py / 2), seed) > 0.68,
	// Vetas que siguen los nervios.
	streaks: (dx, py, level, seed) => hash(dx > 0 ? 1 : 0, py - Math.floor(Math.abs(dx) / 2), seed) > 0.62 && Math.abs(dx) > 1,
}

/** Lado del dibujo en pixeles; impar, para que el nervio central sea de uno. */
export const ADULT = 15, YOUNG = 7

export function leaf(def, level = 1, seed = 1, size = ADULT) {
	const { width, base, dark, vein, gap = 4, attach = 0.2, taper = 0.85, splits, holes, sheen, pattern, patternColor, edge } = def
	const image = new Image(16, 16), centre = (size - 1) / 2, small = size < 10, period = small ? 3 : gap, top = Math.round(attach * size)
	const row = (ax, py) => (((py - top - Math.floor(ax / 2)) % period) + period) % period
	const half = py => {
		if (py < 0 || py >= size) return -1
		const u = (py + 0.5 - top) / (size - top)
		return Math.round(centre * width * (u >= 0 ? Math.cos(u * Math.PI / 2) ** taper : Math.sqrt(1 - (u * (size - top) / (top + 1)) ** 2 * 0.7)))
	}
	const solid = (dx, py) => { const ax = Math.abs(dx); return ax <= half(py) && !(py < top && ax < (py < top - 1 ? 2 : 1)) }
	const inside = (dx, py) => {
		const ax = Math.abs(dx), h = half(py), r = row(ax, py)
		if (!solid(dx, py)) return false
		if (small) return true
		if (splits && ax >= splits && r === 2 && py < size - 3) return false
		if (holes && ax >= holes[0] && ax <= h - holes[1] && r >= holes[2] && r <= holes[3]) return false
		return true
	}
	const light = rgb(base), shade = rgb(dark), lines = rgb(vein)
	for (let py = 0; py < size; py++) for (let dx = -centre; dx <= centre; dx++) {
		if (!inside(dx, py)) continue
		const ax = Math.abs(dx), r = row(ax, py), rim = !solid(dx + Math.sign(dx || 1), py) || !solid(dx, py + 1)
		const isVein = dx === 0 && py >= top || r === 0 && ax > 0 && !rim
		// Tres tonos: claro bajo el nervio, medio y sombra en el borde.
		let c = rim ? (edge ? rgb(edge) : shade) : r === 1 ? light : mix(light, shade, 0.45)
		if (sheen && r !== 0 && !rim && ax > 0) c = r === 1 ? rgb(sheen) : mix(light, rgb(sheen), 0.35)
		if (isVein) c = lines
		if (pattern && patterns[pattern](dx, py, level, seed)) {
			const pale = rgb(patternColor)
			c = isVein ? mix(pale, light, 0.22) : rim ? mix(pale, shade, 0.2) : pale
		}
		image.set(dx + centre, py, c)
	}
	return image
}
