package fr.phylisiumstudio.physics.api;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShapeTest {

    @Test
    void boxRejectsNonPositiveHalfExtents() {
        assertThrows(IllegalArgumentException.class, () -> new Shape.Box(new Vector3f(0, 1, 1)));
    }

    @Test
    void sphereRejectsNonPositiveRadius() {
        assertThrows(IllegalArgumentException.class, () -> new Shape.Sphere(0));
    }

    @Test
    void bodyDefinitionRejectsNegativeMass() {
        assertThrows(IllegalArgumentException.class, () -> new BodyDefinition(
                new Shape.Sphere(1), -1, new Vector3f(), new Quaternionf(), 0, 0.5f));
    }

    @Test
    void compoundIsImmutableCopy() {
        List<Shape.Compound.Child> source = new ArrayList<>();
        source.add(new Shape.Compound.Child(new Shape.Sphere(1), new Vector3f()));
        Shape.Compound compound = new Shape.Compound(source);

        source.add(new Shape.Compound.Child(new Shape.Sphere(1), new Vector3f()));

        assertEquals(1, compound.children().size());
        assertThrows(UnsupportedOperationException.class,
                () -> compound.children().add(new Shape.Compound.Child(new Shape.Sphere(1), new Vector3f())));
    }

    @Test
    void boxCopiesVector() {
        Vector3f halfExtents = new Vector3f(1, 1, 1);
        Shape.Box box = new Shape.Box(halfExtents);

        halfExtents.set(5, 5, 5);

        assertEquals(1f, box.halfExtents().x());
    }
}
