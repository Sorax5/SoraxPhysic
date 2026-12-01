package fr.phylisiumstudio.soraxPhysic.simulation;

import fr.phylisiumstudio.physics.api.BodyDefinition;
import fr.phylisiumstudio.physics.api.PhysicsBody;
import fr.phylisiumstudio.physics.api.PhysicsWorld;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Owns a {@link PhysicsWorld} and confines it to the physics thread.
 * <p>
 * Any thread may queue commands ({@link #add}, {@link #remove}, {@link #applyImpulse}, {@link #clear})
 * and read the last published {@link #snapshot()}. Only the physics thread calls {@link #tick()},
 * which applies queued commands in order, steps the world and publishes a new snapshot.
 */
public final class WorldSimulation implements AutoCloseable {

    private final UUID worldId;
    private final PhysicsWorld world;
    private final Map<UUID, PhysicsBody> bodies = new HashMap<>();
    private final Queue<Runnable> commands = new ConcurrentLinkedQueue<>();
    private final Lock lock = new ReentrantLock();
    private final Logger logger = LoggerFactory.getLogger(WorldSimulation.class);

    private volatile Map<UUID, BodyState> snapshot = Map.of();
    private volatile boolean frozen;
    private volatile boolean active;
    private volatile float timespan = 1.0f / 20.0f;
    private volatile int maxSubSteps = 30;
    private boolean closed;

    public WorldSimulation(UUID worldId, PhysicsWorld world) {
        this.worldId = worldId;
        this.world = world;
    }

    public UUID worldId() {
        return worldId;
    }

    /**
     * Queue the creation of a body.
     *
     * @return the id of the future body, usable right away with the other commands
     */
    public UUID add(BodyDefinition definition) {
        UUID id = UUID.randomUUID();
        commands.add(() -> bodies.put(id, world.addBody(definition)));
        return id;
    }

    public void remove(UUID bodyId) {
        commands.add(() -> {
            PhysicsBody body = bodies.remove(bodyId);
            if (body != null) {
                world.removeBody(body);
            }
        });
    }

    public void applyImpulse(UUID bodyId, Vector3fc impulse, Vector3fc relativePosition) {
        Vector3f impulseCopy = new Vector3f(impulse);
        Vector3f relativeCopy = new Vector3f(relativePosition);
        commands.add(() -> {
            PhysicsBody body = bodies.get(bodyId);
            if (body != null) {
                body.applyImpulse(impulseCopy, relativeCopy);
            }
        });
    }

    /**
     * Queue the removal of every body, static ones included.
     */
    public void clear() {
        commands.add(() -> {
            bodies.values().forEach(world::removeBody);
            bodies.clear();
        });
    }

    /**
     * @return the last published state of every dynamic body
     */
    public Map<UUID, BodyState> snapshot() {
        return snapshot;
    }

    /**
     * Physics thread only: apply queued commands, step if active and not frozen, publish a snapshot.
     */
    public void tick() {
        lock.lock();
        try {
            if (closed) {
                return;
            }
            Runnable command;
            while ((command = commands.poll()) != null) {
                try {
                    command.run();
                } catch (RuntimeException e) {
                    logger.error("Physics command failed in world {}", worldId, e);
                }
            }
            if (active && !frozen) {
                world.step(timespan, maxSubSteps);
            }
            publishSnapshot();
        } finally {
            lock.unlock();
        }
    }

    private void publishSnapshot() {
        Map<UUID, BodyState> states = new HashMap<>();
        bodies.forEach((id, body) -> {
            if (!body.isStatic()) {
                states.put(id, new BodyState(body.position(new Vector3f()), body.rotation(new Quaternionf())));
            }
        });
        snapshot = Map.copyOf(states);
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    /**
     * @param active whether the world should step; written by the main thread (players present)
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    public float getTimespan() {
        return timespan;
    }

    public void setTimespan(float timespan) {
        this.timespan = timespan;
    }

    public int getMaxSubSteps() {
        return maxSubSteps;
    }

    public void setMaxSubSteps(int maxSubSteps) {
        this.maxSubSteps = maxSubSteps;
    }

    /**
     * Release the world. Idempotent; later ticks do nothing.
     */
    @Override
    public void close() {
        lock.lock();
        try {
            if (closed) {
                return;
            }
            closed = true;
            commands.clear();
            bodies.clear();
            world.close();
            snapshot = Map.of();
        } finally {
            lock.unlock();
        }
    }
}
