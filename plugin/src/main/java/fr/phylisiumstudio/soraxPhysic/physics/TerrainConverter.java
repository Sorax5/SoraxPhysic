package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.Shape;
import org.bukkit.block.BlockFace;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Turns a region of blocks into a static collision shape: one unit box per solid block touching air.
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

    private static final Shape.Box BLOCK = new Shape.Box(new Vector3f(0.5f));
    private static final List<BlockFace> NEIGHBORS = Arrays.stream(BlockFace.values())
            .filter(face -> face != BlockFace.SELF)
            .toList();
    private static final int NEIGHBOR_REACH = NEIGHBORS.stream()
            .mapToInt(face -> Math.max(Math.abs(face.getModX()), Math.abs(face.getModZ())))
            .max()
            .orElse(1);

    private TerrainConverter() {
    }

    /**
     * @return the boxes of the surface blocks in [min, max) on each axis, or empty if there are none
     */
    public static Optional<Shape.Compound> surfaceBoxes(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, AirTest air) {
        List<Shape.Compound.Child> children = new ArrayList<>();
        for (int x = minX; x < maxX; x++) {
            for (int z = minZ; z < maxZ; z++) {
                for (int y = minY; y < maxY; y++) {
                    if (!air.isAir(x, y, z) && isAdjacentToAir(x, y, z, air)) {
                        children.add(new Shape.Compound.Child(BLOCK, new Vector3f(x + 0.5f, y + 0.5f, z + 0.5f)));
                    }
                }
            }
        }
        return children.isEmpty() ? Optional.empty() : Optional.of(new Shape.Compound(children));
    }

    /**
     * Build the air test used to convert the region [minX, maxX) x [minZ, maxZ): reads every chunk the
     * neighborhood can reach, and treats anything outside [minY, maxY) as air.
     */
    public static AirTest regionAirTest(int minX, int minZ, int maxX, int maxZ, int minY, int maxY, ChunkAirSource source) {
        int reach = NEIGHBOR_REACH;
        Map<Long, AirTest> chunks = new HashMap<>();
        for (int chunkX = (minX - reach) >> 4; chunkX <= (maxX - 1 + reach) >> 4; chunkX++) {
            for (int chunkZ = (minZ - reach) >> 4; chunkZ <= (maxZ - 1 + reach) >> 4; chunkZ++) {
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

    private static boolean isAdjacentToAir(int x, int y, int z, AirTest air) {
        for (BlockFace face : NEIGHBORS) {
            if (air.isAir(x + face.getModX(), y + face.getModY(), z + face.getModZ())) {
                return true;
            }
        }
        return false;
    }
}
