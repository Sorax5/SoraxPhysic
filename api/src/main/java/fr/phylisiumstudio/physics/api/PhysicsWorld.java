package fr.phylisiumstudio.physics.api;

/**
 * A simulated world. Implementations are not required to be thread-safe:
 * callers must only use a world from a single thread at a time.
 */
public interface PhysicsWorld extends AutoCloseable {

    /**
     * Add a body to the world.
     *
     * @param definition the body definition; a mass of 0 makes the body static
     * @return the created body
     */
    PhysicsBody addBody(BodyDefinition definition);

    /**
     * Remove a body from the world. Removing a body twice has no effect.
     *
     * @param body the body to remove
     */
    void removeBody(PhysicsBody body);

    /**
     * Advance the simulation.
     * <p>
     * Semantics follow Bullet: the world advances with a fixed internal step of 1/60 s,
     * {@code deltaSeconds} is accumulated and {@code maxSubSteps} caps the number of internal steps
     * performed by this call. Implementations whose library splits the delta differently must
     * keep an accumulator to honor this contract.
     *
     * @param deltaSeconds the elapsed simulated time
     * @param maxSubSteps  the maximum number of internal steps for this call
     */
    void step(float deltaSeconds, int maxSubSteps);

    @Override
    void close();
}
