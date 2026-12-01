package fr.phylisiumstudio.physics.api;

import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

/**
 * Everything an engine needs to create a body.
 *
 * @param shape       the collision shape
 * @param mass        the mass, 0 for a static body
 * @param position    the initial position of the body origin
 * @param rotation    the initial orientation
 * @param restitution the bounciness
 * @param friction    the friction coefficient
 */
public record BodyDefinition(Shape shape, float mass, Vector3fc position, Quaternionfc rotation,
                             float restitution, float friction) {
    public BodyDefinition {
        Objects.requireNonNull(shape, "shape");
        if (mass < 0) {
            throw new IllegalArgumentException("Mass must be >= 0: " + mass);
        }
        position = new Vector3f(Objects.requireNonNull(position, "position"));
        rotation = new Quaternionf(Objects.requireNonNull(rotation, "rotation"));
    }
}
