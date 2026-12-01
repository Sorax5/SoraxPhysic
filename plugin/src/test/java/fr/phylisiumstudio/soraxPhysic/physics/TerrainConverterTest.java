package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.Shape;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerrainConverterTest {

    @Test
    void singleBlockGivesOneBox() {
        Optional<Shape.Compound> result = TerrainConverter.solidBoxes(0, 0, 0, 1, 1, 1,
                (x, y, z) -> !(x == 0 && y == 0 && z == 0));

        assertTrue(result.isPresent());
        assertEquals(1, result.get().children().size());
        assertBox(result.get().children().getFirst(), new Vector3f(0.5f), new Vector3f(0.5f));
    }

    @Test
    void solidCubeMergesIntoOneBox() {
        Shape.Compound result = TerrainConverter.solidBoxes(0, 0, 0, 5, 5, 5, (x, y, z) -> false).orElseThrow();

        assertEquals(1, result.children().size());
        assertBox(result.children().getFirst(), new Vector3f(2.5f), new Vector3f(2.5f));
    }

    @Test
    void flatChunkIsOneBox() {
        TerrainConverter.AirTest air = TerrainConverter.regionAirTest(0, 0, 16, 16, -64, 320,
                (chunkX, chunkZ) -> (x, y, z) -> y >= 64);

        Shape.Compound result = TerrainConverter.solidBoxes(0, 0, 0, 16, 256, 16, air).orElseThrow();

        assertEquals(1, result.children().size());
        assertBox(result.children().getFirst(), new Vector3f(8, 32, 8), new Vector3f(8, 32, 8));
    }

    @Test
    void emptyRegionGivesEmpty() {
        assertTrue(TerrainConverter.solidBoxes(0, 0, 0, 4, 4, 4, (x, y, z) -> true).isEmpty());
    }

    @Test
    void boxesCoverExactlyTheSolidBlocks() {
        int size = 12;
        Random random = new Random(42);
        Set<List<Integer>> solids = new HashSet<>();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    if (random.nextFloat() < 0.6f) {
                        solids.add(List.of(x, y, z));
                    }
                }
            }
        }

        List<Shape.Compound.Child> boxes = TerrainConverter.solidBoxes(0, 0, 0, size, size, size,
                (x, y, z) -> !solids.contains(List.of(x, y, z))).orElseThrow().children();

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    Vector3f center = new Vector3f(x + 0.5f, y + 0.5f, z + 0.5f);
                    long covering = boxes.stream().filter(box -> contains(box, center)).count();
                    assertEquals(solids.contains(List.of(x, y, z)) ? 1 : 0, covering, "block " + x + " " + y + " " + z);
                }
            }
        }
        assertTrue(boxes.size() < solids.size());
    }

    @Test
    void readsOnlyTheChunksOfTheRegion() {
        Set<List<Integer>> read = new HashSet<>();
        TerrainConverter.regionAirTest(0, 0, 16, 16, 0, 256, (chunkX, chunkZ) -> {
            read.add(List.of(chunkX, chunkZ));
            return (x, y, z) -> true;
        });

        assertEquals(Set.of(List.of(0, 0)), read);
    }

    @Test
    void outsideWorldHeightIsAir() {
        TerrainConverter.AirTest air = TerrainConverter.regionAirTest(0, 0, 16, 16, 0, 256, (chunkX, chunkZ) -> (x, y, z) -> false);

        assertTrue(air.isAir(0, -1, 0));
        assertTrue(air.isAir(0, 256, 0));
        assertFalse(air.isAir(0, 0, 0));
    }

    private static void assertBox(Shape.Compound.Child child, Vector3fc offset, Vector3fc halfExtents) {
        assertEquals(offset, child.offset());
        assertEquals(halfExtents, ((Shape.Box) child.shape()).halfExtents());
    }

    private static boolean contains(Shape.Compound.Child child, Vector3fc point) {
        Vector3fc half = ((Shape.Box) child.shape()).halfExtents();
        Vector3fc offset = child.offset();
        return Math.abs(point.x() - offset.x()) < half.x()
                && Math.abs(point.y() - offset.y()) < half.y()
                && Math.abs(point.z() - offset.z()) < half.z();
    }
}
