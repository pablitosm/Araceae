// Colores de vanilla: las hojas de Minecraft son oscuras (luz 0.31-0.41), con poco contraste y de un verde que tira a oliva.
import { Image } from './png.mjs'

const luma = ([r, g, b]) => (0.3 * r + 0.59 * g + 0.11 * b) / 255
function toHsv([r, g, b]) {
	const max = Math.max(r, g, b), d = max - Math.min(r, g, b)
	const h = !d ? 0 : max === r ? ((g - b) / d + 6) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4
	return [h * 60, max ? d / max : 0, max / 255]
}
const fromHs = (h, s) => [5, 3, 1].map(n => { const k = (n + h / 60) % 6; return 255 * (1 - s * Math.max(0, Math.min(k, 4 - k, 1))) })
// Luz de nuestros dibujos -> luz de vanilla. Lo blanco de las variegadas se queda en crema.
const CURVE = [[0, 0.03], [0.15, 0.16], [0.3, 0.27], [0.45, 0.36], [0.6, 0.45], [0.75, 0.56], [0.9, 0.76], [1, 0.84]]
const curve = l => { const i = Math.max(1, CURVE.findIndex(([x]) => x >= l)), [x0, y0] = CURVE[i - 1], [x1, y1] = CURVE[i]; return y0 + (y1 - y0) * (l - x0) / (x1 - x0) }
const CALM = 0.8 // cuanto contraste queda alrededor de la luz media

/** Otro ejemplar de la misma planta: el 1, del reves; el 2, algo mas bajo, quitandole filas de en medio. */
export function specimen(image, n) {
	const cut = n === 2 ? image.height / 16 * 1.5 | 0 : 0, at = Math.round(image.height * 0.62), out = new Image(image.width, image.height)
	for (let y = 0; y < image.height; y++) for (let x = 0; x < image.width; x++) {
		const from = y > at ? y : y - cut, i = (from * image.width + (n === 1 ? image.width - 1 - x : x)) * 4
		if (from >= 0 && image.data[i + 3]) out.set(x, y, [...image.data.subarray(i, i + 3)])
	}
	return out
}

/** petals: el dibujo lleva flores blancas, que se dejan como estan. light: para que no todas sean del mismo tono. */
export function vanilla(image, { petals = false, light: bright = 1 } = {}) {
	const out = new Image(image.width, image.height), pixels = []
	for (let i = 0; i < image.data.length; i += 4) if (image.data[i + 3]) {
		const c = [...image.data.subarray(i, i + 3)], [h, s] = toHsv(c), l = luma(c), white = s < 0.16 && l > 0.7
		pixels.push({ i, h, s, l, c, leaf: white ? !petals : s < 0.16 || h > 42 && h < 200 && !(petals && l > 0.8) })
	}
	const leaf = pixels.filter(p => p.leaf), mean = leaf.reduce((sum, p) => sum + curve(p.l), 0) / (leaf.length || 1)
	for (const { i, h, s, l, c, leaf } of pixels) {
		let color = c
		if (leaf) {
			const hue = s < 0.16 ? 68 : h > 96 ? 96 + (h - 96) * 0.42 : h, sat = s < 0.16 ? 0.14 : s + (0.6 - s) * 0.35
			const base = fromHs(hue, sat), light = (mean + (curve(l) - mean) * CALM) * bright
			color = base.map(v => Math.min(255, v * light / luma(base)))
		} else if (!petals) color = c.map(v => (v + (l * 255 - v) * 0.1) * 0.9) // hojas rosas, rojas o moradas
		out.set(i / 4 % image.width, Math.floor(i / 4 / image.width), color.map(Math.round))
	}
	return out
}
