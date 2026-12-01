package fr.phylisiumstudio.soraxPhysic.models;

import fr.phylisiumstudio.soraxPhysic.simulation.BodyState;
import fr.phylisiumstudio.soraxPhysic.simulation.WorldSimulation;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Interaction;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.UUID;

/**
 * A physics object displayed in the world. Safe to use from the main thread:
 * reads come from the last simulation snapshot (at most one tick old), writes are queued.
 */
public class RigidBlock {
    private final UUID uniqueId;
    private final WorldSimulation simulation;
    private final BlockDisplay blockDisplay;
    private final Interaction interaction;
    private final Vector3f spawnPosition;

    public RigidBlock(UUID uniqueId, WorldSimulation simulation, BlockDisplay blockDisplay, Interaction interaction, Vector3fc spawnPosition) {
        this.uniqueId = uniqueId;
        this.simulation = simulation;
        this.blockDisplay = blockDisplay;
        this.interaction = interaction;
        this.spawnPosition = new Vector3f(spawnPosition);
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public BlockDisplay getBlockDisplay() {
        return blockDisplay;
    }

    public Interaction getInteraction() {
        return interaction;
    }

    /**
     * @param dest receives the last simulated position, or the spawn position before the first tick
     * @return {@code dest}
     */
    public Vector3f position(Vector3f dest) {
        BodyState state = simulation.snapshot().get(uniqueId);
        return state == null ? dest.set(spawnPosition) : dest.set(state.position());
    }

    /**
     * @param dest receives the last simulated orientation, or identity before the first tick
     * @return {@code dest}
     */
    public Quaternionf rotation(Quaternionf dest) {
        BodyState state = simulation.snapshot().get(uniqueId);
        return state == null ? dest.identity() : dest.set(state.rotation());
    }

    /**
     * Queue an impulse, applied before the next simulation step.
     *
     * @param impulse          the impulse
     * @param relativePosition the application point, as an offset from the center of mass
     */
    public void applyImpulse(Vector3fc impulse, Vector3fc relativePosition) {
        simulation.applyImpulse(uniqueId, impulse, relativePosition);
    }
}
