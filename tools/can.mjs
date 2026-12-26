// La regadera: de acero, con el pico largo y fino. En la mano es 3D; en la barra y el inventario, un dibujo plano.
import { Image } from './png.mjs'

const draw = (rows, colors) => { const image = new Image(16, 16); rows.forEach((row, y) => [...row].forEach((ch, x) => colors[ch] && image.set(x, y, colors[ch]))); return image }
const STEEL = { k: '#4b5359', d: '#737d84', m: '#98a3a9', l: '#c0c9cd', b: '#2b3136' }
export const flat = draw(['', '', '.kk', 'k.lk....kkkk', '...lk..k....k', '...lk..k.....k', '...lk.kkkkkk..k', '....lkkllmmk..k', '....lkkllmmk..k', '....lkkllmmk.k', '.....lkllmmkk', '.....lkllmmk', '......kllmmk', '......kkkkkk'], STEEL)
/** Arriba a la izquierda, el costado del cuerpo; a su lado, el metal liso del pico y el asa; debajo, la boca. */
export const skin = draw(['llllllll..llllll', 'mmmmmmmm..mmmmmm', 'mmmmmmmm..dddddd', 'mmmmmmmm', 'mmmmmmmm', 'mmmmmmmm', 'mmmmmmmm', 'dddddddd', 'llllllll', 'lbbbbbbl', 'lbbbbbbl', 'lbbbbbbl', 'lbbbbbbl', 'lbbbbbbl', 'lbbbbbbl', 'llllllll'], STEEL)

const all = face => Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(side => [side, { uv: face(side), texture: '#can' }]))
const body = { from: [5, 1, 5], to: [11, 8, 11], faces: all(side => side === 'up' ? [0, 8, 8, 16] : side === 'down' ? [0, 7, 8, 8] : [0, 0, 8, 8]) }
/** Un alambre por esos puntos: cada tramo es una caja girada. */
const wire = (points, w) => points.slice(1).map((to, i) => {
	const from = points[i], length = Math.hypot(to[0] - from[0], to[1] - from[1]), angle = Math.atan2(to[1] - from[1], to[0] - from[0]) * 180 / Math.PI
	return { from: [from[0] - w * 0.2, from[1] - w / 2, 8 - w / 2], to: [from[0] + length + w * 0.2, from[1] + w / 2, 8 + w / 2], rotation: { origin: [from[0], from[1], 8], axis: 'z', angle: Math.round(angle * 10) / 10 },
		faces: all(side => side === 'up' ? [10, 0, 16, 1] : side === 'down' ? [10, 2, 16, 3] : [10, 1, 16, 2]) }
})
const SPOUT = [[10.8, 2.5], [13.5, 4.5], [16, 11.5], [19, 12]], HANDLE = [[6, 8], [4.5, 11], [1, 11], [0, 4], [5, 3]]
export const model = {
	textures: { can: 'araceae:item/watering_can_3d', particle: '#can' }, gui_light: 'side',
	elements: [body, ...wire(SPOUT, 0.9), ...wire(HANDLE, 0.9)],
	display: {
		firstperson_righthand: { rotation: [0, 118, 0], translation: [-0.8, 4.2, 0], scale: [0.5, 0.5, 0.5] },
		thirdperson_righthand: { rotation: [0, 90, 0], translation: [0, 2, -1], scale: [0.6, 0.6, 0.6] },
		ground: { translation: [0, 2, 0], scale: [0.5, 0.5, 0.5] },
		fixed: { rotation: [0, 180, 0], translation: [1.5, 0.5, 0], scale: [0.7, 0.7, 0.7] },
		head: { translation: [0, 14, 0] },
	},
}
