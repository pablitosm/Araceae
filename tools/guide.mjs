// Textos del libro: [ingles, espanol]. Una pagina son 14 lineas de unas 20 letras; LookTests comprueba que quepan.
export const guide = {
	cover: ["The Aroid Collector's Guide", 'Guía del coleccionista de aráceas'], 'cover.text': ['How to grow them and keep them alive.', 'Cómo cultivarlas y que no se mueran.'],
	index: ['Contents', 'Índice'], 'cover.hint': ['Click a title to go back.', 'Pulsa un título para volver.'], back: ['Go back', 'Volver'],
	start: ['Getting started', 'Empezar'], 'start.text': [
		'Look for wild plants in jungles and, less often, in swamps.\n\nPlant them in soil or in a planter.\n\nWild ones look after themselves. The ones you plant, or water, depend on you.',
		'Busca plantas silvestres en la selva y, menos, en los pantanos.\n\nPlántalas en tierra o en una maceta.\n\nLas silvestres se cuidan solas. Las que plantas o riegas dependen de ti.'],
	watering: ['Watering', 'Riego'], 'watering.text': [
		'Use a can (%s uses, fill it at any water) or a water bottle.\n\nKeep it between %s and %s. Above that, the roots rot.', 'Con regadera (%s usos, se llena en el agua) o frasco de agua.\n\nMantenla entre %s y %s. Si te pasas, se pudre.'],
	light: ['Light', 'Luz'], 'light.text': [
		'Each plant has a minimum. Below it, it stops growing and weakens. Lamps count.\n\nDirect sun burns most of them, even through glass. Leaves overhead are enough shade.\n\nVariegated ones burn faster.',
		'Cada planta pide un mínimo. Con menos, se para y se debilita. Las lámparas valen.\n\nEl sol directo quema a casi todas, incluso tras un cristal. Unas hojas encima bastan.\n\nLas variegadas se queman antes.'],
	place: ['Air and place', 'Aire y sitio'], 'place.text': [
		'They like humid air: a jungle, or water within 4 blocks. In dry air they grow at half speed.\n\nIn snowy places, keep them under a roof.\n\nA planter drains extra water sooner than soil.',
		'Les gusta el aire húmedo: selva, o agua a 4 bloques. Con aire seco crecen a la mitad.\n\nDonde nieva, ponlas bajo techo.\n\nLa maceta suelta el agua que sobra antes que la tierra.'],
	reading: ['How is it doing?', '¿Cómo está?'], 'reading.text': [
		'Right-click with an empty hand: you will see its water, its vigour and what it needs most.\n\nWith low vigour it turns yellow and stops growing. At zero it loses a leaf, and in the end it dries up.',
		'Clic derecho con la mano vacía: verás el agua, el vigor y lo más urgente.\n\nCon poco vigor amarillea y no crece. A cero pierde una hoja y, al final, se seca.'],
	problems: ['Problems', 'Problemas'], 'problems.text': [
		'The next pages show what each problem looks like and how to fix it.\n\nLeaf spot and pests spread to plants within 3 blocks: keep sick ones apart.\n\nA treatment protects for about a day.',
		'En las páginas siguientes: cómo se ve cada problema y su remedio.\n\nHongos y plagas pasan a las plantas a 3 bloques: aparta las enfermas.\n\nTratarla la protege un día, más o menos.'],
	thirst: ['Thirst', 'Sed'], 'thirst.text': ['Limp and dull.\n\nWhy: no water.\nFix: water it. It recovers in a while.', 'Mustia y apagada.\n\nCausa: falta de riego.\nRemedio: regarla. Se recupera en un rato.'],
	root_rot: ['Root rot', 'Raíz podrida'], 'root_rot.text': ['All yellow.\n\nWhy: waterlogged.\nFix: cut the bad roots with shears, and water less.', 'Toda amarilla.\n\nCausa: encharcada.\nRemedio: corta las raíces con tijeras y riega menos.'],
	sunburn: ['Sunburn', 'Quemadura'], 'sunburn.text': ['Brown, dry edges.\n\nWhy: direct sun.\nFix: give it shade. The marks fade as it recovers.', 'Bordes secos y marrones.\n\nCausa: sol directo.\nRemedio: sombra. Se va al recuperarse.'],
	leaf_spot: ['Leaf spot', 'Hongos'], 'leaf_spot.text': ['Dark spots with a yellow rim.\n\nWhy: rain on the leaves, or too dark.\nFix: fungicide, or prune it.', 'Manchas pardas con cerco amarillo.\n\nCausa: lluvia en las hojas o poca luz.\nRemedio: fungicida o poda.'],
	spider_mites: ['Spider mites', 'Araña roja'], 'spider_mites.text': ['Pale speckles.\n\nWhy: dry air.\nFix: soap. With water nearby they may leave on their own.', 'Punteado pálido.\n\nCausa: aire seco.\nRemedio: jabón. Con agua cerca puede irse sola.'],
	thrips: ['Thrips', 'Trips'], 'thrips.text': ['Pale speckles.\n\nWhy: bad luck. They can turn up on any plant.\nFix: soap.', 'Punteado pálido.\n\nCausa: mala suerte. Le puede tocar a cualquiera.\nRemedio: jabón.'],
	mealybugs: ['Mealybugs', 'Cochinilla'], 'mealybugs.text': ['White fluff.\n\nWhy: the plant is weak.\nFix: soap, and find out what weakened it.', 'Borra blanca.\n\nCausa: planta débil.\nRemedio: jabón, y mira qué la debilitó.'],
	tools: ['Tools', 'Utensilios'], 'tools.text': [
		'Watering can: 2 copper ingots and a bucket.\n\nPlanter: 3 bricks and dirt.\n\nMoss pole: 2 moss blocks and a stick.\n\nShears and a brush are useful too.',
		'Regadera: 2 lingotes de cobre y un cubo.\n\nMaceta grande: 3 ladrillos y tierra.\n\nTutor: 2 bloques de musgo y un palo.\n\nTambién sirven las tijeras y el cepillo.'],
	remedies: ['Remedies', 'Remedios'], 'remedies.text': [
		'Soap: glass bottle, charcoal and wheat seeds.\n\nFungicide: glass bottle, copper nugget and bone meal.', 'Jabón: frasco, carbón vegetal y semillas de trigo.\n\nFungicida: frasco, pepita de cobre y polvo de hueso.'],
	pots: ['Pots', 'Macetas'], 'pots.text': [
		'Cuttings root twice as fast in a clear cup, and you can see the roots. Adults do not fit.\n\nTo repot, use the new pot on the plant.\n\nIn small pots they do not climb or spread.',
		'En un vasito arraigan el doble de rápido y se ven las raíces. Adultas no caben.\n\nPara trasplantar, usa la maceta nueva en la planta.\n\nEn las pequeñas ni trepan ni se extienden.'],
	pot_recipes: ['Making pots', 'Hacer macetas'], 'pot_recipes.text': [
		'Cup: 3 glass panes and dirt.\nTerracotta: flower pot and dirt. Dye it any colour.\nBasket: 5 bamboo and dirt.\n\nWhite pot plus...\nface: ink sac\nleaf: vine\ntile: lapis lazuli\nstand: 2 sticks',
		'Vasito: 3 paneles de cristal y tierra.\nBarro: maceta y tierra. Se tiñe.\nCesta: 5 bambúes y tierra.\n\nMaceta blanca y...\ncarita: saco de tinta\nhoja: enredadera\nazulejo: lapislázuli\npatas: 2 palos'],
	growing: ['Growing', 'Crecer'], 'growing.text': [
		'Climbers go up trunks, walls and moss poles, up to %s blocks. Water any part: they share roots.\n\nCreepers spread on their own.\n\nBig ones without support need two free blocks.',
		'Las trepadoras suben por troncos, paredes y tutores, hasta %s bloques. Riega cualquier tramo: comparten raíz.\n\nLas rastreras se extienden solas.\n\nLas grandes, sueltas, piden dos bloques libres.'],
	cuttings: ['Cuttings', 'Esquejes'], 'cuttings.text': [
		'Use shears on a young or adult plant: you get a cutting and it sprouts again.\n\nIt also saves the genes of a sick plant.\n\nAdult Anthurium and Alocasia may give an extra plant when dug up.',
		'Tijeras en una planta joven o adulta: da un esqueje y rebrota.\n\nTambién sirve para salvar una planta enferma.\n\nAnthurium y Alocasia adultos pueden dar otra planta al arrancarlos.'],
	seeds: ['Seeds', 'Semillas'], 'seeds.text': ['1. Brush a flower: you get pollen.\n2. Use it on the flower of another plant.\n3. When the fruit ripens, right-click.', '1. Cepilla una flor y saca polen.\n2. Úsalo en la flor de otra planta.\n3. Con el fruto maduro, clic derecho.'],
	hybrids: ['Hybrids', 'Híbridos'], 'hybrids.text': [
		'Two crosses give a new plant:\n\nGlorious: gloriosum and melanochrysum.\n\nSplendid: verrucosum and melanochrysum.\n\nThe others only cross within their species.',
		'Dos cruces dan una planta nueva:\n\nGlorious: gloriosum y melanochrysum.\n\nSplendid: verrucosum y melanochrysum.\n\nLas demás solo se cruzan con su especie.'],
	variegation: ['Variegation', 'Variegadas'], 'variegation.text': [
		'Albo, Aurea and Pink Princess change with each leaf: greener or paler.\n\nWith no green left it cannot feed itself: prune it.\n\nSeeds almost never keep it. Cuttings usually do.',
		'Albo, Aurea y Pink Princess cambian en cada hoja: más verdes o más blancas.\n\nSin nada de verde no se alimenta: pódala.\n\nPor semilla casi nunca se conserva; por esqueje, casi siempre.'],
	plants: ['The plants', 'Las plantas'],
	'habit.climber': ['Climber', 'Trepadora'], 'habit.shingle': ['Flat climber', 'Trepadora pegada'], 'habit.creeper': ['Creeper', 'Rastrera'], 'habit.rosette': ['Clump', 'Mata'], tall: [', 2 blocks', ', 2 bloques'],
	'water.1': ['Water: every 4 days', 'Riego: cada 4 días'], 'water.2': ['Water: every 2 days', 'Riego: cada 2 días'], 'water.3': ['Water: daily', 'Riego: a diario'],
	'sun.yes': ['Light %s+, likes sun', 'Luz %s+, aguanta sol'], 'sun.no': ['Light %s+, no sun', 'Luz %s+, sin sol'],
}
export const notes = {
	monstera_deliciosa: ['The classic: big split leaves. Good to start with.', 'La clásica: hojas enormes y cortadas. Buena para empezar.'],
	monstera_deliciosa_albo: ['White halves. Very rare in the wild.', 'Mitades blancas. Rarísima en la selva.'],
	monstera_deliciosa_aurea: ['Yellow patches. Very rare in the wild.', 'Manchas amarillas. Rarísima en la selva.'],
	monstera_deliciosa_thai: ['Stable. Lab only: deliciosa, glass bottle, sugar, diamond.', 'Estable. De laboratorio: deliciosa, frasco, azúcar y diamante.'],
	monstera_adansonii: ['Holes along the midrib. Grows fast.', 'Agujeros junto al nervio. Crece rápido.'],
	monstera_obliqua: ['More hole than leaf. Very slow; sends runners.', 'Más agujero que hoja. Muy lenta; echa hijuelos.'],
	monstera_dubia: ['Lies flat against the trunk.', 'Pega las hojas al tronco.'],
	philodendron_erubescens: ['Arrow leaves with red stems.', 'Hojas de flecha y tallos rojizos.'],
	philodendron_pink_princess: ['Almost black, with pink. Burns easily.', 'Casi negra, con rosa. Se quema enseguida.'],
	philodendron_gloriosum: ['Pale veins. Crawls along the ground.', 'Nervios claros. Repta por el suelo.'],
	philodendron_melanochrysum: ['Long dark velvet leaves. Parent of two hybrids.', 'Hojas largas de terciopelo. Da dos híbridos.'],
	philodendron_verrucosum: ['Wide hearts with lime veins.', 'Corazones anchos con nervios lima.'],
	philodendron_glorious: ['Hybrid. Not found in the wild.', 'Híbrido. No sale en la selva.'],
	philodendron_splendid: ['Hybrid. Not found in the wild.', 'Híbrido. No sale en la selva.'],
	anthurium_clarinervium: ['Velvet hearts with white veins.', 'Corazones de terciopelo con nervios blancos.'],
	anthurium_warocqueanum: ['The Queen: hanging straps. Very slow.', 'La Reina: cintas colgantes. Muy lenta.'],
	alocasia_reginula: ['Black Velvet: small and dark. Wants more light.', 'Black Velvet: pequeña y negra. Pide más luz.'],
	epipremnum_aureum: ['The toughest of all. Spreads quickly.', 'La más dura de todas. Se extiende rápido.'],
}
