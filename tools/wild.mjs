// Donde crece cada planta, en el bioma que mas se parece a su tierra. El peso es entre las de ese sitio; detras, las variedades raras que pueden salir entre las suyas.
// every: una mata cada tantos chunks. cave: intentos por chunk, bajo tierra.
export const places = {
	jungle: { en: 'jungle', es: 'selva', biomes: ['jungle'], every: 1, plants: {
		monstera_deliciosa: [8, 'monstera_deliciosa_albo', 'monstera_deliciosa_aurea'], monstera_adansonii: [6], monstera_dubia: [4], monstera_obliqua: [1],
		philodendron_erubescens: [4, 'philodendron_pink_princess'], philodendron_melanochrysum: [2], anthurium_warocqueanum: [2], anthurium_andraeanum: [3],
		goeppertia_orbifolia: [3], goeppertia_insignis: [3], phlebodium_aureum: [3], cattleya_labiata: [2] } },
	sparse_jungle: { en: 'sparse jungle', es: 'selva dispersa', biomes: ['sparse_jungle'], every: 2, plants: {
		philodendron_hederaceum: [5, 'philodendron_brasil'], syngonium_podophyllum: [5], tradescantia_zebrina: [4], chamaedorea_elegans: [4], platycerium_bifurcatum: [2], oncidium_sphacelatum: [3] } },
	bamboo_jungle: { en: 'bamboo jungle', es: 'selva de bambú', biomes: ['bamboo_jungle'], every: 1, plants: {
		epipremnum_aureum: [5, 'epipremnum_marble_queen', 'epipremnum_neon'], epipremnum_pinnatum: [3], scindapsus_pictus: [3], aglaonema_commutatum: [4], alocasia_reginula: [2],
		ficus_elastica: [3, 'ficus_tineke'], ficus_benjamina: [3], vanda_coerulea: [2], dendrobium_nobile: [2] } },
	swamp: { en: 'swamp', es: 'pantano', biomes: ['swamp'], every: 4, plants: { spathiphyllum_wallisii: [4], caladium_bicolor: [4], nephrolepis_exaltata: [4] } },
	mangrove: { en: 'mangrove swamp', es: 'manglar', biomes: ['mangrove_swamp'], every: 2, plants: { pachira_aquatica: [4], dieffenbachia_seguine: [4], phoenix_roebelenii: [3], asplenium_nidus: [4], phalaenopsis_schilleriana: [3] } },
	beach: { en: 'beach', es: 'playa', biomes: ['beach'], every: 2, plants: { howea_forsteriana: [1], dypsis_lutescens: [1] } },
	savanna: { en: 'savanna', es: 'sabana', biomes: ['savanna'], every: 5, plants: {
		dracaena_trifasciata: [5, 'dracaena_laurentii'], zamioculcas_zamiifolia: [4], chlorophytum_comosum: [5], strelitzia_reginae: [3], asparagus_setaceus: [3] } },
	highlands: { en: 'savanna plateau', es: 'meseta de sabana', biomes: ['savanna_plateau', 'windswept_savanna'], every: 4, plants: { dracaena_fragrans: [3], dracaena_marginata: [3], dracaena_reflexa: [2], ficus_lyrata: [2] } },
	desert: { en: 'desert', es: 'desierto', biomes: ['desert'], every: 9, plants: { aloe_vera: [3], haworthiopsis_attenuata: [2] } },
	badlands: { en: 'badlands', es: 'páramo', biomes: ['#minecraft:is_badlands'], every: 2, plants: { echeveria_elegans: [1], crassula_ovata: [1] } },
	flower_forest: { en: 'flower forest', es: 'bosque de flores', biomes: ['flower_forest'], every: 3, plants: { begonia_maculata: [1], peperomia_argyreia: [1] } },
	forest: { en: 'forest', es: 'bosque', biomes: ['forest', 'birch_forest', 'old_growth_birch_forest', 'dappled_forest'], every: 10, plants: { hedera_helix: [1] } },
	dark_forest: { en: 'dark forest', es: 'bosque oscuro', biomes: ['dark_forest'], every: 4, plants: { maranta_leuconeura: [2], adiantum_raddianum: [2], paphiopedilum_insigne: [1] } },
	cherry: { en: 'cherry grove', es: 'bosque de cerezos', biomes: ['cherry_grove'], every: 3, plants: { phalaenopsis_amabilis: [3], cymbidium_lowianum: [3], hoya_carnosa: [2], pilea_peperomioides: [3], heptapleurum_arboricola: [2], rhapis_excelsa: [2] } },
	lush_caves: { en: 'lush caves', es: 'cuevas frondosas', biomes: ['lush_caves'], cave: 14, plants: { anthurium_clarinervium: [3], philodendron_gloriosum: [3], philodendron_verrucosum: [2], streptocarpus_ionanthus: [3], ludisia_discolor: [3] } },
}

/** Lo que trae a veces el vendedor ambulante, en esmeraldas: corrientes de biomas lejanos, y las raras, de una en una. */
export const trader = {
	common: { uses: 3, plants: { anthurium_clarinervium: 5, philodendron_gloriosum: 5, philodendron_verrucosum: 5, alocasia_reginula: 5, phalaenopsis_amabilis: 4, pilea_peperomioides: 3, howea_forsteriana: 4, strelitzia_reginae: 4, echeveria_elegans: 3 } },
	uncommon: { uses: 1, plants: { monstera_deliciosa_albo: 48, monstera_deliciosa_aurea: 48, philodendron_pink_princess: 40, epipremnum_marble_queen: 20, epipremnum_neon: 20, philodendron_brasil: 20, ficus_tineke: 20, dracaena_laurentii: 16 } },
}

/** Lo que se le dice al jugador de cada planta: [ingles, espanol]. */
export const homes = {
	monstera_deliciosa_thai: ['Only made in a lab', 'Solo de laboratorio'],
	philodendron_glorious: ['A cross of two others', 'Cruce de otras dos'], philodendron_splendid: ['A cross of two others', 'Cruce de otras dos'],
}
for (const { en, es, plants } of Object.values(places)) for (const [name, [, ...rare]] of Object.entries(plants)) {
	homes[name] = [`Found in: ${en}`, `Sale en: ${es}`]
	for (const odd of rare) homes[odd] = [`Rare, in: ${en}`, `Rara, en: ${es}`]
}
