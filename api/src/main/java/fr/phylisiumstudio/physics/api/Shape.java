package fr.phylisiumstudio.physics.api;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Objects;

/**
 * Collision shape description. Sealed: adding a shape forces every engine to handle it.
 */
public sealed interface Shape permits Shape.Box, Shape.Sphere, Shape.Compound {

    /**
     * Axis-aligned box centered on the body origin.
     */
    record Box(Vector3fc halfExtents) implements Shape {
        public Box {
            Objects.requireNonNull(halfExtents, "halfExtents");
            if (halfExtents.x() <= 0 || halfExtents.y() <= 0 || halfExtents.z() <= 0) {
                throw new IllegalArgumentException("Box half extents must be > 0: " + halfExtents);
            }
            halfExtents = new Vector3f(halfExtents);
        }
    }

    /**
     * Sphere centered on the body origin.
     */
    record Sphere(float radius) implements Shape {
        public Sphere {
            if (radius <= 0) {
                throw new IllegalArgumentException("Sphere radius must be > 0: " + radius);
            }
        }
    }

    /**
     * Several shapes placed relative to the body origin.
     */
    record Compound(List<Child> children) implements Shape {
        public Compound {
            children = List.copyOf(children);
        }

        public record Child(Shape shape, Vector3fc offset) {
            public Child {
                Objects.requireNonNull(shape, "shape");
                offset = new Vector3f(Objects.requireNonNull(offset, "offset"));
            }
        }
    }
}
