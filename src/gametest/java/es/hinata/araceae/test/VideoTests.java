package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.client.GuideScreen;
import es.hinata.araceae.client.MeterScreen;
import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModItems;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.util.RandomSource;

/**
 * Graba las tomas del video, un fotograma por tick; luego las monta tools/video.mjs.
 * ARACEAE_VIDEO: tomas separadas por comas, o all. ARACEAE_VIDEO_DIR: donde se dejan. ARACEAE_VIDEO_STEP: para un borrador, uno de cada tantos.
 * ARACEAE_VIDEO_HOUSE: los comandos que levantan la casa de muestra en x=200.
 */
public final class VideoTests implements FabricClientGameTest {
	/** Los ojos y hacia donde miran. */
	private record Eye(double x, double y, double z, double tx, double ty, double tz) {
		Eye mix(Eye to, double t) {
			return new Eye(x + (to.x - x) * t, y + (to.y - y) * t, z + (to.z - z) * t, tx + (to.tx - tx) * t, ty + (to.ty - ty) * t, tz + (to.tz - tz) * t);
		}
	}

	private final int step = Integer.parseInt(System.getenv().getOrDefault("ARACEAE_VIDEO_STEP", "1"));
	private ClientGameTestContext context;
	private TestServerContext server;
	private String shot;
	private int frame;
	private boolean hud = true;
	private Eye eye;

	@Override
	public void runTest(ClientGameTestContext context) {
		String wanted = System.getenv("ARACEAE_VIDEO");
		if (wanted == null) {
			return;
		}
		this.context = context;
		try (var world = context.worldBuilder().create()) {
			this.server = world.getServer();
			this.run("time set 2500", "gamerule block_drops true", "gamerule send_command_feedback false", "gamerule random_tick_speed 0", "gamerule advance_time false", "gamerule advance_weather false", "gamerule spawn_mobs false",
					"forceload add -10 -10 110 20");
			context.waitTicks(20);
			for (int x = -10; x < 110; x += 20) {
				this.run("fillbiome %d -62 -10 %d -50 20 jungle".formatted(x, x + 19));
			}
			PhotoTests.build(this.server);
			this.run("fill 14 -57 0 26 -57 2 light[level=15]", "fill -5 -57 0 5 -57 2 light[level=14]", "fill -5 -60 -3 5 -60 -3 light[level=8]", "setblock -2 -59 4 air", "fill -4 -60 3 4 -60 4 spruce_slab[type=top]");
			context.getInput().resizeWindow(1920, 1080);
			context.runOnClient(client -> {
				client.options.renderDistance().set(12);
				client.getLanguageManager().setSelected("es_es");
				client.getLanguageManager().onResourceManagerReload(client.getResourceManager());
			});
			List<String> shots = wanted.equals("all") ? List.of("house", "pool", "plants", "wild", "grow", "water", "light", "ill", "cure", "cut", "cross", "pots", "books", "end") : List.of(wanted.split(","));
			if (shots.stream().anyMatch(List.of("house", "pool", "end")::contains)) {
				this.run("forceload add 173 -17 227 31");
				context.waitTicks(20);
				for (String line : Files.readAllLines(Path.of(System.getenv("ARACEAE_VIDEO_HOUSE")))) {
					if (!line.startsWith("gamerule") && !line.startsWith("tp") && !line.isBlank()) {
						this.server.runCommand(line);
					}
				}
			}
			for (String name : shots) {
				this.shot = name;
				this.frame = 0;
				this.run("clear @a", "kill @e[type=item]", "fill -4 -59 3 4 -57 4 air strict", "kill @e[type=item]");
				switch (name) {
					case "house" -> this.glide(125, 50, new Eye(206.35, -57.67, 10.13, 212.1, -58.05, 4.5), new Eye(207.8, -57.95, 9.3, 212.4, -57.9, 4.6));
					case "pool" -> this.glide(75, 55, new Eye(206.6, -57.9, 15.2, 212, -58.4, 16.5), new Eye(207.0, -57.2, 16.8, 212, -58.4, 16.2));
					case "end" -> this.glide(165, 50, new Eye(203.5, -58.6, -5, 201, -56.6, 0), new Eye(207.5, -56.2, -15, 200.5, -54.2, 0));
					case "plants" -> this.plants();
					case "wild" -> this.wild();
					case "grow" -> this.grow();
					case "water" -> this.water();
					case "light" -> this.table(90, "dracaena_marginata[age=3,look=yellow]", "goeppertia_orbifolia[age=3]", "philodendron_gloriosum[age=3,look=burnt]");
					case "ill" -> this.table(110, "epipremnum_aureum[age=3,look=yellow]", "anthurium_clarinervium[age=3,look=spotted]", "goeppertia_insignis[age=3,look=infested]", "crassula_ovata[age=3,look=mealy]");
					case "cure" -> this.cure();
					case "cut" -> this.cut();
					case "cross" -> this.cross();
					case "pots" -> this.pots();
					case "books" -> this.books();
					default -> throw new AssertionError(name);
				}
			}
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private void run(String... lines) {
		for (String line : lines) {
			this.server.runCommand(line);
		}
	}

	// --- Camara

	private void look(Eye at) {
		this.eye = at;
		this.context.runOnClient(client -> {
			double dx = at.tx - at.x;
			double dy = at.ty - at.y;
			double dz = at.tz - at.z;
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
			var player = client.player;
			player.setDeltaMovement(0, 0, 0);
			player.setPos(at.x, at.y - player.getEyeHeight(), at.z);
			player.setYRot(yaw);
			player.setXRot(pitch);
			player.setYHeadRot(yaw);
			player.setOldPosAndRot();
		});
	}

	private void shoot() {
		this.context.waitTick();
		if (this.eye != null) {
			this.look(this.eye);
		}
		if (this.frame % this.step == 0) {
			this.context.runOnClient(client -> client.gui.toastManager().clear());
			this.context.takeScreenshot(TestScreenshotOptions.of("%04d".formatted(this.frame / this.step)).disableCounterPrefix().withDeltaTicks(1.0F).withSize(1920, 1080)
					.withDestinationDir(Path.of(System.getenv("ARACEAE_VIDEO_DIR"), this.shot)));
		}
		this.frame++;
	}

	private void hold(int frames) {
		for (int i = 0; i < frames; i++) {
			this.shoot();
		}
	}

	/** De un sitio a otro, arrancando y parando suave. */
	private void go(int frames, Eye to) {
		Eye from = this.eye;
		for (int i = 1; i <= frames; i++) {
			double t = (double) i / frames;
			this.eye = from.mix(to, t * t * (3 - 2 * t));
			this.shoot();
		}
	}

	private void ready(boolean hud, String mode, int fov, Eye at) {
		if (this.hud != hud) {
			this.context.getInput().pressKey(InputConstants.KEY_F1);
			this.hud = hud;
		}
		this.run("gamemode %s @a".formatted(mode), "tp @a %f %f %f".formatted(at.x, at.y - 1.62, at.z).replace(',', '.'));
		this.context.runOnClient(client -> client.options.fov().set(fov));
		this.context.waitTicks(30);
		// Que se dibujen los trozos de mundo de alrededor antes de empezar.
		for (int i = 0; i < 30; i++) {
			this.look(at);
			this.context.waitTick();
		}
	}

	/** Camara libre, a paso constante. */
	private void glide(int frames, int fov, Eye from, Eye to) {
		this.ready(false, "spectator", fov, from);
		for (int i = 0; i < frames; i++) {
			this.eye = from.mix(to, (double) i / frames);
			this.shoot();
		}
	}

	private void use() {
		this.context.getInput().pressKey(options -> options.keyUse);
	}

	private void hotbar(String... items) {
		for (int i = 0; i < items.length; i++) {
			this.server.runCommand("item replace entity @a hotbar.%d with %s".formatted(i, items[i]));
		}
		this.pick(0);
	}

	private void pick(int slot) {
		this.context.getInput().pressKey(options -> options.keyHotbarSlots[slot]);
	}

	// --- Tomas

	private static int family(Variety plant) {
		return switch (plant.group()) {
			case MONSTERA -> 0;
			case PHILODENDRON -> 1;
			case ANTHURIUM, ALOCASIA, EPIPREMNUM -> 2;
			case AROID -> 3;
			case PALM -> 4;
			case TREE -> 5;
			case DRACAENA -> 6;
			case FERN -> 7;
			case LEAFY, TRAILING -> 8;
			case SUCCULENT -> 9;
			case FLOWER, ORCHID -> 10;
		};
	}

	/** Las 70, en dos baldas, de una pasada. */
	private void plants() {
		this.run("forceload add 295 -10 345 12");
		this.context.waitTicks(20);
		this.run("fill 296 -61 -6 342 -61 9 oak_planks", "fill 296 -60 8 342 -51 8 white_terracotta", "fill 296 -51 -6 342 -51 8 dark_oak_planks", "fill 296 -60 7 342 -60 7 bookshelf", "fill 296 -56 7 342 -56 7 dark_oak_slab[type=top]",
				"fill 296 -57 5 342 -57 5 light[level=13]", "fill 296 -52 5 342 -52 5 light[level=14]", "fill 296 -58 1 342 -58 1 light[level=12]");
		for (int x = 300; x <= 342; x += 7) {
			this.run("fill %d -60 8 %d -52 8 stripped_dark_oak_log".formatted(x, x));
		}
		String[] pots = {"terracotta", "white", "face", "light_blue", "basket", "pink", "tile", "green", "yellow", "leaf", "cyan"};
		var all = Arrays.stream(Variety.values()).sorted(Comparator.comparingInt(VideoTests::family)).toList();
		for (int i = 0; i < all.size(); i++) {
			var plant = all.get(i);
			int x = 337 - i / 2;
			int y = i % 2 == 0 ? -59 : -55;
			this.run("setblock %d %d 7 araceae:%s".formatted(x, y, plant.tall() ? i % 4 < 2 ? "planter" : "stand_pot" : pots[i % pots.length] + "_pot"),
					"setblock %d %d 7 araceae:%s[age=3%s]".formatted(x, y + 1, plant.id(), family(plant) == 10 || plant == Variety.STRELITZIA_REGINAE ? ",bloom=flower" : ""));
		}
		this.glide(240, 50, new Eye(331.5, -55.9, -1.2, 331.0, -56.1, 7), new Eye(308.5, -55.9, -1.2, 308.0, -56.1, 7));
	}

	/** Un rincon de selva, siempre el mismo: troncos, copas con claros, matas y las plantas entre medias. */
	private void wild() {
		var random = RandomSource.create(11);
		this.run("forceload add 378 -14 422 36");
		this.context.waitTicks(20);
		this.run("fillbiome 378 -62 -14 422 -40 36 jungle", "fill 380 -61 -10 420 -61 34 moss_block", "fill 380 -60 30 420 -40 34 jungle_leaves[persistent=true]", "fill 380 -60 -10 383 -40 34 jungle_leaves[persistent=true]",
				"fill 417 -60 -10 420 -40 34 jungle_leaves[persistent=true]");
		int[][] trees = {{393, 9}, {405, 8}, {399, 17}, {387, 14}, {411, 15}, {404, 23}, {392, 24}, {385, 4}, {414, 6}, {410, 26}};
		for (int x = 384; x < 417; x++) {
			for (int z = -8; z < 30; z++) {
				double d = Math.hypot(x - 400, z - 3);
				if (random.nextInt(100) < 78) {
					this.run("fill %d %d %d %d -45 %d jungle_leaves[persistent=true]".formatted(x, -52 + random.nextInt(3), z, x, z));
				}
				if (d > 3 && z > 2) {
					int kind = random.nextInt(100);
					if (kind < 9 && z > 8) {
						this.run("fill %d -60 %d %d %d %d jungle_leaves[persistent=true]".formatted(x, z, x, -60 + random.nextInt(2), z));
					} else {
						this.run("setblock %d -60 %d %s".formatted(x, z, kind < 30 ? "fern" : kind < 48 ? "short_grass" : kind < 52 ? "large_fern" : kind < 54 ? "azalea" : kind < 56 ? "mossy_cobblestone" : "air"));
					}
				}
			}
		}
		for (int[] tree : trees) {
			this.run("fill %d -60 %d %d -45 %d jungle_log".formatted(tree[0], tree[1], tree[0] + 1, tree[1] + 1));
		}
		this.run("fill 396 -59 -2 404 -59 -2 light[level=9]", "fill 392 -54 6 408 -54 6 light[level=13]", "fill 390 -55 13 412 -55 13 light[level=12]", "fill 390 -55 21 412 -55 21 light[level=12]");
		String[][] wild = {{"398", "4", "alocasia_reginula"}, {"403", "5", "anthurium_warocqueanum"}, {"400", "4", "philodendron_gloriosum"}, {"401", "7", "caladium_bicolor"}, {"397", "7", "nephrolepis_exaltata"}, {"402", "3", "goeppertia_orbifolia"},
				{"396", "5", "howea_forsteriana"}, {"399", "6", "spathiphyllum_wallisii"}, {"404", "4", "begonia_maculata"}, {"395", "3", "asplenium_nidus"}, {"407", "6", "dypsis_lutescens"}, {"398", "10", "chamaedorea_elegans"}, {"402", "11", "strelitzia_reginae"}};
		for (String[] plant : wild) {
			this.run("setblock %s -60 %s araceae:%s[age=3%s]".formatted(plant[0], plant[1], plant[2], plant[2].matches("spathi.*|strel.*|philo.*") ? ",bloom=flower" : ""));
		}
		for (int y = -60; y < -54; y++) {
			String state = "[age=%d,support=south]".formatted(y == -55 ? 2 : 3);
			this.run("setblock 393 %d 8 araceae:monstera_deliciosa%s".formatted(y, state), "setblock 405 %d 7 araceae:epipremnum_pinnatum%s".formatted(y, state), "setblock 406 %d 7 araceae:monstera_adansonii%s".formatted(y, state), "setblock 399 %d 16 araceae:monstera_deliciosa%s".formatted(y, state));
		}
		this.glide(105, 42, new Eye(402.4, -58.5, -1.2, 399.8, -58.5, 8), new Eye(398.9, -58.7, 0.0, 400.1, -58.4, 8));
	}

	/** A camara rapida: de esqueje a adulta. */
	private void grow() {
		String[] plants = {"monstera_adansonii", "strelitzia_reginae", "monstera_deliciosa", "philodendron_pink_princess", "caladium_bicolor"};
		this.run("fill 16 -60 3 24 -57 6 air strict", "gamerule random_tick_speed 0");
		for (int i = 0; i < plants.length; i++) {
			int x = 23 - i;
			boolean climbs = i == 0 || i == 2 || i == 3;
			this.run("setblock %d -60 4 araceae:planter".formatted(x), "setblock %d -59 4 araceae:%s".formatted(x, plants[i]));
			if (climbs) {
				this.run("setblock %d -60 5 araceae:planter".formatted(x), "fill %d -59 5 %d -56 5 araceae:moss_pole".formatted(x, x), "setblock %d -59 4 air".formatted(x), "setblock %d -59 4 araceae:%s[support=south]".formatted(x, plants[i]));
			}
		}
		this.ready(false, "spectator", 38, new Eye(21.9, -57.9, -2.4, 21.5, -58.0, 4));
		this.eye = new Eye(21.9, -57.9, -2.4, 21.5, -58.0, 4);
		this.hold(12);
		this.run("gamerule random_tick_speed 700");
		this.go(185, new Eye(21.1, -57.5, -1.6, 21.5, -57.7, 4));
		this.run("gamerule random_tick_speed 0");
		this.hold(8);
		this.run("fill 16 -59 3 24 -56 6 air strict", "fill 16 -60 3 24 -60 6 air strict");
	}

	private void pot(int x, String pot, String plant) {
		this.run("setblock %d -59 4 araceae:%s".formatted(x, pot), "setblock %d -58 4 araceae:%s".formatted(x, plant));
	}

	private void water() {
		this.pot(0, "white_pot", "spathiphyllum_wallisii[age=3,look=wilted,bloom=flower]{tended:1b,water:8,vigor:90}");
		this.pot(2, "leaf_pot", "aglaonema_commutatum[age=3]");
		this.pot(-2, "tile_pot", "peperomia_argyreia[age=3]");
		this.ready(true, "creative", 50, new Eye(0.9, -58.38, 1.4, 0.6, -57.75, 4.5));
		this.hotbar("araceae:watering_can");
		this.context.waitTicks(50);
		this.hold(28);
		this.use();
		this.hold(10);
		this.use();
		this.go(62, new Eye(0.4, -58.3, 1.7, 0.5, -57.75, 4.5));
	}

	/** Una fila de macetas en la mesa, de izquierda a derecha. */
	private void table(int frames, String... plants) {
		String[] pots = {"terracotta_pot", "yellow_pot", "light_blue_pot", "pink_pot"};
		int left = plants.length == 4 ? 3 : 2;
		for (int i = 0; i < plants.length; i++) {
			this.pot(left - i * 2, pots[i], plants[i]);
		}
		double middle = left + 1.5 - plants.length;
		this.glide(frames, 45, new Eye(middle + 0.9, -57.6, -0.6, middle + 0.3, -57.9, 4.5), new Eye(middle - 0.9, -57.6, -0.3, middle - 0.3, -57.9, 4.5));
	}

	private void cure() {
		this.pot(2, "yellow_pot", "anthurium_clarinervium[age=3,look=spotted]{tended:1b,water:60,vigor:80,ailment:\"leaf_spot\"}");
		this.pot(0, "pink_pot", "crassula_ovata[age=3,look=mealy]{tended:1b,water:60,vigor:80,ailment:\"mealybugs\"}");
		this.pot(-2, "terracotta_pot", "epipremnum_aureum[age=3,look=yellow]{tended:1b,water:60,vigor:80,ailment:\"root_rot\"}");
		this.ready(true, "creative", 50, new Eye(1.9, -58.2, 1.3, 2.5, -57.7, 4.5));
		this.hotbar("araceae:fungicide", "araceae:soap", "shears");
		this.context.waitTicks(50);
		for (int i = 0; i < 3; i++) {
			if (i > 0) {
				this.pick(i);
				this.go(16, new Eye(1.9 - i * 1.4, -58.2, 1.3, 2.5 - i * 2, -57.7, 4.5));
			}
			this.hold(10);
			this.use();
			this.hold(22);
		}
	}

	private void cut() {
		this.run("fill 15 -60 3 25 -57 6 air strict", "setblock 21 -60 4 araceae:planter", "setblock 21 -60 5 araceae:planter", "fill 21 -59 5 21 -57 5 araceae:moss_pole", "fill 17 -60 3 19 -60 3 spruce_slab[type=top]",
				"fill 17 -59 3 19 -59 3 araceae:clear_cup");
		for (int i = 0; i < 3; i++) {
			this.run("setblock 21 %d 4 araceae:monstera_deliciosa[age=3,support=south]".formatted(-59 + i));
		}
		this.ready(true, "creative", 55, new Eye(20.9, -58.0, 0.9, 21.5, -57.9, 4.5));
		this.hotbar("shears", "araceae:monstera_deliciosa 3");
		this.context.waitTicks(50);
		this.hold(14);
		this.go(12, new Eye(20.9, -58.2, 1.0, 21.5, -58.35, 4.5));
		this.use();
		this.hold(30);
		this.pick(1);
		this.go(16, new Eye(19.2, -57.6, 0.9, 19.5, -58.5, 3.5));
		for (int i = 0; i < 3; i++) {
			this.use();
			this.hold(8);
			if (i < 2) {
				this.go(9, new Eye(18.7 - i * 0.5, -57.6, 0.9, 18.5 - i, -58.5, 3.5));
			}
		}
		this.go(26, new Eye(18.4, -57.9, 0.6, 18.4, -58.1, 3.5));
		this.run("fill 15 -59 3 25 -57 6 air strict", "fill 15 -60 3 25 -60 6 air strict");
	}

	private void cross() {
		this.pot(1, "terracotta_pot", "philodendron_melanochrysum[age=3,bloom=flower]");
		this.pot(-1, "white_pot", "philodendron_gloriosum[age=3,bloom=flower]");
		this.ready(true, "creative", 50, new Eye(1.0, -58.2, 1.3, 1.5, -57.7, 4.5));
		this.hotbar("brush");
		this.server.runOnServer(minecraft -> minecraft.getPlayerList().getPlayers().getFirst().getInventory().setItem(1, VarietyItem.of(ModItems.POLLEN, Variety.PHILODENDRON_MELANOCHRYSUM, 1)));
		this.context.waitTicks(50);
		this.hold(14);
		this.use();
		this.hold(18);
		this.pick(1);
		this.go(18, new Eye(-0.1, -58.2, 1.3, -0.5, -57.7, 4.5));
		this.hold(4);
		this.use();
		this.hold(20);
		this.run("setblock -1 -58 4 araceae:philodendron_gloriosum[age=3,bloom=fruit]");
		this.hold(16);
		this.run("setblock -1 -58 4 araceae:philodendron_glorious[age=3]");
		this.go(40, new Eye(-0.5, -58.1, 1.7, -0.5, -57.8, 4.5));
	}

	private void pots() {
		String[][] row = {{"clear_cup", "monstera_deliciosa_albo[age=1]"}, {"face_pot", "echeveria_elegans[age=3]"}, {"basket_pot", "nephrolepis_exaltata[age=3]"}, {"tile_pot", "phalaenopsis_amabilis[age=3,bloom=flower]"}, {"leaf_pot", "pilea_peperomioides[age=3]"},
				{"pink_pot", "begonia_maculata[age=3]"}, {"yellow_pot", "tradescantia_zebrina[age=3]"}, {"stand_pot", "alocasia_reginula[age=3]"}, {"light_blue_pot", "adiantum_raddianum[age=3]"}};
		for (int i = 0; i < row.length; i++) {
			this.pot(4 - i, row[i][0], row[i][1]);
		}
		this.glide(80, 45, new Eye(2.6, -57.4, 0.4, 2.2, -58.2, 4.5), new Eye(-1.4, -57.4, 0.4, -1.8, -58.2, 4.5));
	}

	private void books() {
		this.pot(0, "leaf_pot", "monstera_deliciosa[age=2]{tended:1b,water:70,vigor:100}");
		this.ready(true, "creative", 50, new Eye(0.5, -58.38, 1.4, 0.5, -57.75, 4.5));
		this.hotbar("araceae:plant_meter", "araceae:guide");
		this.context.waitTicks(50);
		this.hold(12);
		this.use();
		this.context.waitForScreen(MeterScreen.class);
		this.hold(48);
		this.context.getInput().pressKey(InputConstants.KEY_RIGHT);
		this.hold(40);
		this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		this.context.waitForScreen(null);
		this.pick(1);
		this.hold(8);
		this.use();
		this.context.waitForScreen(GuideScreen.class);
		this.hold(24);
		this.context.getInput().pressKey(InputConstants.KEY_RIGHT);
		this.hold(30);
		this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		this.context.waitForScreen(null);
	}
}
