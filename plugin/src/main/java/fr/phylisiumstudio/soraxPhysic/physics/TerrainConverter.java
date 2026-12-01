package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.Shape;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Turns a region of blocks into a static collision shape: the solid blocks merged into as few boxes as possible.
 */
public final class TerrainConverter {

    /**
     * Tells whether the block at the given world coordinates is air.
     */
    @FunctionalInterface
    public interface AirTest {
        boolean isAir(int x, int y, int z);
    }

    /**
     * Gives the air test of one chunk, in world coordinates.
     */
    @FunctionalInterface
    public interface ChunkAirSource {
        AirTest chunk(int chunkX, int chunkZ);
    }

    private TerrainConverter() {
    }

    /**
     * Greedy merge: each box grows along Y, then Z, then X, over solid blocks not taken by a previous box.
     *
     * @return boxes covering exactly the solid blocks in [min, max) on each axis, or empty if there are none
     */
    public static Optional<Shape.Compound> solidBoxes(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, AirTest air) {
        int sizeX = maxX - minX, sizeY = maxY - minY, sizeZ = maxZ - minZ;
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) {
            return Optional.empty();
        }

        boolean[] solid = new boolean[sizeX * sizeY * sizeZ];
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int y = 0; y < sizeY; y++) {
                    solid[index(x, y, z, sizeY, sizeZ)] = !air.isAir(minX + x, minY + y, minZ + z);
                }
            }
        }

        List<Shape.Compound.Child> children = new ArrayList<>();
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int y = 0; y < sizeY; y++) {
                    if (!solid[index(x, y, z, sizeY, sizeZ)]) {
                        continue;
                    }
                    int height = 1;
                    while (y + height < sizeY && solid[index(x, y + height, z, sizeY, sizeZ)]) {
                        height++;
                    }
                    int depth = 1;
                    while (z + depth < sizeZ && allSolid(solid, x, x + 1, y, y + height, z + depth, z + depth + 1, sizeY, sizeZ)) {
                        depth++;
                    }
                    int width = 1;
                    while (x + width < sizeX && allSolid(solid, x + width, x + width + 1, y, y + height, z, z + depth, sizeY, sizeZ)) {
                        width++;
                    }
                    take(solid, x, x + width, y, y + height, z, z + depth, sizeY, sizeZ);

                    Vector3f half = new Vector3f(width / 2f, height / 2f, depth / 2f);
                    Vector3f center = new Vector3f(minX + x, minY + y, minZ + z).add(half);
                    children.add(new Shape.Compound.Child(new Shape.Box(half), center));
                }
            }
        }
        return children.isEmpty() ? Optional.empty() : Optional.of(new Shape.Compound(children));
    }

    /**
     * Build the air test used to convert the region [minX, maxX) x [minZ, maxZ): reads every chunk the
     * region overlaps, and treats anything outside [minY, maxY) as air.
     */
    public static AirTest regionAirTest(int minX, int minZ, int maxX, int maxZ, int minY, int maxY, ChunkAirSource source) {
        Map<Long, AirTest> chunks = new HashMap<>();
        for (int chunkX = minX >> 4; chunkX <= (maxX - 1) >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= (maxZ - 1) >> 4; chunkZ++) {
                chunks.put(chunkKey(chunkX, chunkZ), source.chunk(chunkX, chunkZ));
            }
        }
        return (x, y, z) -> {
            if (y < minY || y >= maxY) {
                return true;
            }
            AirTest chunk = chunks.get(chunkKey(x >> 4, z >> 4));
            return chunk == null || chunk.isAir(x, y, z);
        };
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    private static int index(int x, int y, int z, int sizeY, int sizeZ) {
        return (x * sizeZ + z) * sizeY + y;
    }

    private static boolean allSolid(boolean[] solid, int x0, int x1, int y0, int y1, int z0, int z1, int sizeY, int sizeZ) {
        for (int x = x0; x < x1; x++) {
            for (int z = z0; z < z1; z++) {
                for (int y = y0; y < y1; y++) {
                    if (!solid[index(x, y, z, sizeY, sizeZ)]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static void take(boolean[] solid, int x0, int x1, int y0, int y1, int z0, int z1, int sizeY, int sizeZ) {
        for (int x = x0; x < x1; x++) {
            for (int z = z0; z < z1; z++) {
                for (int y = y0; y < y1; y++) {
                    solid[index(x, y, z, sizeY, sizeZ)] = false;
                }
            }
        }
    }
}
