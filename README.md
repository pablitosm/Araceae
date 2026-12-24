# Araceae

Mod de Fabric para Minecraft 26.4.1: aráceas de coleccionista que se cultivan, se propagan y se cruzan.
Se instala en el servidor y en cada cliente, junto a Fabric API. No necesita nada más.

## El libro

La **Guía de aráceas** explica todo esto dentro del juego, con índice y una ficha por planta. Se hace con un libro y cualquier esqueje, y también se puede poner en un atril.

## Plantas

- **Monstera**: deliciosa, deliciosa Albo, deliciosa Aurea, deliciosa Thai Constellation, adansonii, obliqua y dubia.
- **Philodendron**: erubescens, Pink Princess, gloriosum, melanochrysum, verrucosum y los híbridos Glorious y Splendid.
- **Anthurium**: clarinervium y warocqueanum.
- **Alocasia**: reginula (Black Velvet).
- **Epipremnum**: aureum (poto).

Las silvestres salen en selvas y, menos, en pantanos y manglares. Una variegada silvestre es rarísima.

## Cuidados

Las plantas que plantas tú dependen de ti. Las silvestres se cuidan solas, hasta que las riegas: entonces pasan a ser tuyas.
El **medidor de plantas** (lingote de cobre, redstone y palo) abre un panel con todo: agua, vigor, luz, aire, sol y qué le pasa. Con la mano vacía, clic derecho dice solo lo más urgente. Solo pasa el tiempo si la zona está cargada.

- **Riego**: regadera (8 usos, se llena en cualquier agua) o frasco de agua. Entre 25 y 100 está bien; por debajo tiene sed y por encima se encharca. Bien regada aguanta de día y medio (Anthurium y Alocasia) a cuatro días (poto). La lluvia riega sin encharcar, y la maceta suelta antes lo que sobra.
- **Luz**: mínimo 7 el poto, 9 Monstera, Philodendron y Anthurium, 11 la Alocasia; las variegadas, uno más.
- **Sol directo**: quema de día, también a través del cristal, y casi el doble a las variegadas. Unas hojas encima bastan. La deliciosa verde y el poto lo aguantan.
- **Humedad**: bioma húmedo o agua a 4 bloques. Con aire seco crecen a la mitad y les sale araña roja.
- **Frío**: en biomas nevados, solo bajo techo.
- **Suelo**: tierra o cualquier maceta del mod.
- **Sitio**: las de hoja grande (deliciosa, erubescens, Pink Princess, melanochrysum, verrucosum, Splendid y warocqueanum), sueltas, necesitan dos bloques de alto para hacerse adultas. En un tutor o una pared, no.

Con vigor bajo se pone amarilla y deja de crecer. A cero pierde un tramo o una etapa, y si ya era un esqueje se seca del todo.

| Problema | Se ve | Por qué | Remedio |
|---|---|---|---|
| Sed | Mustia | Sin regar | Regar |
| Raíz podrida | Amarilla | Encharcada | Tijeras |
| Quemadura | Bordes marrones | Sol directo | Sombra |
| Hongos | Manchas pardas | Lluvia en las hojas o poca luz | Fungicida o poda |
| Araña roja | Punteado blanco | Aire seco | Jabón; con humedad se va sola |
| Trips | Punteado blanco | Mala suerte | Jabón |
| Cochinilla | Punteado blanco | Planta débil | Jabón |

Hongos y plagas se contagian a 3 bloques. Un tratamiento protege algo más de un día.

- **Regadera**: dos lingotes de cobre y un cubo.
- **Jabón potásico**: frasco de cristal, carbón vegetal y semillas de trigo.
- **Fungicida de cobre**: frasco de cristal, pepita de cobre y polvo de hueso.

## Macetas

- **Vasito transparente**: para esquejes. Arraigan el doble de rápido y se ven crecer las raíces, pero no caben de adultas.
- **Pequeñas**: barro, cerámica en 16 colores, con carita, con hoja, de azulejo y cesta de mimbre. La planta entra dentro; ahí ni trepa ni se extiende.
- **Altas**: la maceta grande y la de patas. Para las trepadoras con tutor.
- **Trasplantar**: clic en la planta con la maceta nueva. No pierde nada y devuelve la vieja.
- Todas sueltan el agua que sobra, y pulsar la maceta vale como pulsar la planta.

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

Para añadir una planta: una línea en `Variety.java`, otra en `tools/plants.mjs` y su dibujo en `tools/sprites.mjs` y su nota en `tools/guide.mjs`.
