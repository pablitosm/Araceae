// Lectura y escritura minima de PNG RGBA, sin dependencias.
import { deflateSync } from 'node:zlib'
import { mkdirSync, writeFileSync } from 'node:fs'
import { dirname } from 'node:path'

const table = Array.from({ length: 256 }, (_, n) => { for (let k = 0; k < 8; k++) n = n & 1 ? 0xEDB88320 ^ (n >>> 1) : n >>> 1; return n >>> 0 })
const crc = data => { let c = 0xFFFFFFFF; for (const b of data) c = table[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xFFFFFFFF) >>> 0 }

function chunk(type, data) {
	const body = Buffer.concat([Buffer.from(type), data])
	const out = Buffer.alloc(body.length + 8)
	out.writeUInt32BE(data.length, 0); body.copy(out, 4); out.writeUInt32BE(crc(body), body.length + 4)
	return out
}

export class Image {
	constructor(width, height) { this.width = width; this.height = height; this.data = Buffer.alloc(width * height * 4) }
	/** color: [r, g, b, a?] o '#rrggbb' */
	set(x, y, color) {
		if (x < 0 || y < 0 || x >= this.width || y >= this.height) return
		const c = typeof color === 'string' ? rgb(color) : color
		const i = (y * this.width + x) * 4
		this.data[i] = c[0]; this.data[i + 1] = c[1]; this.data[i + 2] = c[2]; this.data[i + 3] = c[3] ?? 255
	}
	save(path) {
		const header = Buffer.alloc(13)
		header.writeUInt32BE(this.width, 0); header.writeUInt32BE(this.height, 4); header[8] = 8; header[9] = 6
		const raw = Buffer.alloc((this.width * 4 + 1) * this.height)
		for (let y = 0; y < this.height; y++) this.data.copy(raw, y * (this.width * 4 + 1) + 1, y * this.width * 4, (y + 1) * this.width * 4)
		mkdirSync(dirname(path), { recursive: true })
		writeFileSync(path, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', header), chunk('IDAT', deflateSync(raw, { level: 9 })), chunk('IEND', Buffer.alloc(0))]))
	}
}
export const rgb = hex => [1, 3, 5].map(i => parseInt(hex.slice(i, i + 2), 16))
