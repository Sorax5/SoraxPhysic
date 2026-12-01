package fr.phylisiumstudio.physics.api;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * A body living in a {@link PhysicsWorld}. Same threading rule as its world.
 */
public interface PhysicsBody {

    /**
     * @param dest the vector receiving the position of the center of mass
     * @return {@code dest}
     */
    Vector3f position(Vector3f dest);

    /**
     * @param dest the quaternion receiving the orientation
     * @return {@code dest}
     */
    Quaternionf rotation(Quaternionf dest);

    /**
     * Apply an impulse, waking the body up if needed.
     *
     * @param impulse          the impulse
     * @param relativePosition the application point, as an offset from the center of mass
     */
    void applyImpulse(Vector3fc impulse, Vector3fc relativePosition);

    /**
     * @return true if the body has a mass of 0
     */
    boolean isStatic();
}
