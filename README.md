<p align="center"><img src="docs/banner.png" alt="Araceae. Rare plants to grow, breed and keep alive"></p>

<p align="center">
<a href="#the-plants">The plants</a> ·
<a href="#keeping-them-alive">Keeping them alive</a> ·
<a href="#pots">Pots</a> ·
<a href="#multiplying-them">Multiplying them</a> ·
<a href="#recipes">Recipes</a> ·
<a href="#build-it">Build it</a>
</p>

**The houseplants people lose their minds over, in Minecraft.** Araceae is a Fabric mod with monsteras, philodendrons,
anthuriums and other aroids for collectors. You find them in the jungle, take them home, and then the real work starts:
water, light, pests, cuttings, crosses, and that one variegated leaf you have been waiting for.

> **They look like they belong.** Every plant is drawn in 16x16 pixels, or 32x32 for the big ones, to sit next to the ferns and flowers of the game.

## The plants

![The 18 plants: seven monsteras, seven philodendrons, two anthuriums, an alocasia and an epipremnum](docs/plants.png)

Each one grows the way it does in real life:

- **Climbers** go up trunks, walls and moss poles, up to 6 blocks, and their leaves get bigger with age.
- **Creepers**, like *gloriosum*, crawl along the ground.
- **Clumps**, like the anthuriums, stay where you put them.

Wild ones grow in jungles and, less often, in swamps and mangroves. Finding a variegated one out there is a once-in-a-world thing.

## Keeping them alive

Wild plants look after themselves. **The ones you plant, or water, depend on you.** Time only counts while the area is
loaded, so nothing dies while you are far away.

![The plant meter, and two pages of the guide book](docs/screens.png)

The **plant meter** tells you how a plant is doing and what it needs most. The **guide book** explains everything inside the
game, with a page for each plant. Both are in English and Spanish.

| | Light, at least | Water, about every | Direct sun |
|---|---|---|---|
| **Monstera** | 9 | 2 days | Burns, except the green *deliciosa* |
| **Philodendron** | 9 | 2 days | Burns |
| **Anthurium** | 9 | Day and a half | Burns |
| **Alocasia** | 11 | Day and a half | Burns |
| **Epipremnum** | 7 | 4 days | Fine |

Variegated plants need one more level of light and burn almost twice as fast. All of them like humid air: a jungle, or water
within 4 blocks. Where it snows, keep them under a roof.

### When something goes wrong

![The same monstera healthy, thirsty, with root rot, sunburnt, with leaf spot and with pests](docs/problems.png)

| Problem | Why | What to do |
|---|---|---|
| **Thirst** | You forgot | Water it |
| **Root rot** | You watered too much | Cut the bad roots with shears, and water less |
| **Sunburn** | Direct sun, even through glass | Some leaves overhead are enough |
| **Leaf spot** | Rain on the leaves, or too dark | Fungicide, or prune it |
| **Spider mites** | Dry air | Soap, and water nearby |
| **Thrips** | Bad luck | Soap |
| **Mealybugs** | The plant was already weak | Soap, and find out why |

Leaf spot and pests spread to your other plants within 3 blocks. A plant you neglect turns yellow, loses its leaves one by one
and ends up as a dead bush.

## Pots

![A shelf with plants in clear cups, painted, glazed, terracotta and wicker pots, and pots on wooden stands](docs/pots.png)

- **Clear nursery cups** for cuttings: they root twice as fast and you can watch the roots grow. Adults do not fit.
- **Small pots**: terracotta, glazed in 16 colours, a sleepy face, a painted leaf, tiles and wicker.
- **Big ones**: the planter and the pot on a stand, for climbers with a moss pole.

To **repot**, use the new pot on the plant. It keeps its age and its health, and you get the old pot back.

## Multiplying them

- **Cuttings.** Use shears on a young or adult plant. It sprouts again.
- **Runners.** *Gloriosum*, Glorious, *obliqua*, *aureum* and Black Velvet spread on their own, up to a limit.
- **Seeds.** Brush a flower for its pollen, use it on the flower of another plant, and wait for the fruit.
- **Hybrids.** *Gloriosum* × *melanochrysum* gives **Glorious**. *Verrucosum* × *melanochrysum* gives **Splendid**.

**Variegation is a gamble.** With Albo, Aurea and Pink Princess, each new leaf can come out greener or paler. With no green left the
plant cannot feed itself, and you have to prune it. Seeds keep the variegation 1 time in 20, and a plain green plant gives a
variegated seedling 1 time in 200. The Thai Constellation is stable, but it only comes out of a lab.

## Recipes

They are all in the recipe book of the game.

| | |
|---|---|
| **Guide book** | Book and any cutting |
| **Plant meter** | Copper ingot, redstone and stick, in a column |
| **Watering can** | 2 copper ingots and a bucket |
| **Soap** | Glass bottle, charcoal and wheat seeds |
| **Fungicide** | Glass bottle, copper nugget and bone meal |
| **Moss pole** | 2 moss blocks and a stick |
| **Planter** | 3 bricks and dirt |
| **Clear cup** | 3 glass panes and dirt |
| **Terracotta pot** | Flower pot and dirt. Add any dye to glaze it |
| **Face, leaf or tile pot** | White pot and an ink sac, a vine or lapis lazuli |
| **Wicker basket** | 5 bamboo and dirt |
| **Pot on a stand** | White pot and 2 sticks |
| **Thai Constellation** | *Monstera deliciosa*, glass bottle, sugar and diamond |

## Install

You need Minecraft 26.4.1 with [Fabric](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). Put
the mod in the `mods` folder of the server **and of every player**. There are no downloads yet, so for now you have to build it.

## Build it

With a JDK 25 in `JAVA_HOME`:

```
./gradlew build -x runGameTest -x runClientGameTest
```

The mod is left in `build/libs`.

| | |
|---|---|
| `./gradlew runGameTest` | Tests on a server, with no window |
| `./gradlew runClientGameTest` | Opens the game, checks the guide and takes pictures |
| `node tools/plants.mjs` | Writes every texture, model, recipe and text. They are never edited by hand |
| `node tools/readme.mjs` | Draws the pictures of this page |

To add a plant: a line in `Variety.java`, another in `tools/plants.mjs`, its drawing in `tools/sprites.mjs` and its note in
`tools/guide.mjs`.

<sub>All rights reserved. Not an official Minecraft product, nor approved by or associated with Mojang or Microsoft.</sub>
