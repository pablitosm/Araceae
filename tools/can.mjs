// La regadera: de acero, con el pico largo y fino. En 3D; el dibujo plano es para la guia en el atril.
import { Image } from './png.mjs'

const draw = (rows, colors) => { const image = new Image(16, 16); rows.forEach((row, y) => [...row].forEach((ch, x) => colors[ch] && image.set(x, y, colors[ch]))); return image }
const STEEL = { k: '#4b5359', d: '#737d84', m: '#98a3a9', l: '#c0c9cd', W: '#eef3f4', b: '#2b3136', y: '#b98f45', Y: '#e2bd6c' }
export const flat = draw(['', '.YY', 'yklk....kkk', '...lk..k...k', '...lk.k.....k', '....lk......k', '....lkdlllmk.k', '.....lkWllmkk', '.....lkWllmk.k', '......ldWlmk.k', '......ldWlmkk', '.......dWlmk', '.......dWlmk', '........kkkk'], STEEL)
/** Arriba a la izquierda, el costado del cuerpo; a su lado, el tubo del pico y el asa; debajo, la tapa, la boca y el laton de la punta. */
export const skin = draw([
	'dmmlWWlmd.llllll', 'mmllWllmm.WWWWWW', 'mmllWllmm.mmmmmm', 'mmllWllmm.dddddd', 'mmllWllmm.......', 'mmllWllmm.mmmmmm', 'mmllWllmm.llllll', 'ddmmlmmdd.dddddd', '................',
	'llllllll..YYYYYY', 'lmmmmmml..YYYYYY', 'lmbbbbml..yyyyyy', 'lmbbbbml..yyyyyy', 'lmbbbbml', 'lmmmmmml', 'llllllll'], STEEL)

const SIDES = ['north', 'south', 'east', 'west']
/** El cuerpo son tres cajas cruzadas, que de lejos hacen un cilindro. */
const drum = (r, half, y0, y1, r2 = r) => ({ from: [8 - r, y0, 8 - half], to: [8 + r, y1, 8 + half], faces: { ...Object.fromEntries(SIDES.map(side => { const w = side === 'north' || side === 'south' ? r : half; return [side, { uv: [4.5 - w * 4.5 / r2, 0, 4.5 + w * 4.5 / r2, 8], texture: '#can' }] })), up: { uv: [4 - r, 12.5 - half * 7 / 8, 4 + r, 12.5 + half * 7 / 8], texture: '#can' }, down: { uv: [0, 9, 8, 10], texture: '#can' } } })
/** Un tubo por esos puntos, de un grosor a otro: cada tramo es una caja girada. */
function tube(points, thick, thin, row) {
	return points.slice(1).map((to, i) => {
		const from = points[i], w = thick + (thin - thick) * i / Math.max(1, points.length - 2), length = Math.hypot(to[0] - from[0], to[1] - from[1]), angle = Math.atan2(to[1] - from[1], to[0] - from[0]) * 180 / Math.PI
		const face = (v0, v1) => ({ uv: [10, v0, 16, v1], texture: '#can' })
		return { from: [from[0] - w * 0.2, from[1] - w / 2, 8 - w / 2], to: [from[0] + length + w * 0.2, from[1] + w / 2, 8 + w / 2], rotation: { origin: [from[0], from[1], 8], axis: 'z', angle: Math.round(angle * 10) / 10 },
			faces: { north: face(row, row + 4), south: face(row, row + 4), up: face(row, row + 1), down: face(row + 2, row + 3), east: { uv: [10, row, 11, row + 1], texture: '#can' }, west: { uv: [10, row, 11, row + 1], texture: '#can' } } }
	})
}
const SPOUT = [[10.6, 2.9], [12.6, 3.7], [14, 5.6], [15, 8.2], [16, 10.8], [17.6, 12.5], [19.8, 12.8]], TIP = [[19.8, 12.8], [21.4, 11.9]]
const HANDLE = [[6.4, 9.2], [5.2, 11.6], [3, 12.6], [0.6, 11.6], [-0.7, 9], [0, 6], [2.2, 4], [4.8, 3.2]]
export const model = {
	textures: { can: 'araceae:item/watering_can_3d', particle: '#can' }, gui_light: 'side',
	elements: [drum(3.6, 1.6, 1, 9), drum(1.6, 3.6, 1.005, 9.005, 3.6), drum(2.8, 2.8, 1.01, 9.01, 3.6),
		...tube(SPOUT, 1.3, 0.75, 0), ...tube(TIP, 1, 1, 9), ...tube(HANDLE, 0.9, 0.9, 5).map(e => { for (const f of ['north', 'south']) e.faces[f] = { uv: [10, 5, 16, 8], texture: '#can' }; return e })],
	display: {
		gui: { rotation: [14, 196, 0], translation: [1.9, 0.6, 0], scale: [0.76, 0.76, 0.76] },
		firstperson_righthand: { rotation: [0, 118, 0], translation: [-0.8, 4.2, 0], scale: [0.5, 0.5, 0.5] },
		thirdperson_righthand: { rotation: [0, 90, 0], translation: [0, 2, -1], scale: [0.6, 0.6, 0.6] },
		ground: { translation: [0, 2, 0], scale: [0.5, 0.5, 0.5] },
		fixed: { rotation: [0, 180, 0], translation: [1.5, 0.5, 0], scale: [0.7, 0.7, 0.7] },
		head: { translation: [0, 14, 0] },
	},
}
