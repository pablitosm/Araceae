package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.plant.Variety;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Compara, pixel a pixel, lo que se ve de cada planta con lo que se selecciona al apuntar ahi. Solo con ARACEAE_SHAPES.
 * En las fotos pintadas: verde, bien; rojo, se ve la planta y no se le da; azul, se le da a la planta donde no hay nada; amarillo, donde se ve la maceta.
 */
public final class ShapeTests implements FabricClientGameTest {
	private static final int ROW = 8;
	private static final int Z = 6;

	/** Lo que hay en un sitio de la fila. */
	private record Target(BlockPos pos, VoxelShape plant, VoxelShape pot) {
	}

	private record View(Vec3 eye, Matrix4f back, List<Target> targets) {
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getenv("ARACEAE_SHAPES") == null) {
			return;
		}
		try (var world = context.worldBuilder().create()) {
			var server = world.getServer();
			for (String line : List.of("time set noon", "gamerule send_command_feedback false", "gamerule random_tick_speed 0", "gamerule advance_time false", "gamerule spawn_mobs false", "gamerule block_drops false",
					"gamemode spectator @a", "forceload add -20 -20 20 20", "fill -16 -61 -16 16 -61 12 white_concrete", "fill -16 -60 9 16 -50 9 white_concrete", "fill -14 -61 6 14 -61 6 grass_block",
					"tp @a 0.5 -52 -12 0 20")) {
				server.runCommand(line);
			}
			context.getInput().resizeWindow(1800, 700);
			context.runOnClient(client -> client.options.fov().set(30));
			context.getInput().pressKey(InputConstants.KEY_F1);
			context.waitTicks(60);
			var all = Variety.values();
			for (String pot : new String[] {"", "white_pot", "clear_cup", "orchid_pot"}) {
				server.runCommand("fill -14 -60 6 14 -56 6 air strict");
				for (int i = 0; i < ROW && !pot.isEmpty(); i++) {
					server.runCommand("setblock %d -60 %d araceae:%s[fill=soil]".formatted(x(i), Z, pot));
				}
				context.waitTicks(8);
				var empty = read(context.takeScreenshot("shapes_empty_" + pot));
				int y = pot.isEmpty() ? -60 : -59;
				for (int age = 0; age < (pot.equals("clear_cup") ? 3 : 4); age++) {
					for (int first = 0; first < all.length; first += ROW) {
						int count = Math.min(ROW, all.length - first);
						for (int i = 0; i < count; i++) {
							server.runCommand("setblock %d %d %d araceae:%s[age=%d,sunk=%s]{tended:1b,water:100,vigor:100}".formatted(x(i), y, Z, all[first + i].id(), age, !pot.isEmpty()));
						}
						context.waitTicks(4);
						String name = "shapes_%s_%d_%02d".formatted(pot.isEmpty() ? "ground" : pot, age, first / ROW);
						Path file = context.takeScreenshot(name);
						var seen = read(file);
						var view = context.computeOnClient(client -> {
							var targets = new ArrayList<Target>();
							for (int i = 0; i < count; i++) {
								var pos = new BlockPos(x(i), y, Z);
								targets.add(new Target(pos, client.level.getBlockState(pos).getShape(client.level, pos), client.level.getBlockState(pos.below()).getShape(client.level, pos.below())));
							}
							var camera = client.gameRenderer.mainCamera();
							return new View(camera.position(), camera.getViewRotationProjectionMatrix(new Matrix4f()).invert(), targets);
						});
						var totals = compare(view, seen, empty);
						for (int i = 0; i < count; i++) {
							int[] t = totals[i];
							var box = view.targets.get(i).plant.bounds();
							System.out.println(String.format(Locale.ROOT, "SHAPE %s %d %s seen=%d good=%d onPot=%d lost=%d air=%d overPot=%d box=%.1f,%.1f,%.1f>%.1f,%.1f,%.1f", pot.isEmpty() ? "ground" : pot, age, all[first + i].id(),
									t[0] + t[1] + t[2], t[0], t[1], t[2], t[3], t[4], box.minX * 16, box.minY * 16, box.minZ * 16, box.maxX * 16, box.maxY * 16, box.maxZ * 16));
						}
						try {
							ImageIO.write(seen, "png", file.toFile());
						} catch (IOException e) {
							throw new UncheckedIOException(e);
						}
						server.runCommand("fill -14 %d 6 14 -56 6 air strict".formatted(y));
					}
				}
			}
			context.getInput().pressKey(InputConstants.KEY_F1);
		}
	}

	private static int x(int i) {
		return 11 - i * 3;
	}

	/** Por planta: bien, se da a la maceta, no se da a nada, sobra en el aire y sobra sobre la maceta. */
	private static int[][] compare(View view, BufferedImage seen, BufferedImage empty) {
		int[][] totals = new int[view.targets.size()][5];
		for (int py = 0; py < seen.getHeight(); py++) {
			for (int px = 0; px < seen.getWidth(); px++) {
				var far = view.back.transform(new Vector4f((px + 0.5F) / seen.getWidth() * 2 - 1, 1 - (py + 0.5F) / seen.getHeight() * 2, 0.5F, 1));
				var way = new Vec3(far.x / far.w, far.y / far.w, far.z / far.w).normalize();
				way = way.z < 0 ? way.scale(-1) : way;
				double reach = (Z + 0.5 - view.eye.z) / way.z;
				var middle = view.eye.add(way.scale(reach));
				int i = Math.floorDiv((int) Math.floor((x(0) + 2 - middle.x) * 1000), 3000);
				if (i < 0 || i >= totals.length || middle.y < -61.5 || middle.y > -56) {
					continue;
				}
				var target = view.targets.get(i);
				var end = view.eye.add(way.scale(reach + 3));
				var plant = target.plant.clip(view.eye, end, target.pos);
				var pot = target.pot.clip(view.eye, end, target.pos.below());
				boolean hit = plant != null && (pot == null || plant.getLocation().distanceToSqr(view.eye) < pot.getLocation().distanceToSqr(view.eye));
				boolean visible = differ(seen.getRGB(px, py), empty.getRGB(px, py));
				if (!visible && !hit) {
					continue;
				}
				int kind = visible ? hit ? 0 : pot != null ? 1 : 2 : pot != null ? 4 : 3;
				totals[i][kind]++;
				int color = new int[] {0x00C000, 0xFF8000, 0xFF0000, 0x4060FF, 0xE0E000}[kind];
				int old = seen.getRGB(px, py);
				seen.setRGB(px, py, 0xFF000000 | (old >> 1 & 0x7F7F7F) + (color >> 1 & 0x7F7F7F));
			}
		}
		return totals;
	}

	private static boolean differ(int a, int b) {
		int sum = 0;
		for (int shift = 0; shift < 24; shift += 8) {
			sum += Math.abs((a >> shift & 0xFF) - (b >> shift & 0xFF));
		}
		return sum > 20;
	}

	private static BufferedImage read(Path file) {
		try {
			return ImageIO.read(file.toFile());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
