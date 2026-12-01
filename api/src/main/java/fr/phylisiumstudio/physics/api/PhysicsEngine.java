package fr.phylisiumstudio.physics.api;

/**
 * Entry point of a physics library implementation, discovered through {@link java.util.ServiceLoader}.
 */
public interface PhysicsEngine extends AutoCloseable {

    /**
     * @return the identifier used in the plugin configuration, e.g. {@code "bullet"}
     */
    String id();

    /**
     * @return a new, empty physics world
     */
    PhysicsWorld createWorld();

    @Override
    void close();
}
