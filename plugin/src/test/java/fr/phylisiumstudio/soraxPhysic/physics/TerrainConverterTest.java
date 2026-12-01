package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.Shape;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerrainConverterTest {

    @Test
    void singleBlockGivesOneBox() {
        Optional<Shape.Compound> result = TerrainConverter.surfaceBoxes(0, 0, 0, 1, 1, 1,
                (x, y, z) -> !(x == 0 && y == 0 && z == 0));

        assertTrue(result.isPresent());
        assertEquals(1, result.get().children().size());
        assertEquals(new Vector3f(0.5f, 0.5f, 0.5f), result.get().children().getFirst().offset());
    }

    @Test
    void buriedBlockIsSkipped() {
        TerrainConverter.AirTest air = (x, y, z) -> x < 0 || x > 4 || y < 0 || y > 4 || z < 0 || z > 4;

        Shape.Compound result = TerrainConverter.surfaceBoxes(0, 0, 0, 5, 5, 5, air).orElseThrow();

        assertFalse(result.children().stream()
                .anyMatch(child -> child.offset().equals(new Vector3f(2.5f, 2.5f, 2.5f))));
        assertTrue(result.children().stream()
                .anyMatch(child -> child.offset().equals(new Vector3f(0.5f, 0.5f, 0.5f))));
    }

    @Test
    void emptyRegionGivesEmpty() {
        assertTrue(TerrainConverter.surfaceBoxes(0, 0, 0, 4, 4, 4, (x, y, z) -> true).isEmpty());
    }
}
