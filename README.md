# Araceae

Mod de Fabric para Minecraft 26.4.1: aráceas de coleccionista que se cultivan, se propagan y se cruzan.
Se instala en el servidor y en cada cliente, junto a Fabric API. No necesita nada más.

## Plantas

- **Monstera**: deliciosa, deliciosa Albo, deliciosa Aurea, deliciosa Thai Constellation, adansonii, obliqua y dubia.
- **Philodendron**: erubescens, Pink Princess, gloriosum, melanochrysum, verrucosum y los híbridos Glorious y Splendid.
- **Anthurium**: clarinervium y warocqueanum.
- **Alocasia**: reginula (Black Velvet).
- **Epipremnum**: aureum (poto).

Las silvestres salen en selvas y, menos, en pantanos y manglares. Una variegada silvestre es rarísima.

## Cuidados

Clic derecho con la mano vacía dice la etapa de la planta y qué le falta.

- **Luz**: 9 o más. El sol directo frena a casi todas; la deliciosa verde y el poto lo aguantan.
- **Humedad**: bioma húmedo o agua a 4 bloques. Con aire seco crecen a la mitad.
- **Frío**: en biomas nevados, solo bajo techo.
- **Suelo**: tierra o la maceta grande.
- **Sitio**: las de hoja grande (deliciosa, erubescens, Pink Princess, melanochrysum, verrucosum, Splendid y warocqueanum), sueltas, necesitan dos bloques de alto para hacerse adultas. En un tutor o una pared, no.

## Crecer y multiplicar

- **Trepadoras**: suben hasta 6 bloques por troncos, paredes o tutores de musgo.
- **Rastreras y de hijuelos**: gloriosum, Glorious, obliqua, poto y reginula se extienden solas, con un límite.
- **Esquejes**: tijeras en una planta joven o adulta. La planta vuelve a juvenil y rebrota.
- **Matas adultas** (Anthurium y Alocasia): al romperlas pueden dar una planta de más.
- **Semillas**: las adultas florecen. Cepillo en una flor para sacar polen (gasta la flor) y polen en la flor de otra planta. Cuando el fruto madura, clic derecho.

## Variegación

- Albo, Aurea y Pink Princess son inestables: cada hoja o esqueje puede salir más verde o albino. La albina no crece hasta que se poda.
- De semilla casi nunca se conserva (5 %), y una planta verde casi nunca muta (0,5 %).
- La Thai es estable y solo sale de laboratorio: Monstera deliciosa, frasco de cristal, azúcar y diamante.

## Compilar y probar

Hace falta un JDK 25 en `JAVA_HOME`.

- `./gradlew build -x runGameTest -x runClientGameTest`: el jar queda en `build/libs`.
- `./gradlew runGameTest`: pruebas de servidor, sin ventana.
- `./gradlew runClientGameTest`: abre el juego y saca capturas.
- `node tools/plants.mjs`: vuelve a escribir texturas, modelos, recetas y textos. No se editan a mano.

Para añadir una planta: una línea en `Variety.java`, otra en `tools/plants.mjs` y su dibujo en `tools/sprites.mjs`.
