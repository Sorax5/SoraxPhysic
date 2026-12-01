package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.soraxPhysic.simulation.PhysicsThreadManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Manage the worlds and the threads simulating them
 */
public class WorldManager {
    private final ConcurrentMap<UUID, WorldPhysics> worlds = new ConcurrentHashMap<>();
    private final PhysicsThreadManager physicsThreadManager;
    private final Logger logger = LoggerFactory.getLogger(WorldManager.class);

    public WorldManager() {
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        logger.info("Available processors: {}", availableProcessors);
        this.physicsThreadManager = new PhysicsThreadManager(availableProcessors);
    }

    /**
     * Register a world and start simulating it
     * @param world The world to register
     */
    public void registerWorld(WorldPhysics world) {
        if (worlds.putIfAbsent(world.getUniqueId(), world) != null) {
            throw new IllegalArgumentException("The world is already registered");
        }
        physicsThreadManager.registerWorld(world.getSimulation());
    }

    /**
     * Stop simulating a world. Unknown worlds are ignored.
     * @param worldId The world id
     */
    public void unregisterWorld(UUID worldId) {
        WorldPhysics world = worlds.remove(worldId);
        if (world == null) {
            return;
        }
        physicsThreadManager.unregisterWorld(worldId);
        world.getSimulation().close();
    }

    /**
     * @return the world physics associated with the world, or null
     */
    public WorldPhysics getWorld(UUID worldId) {
        return worlds.get(worldId);
    }

    public boolean isWorldRegistered(UUID worldId) {
        return worlds.containsKey(worldId);
    }

    /**
     * @return a copy of the managed worlds
     */
    public List<WorldPhysics> getWorlds() {
        return List.copyOf(worlds.values());
    }

    /**
     * Stop the physics threads, then release every simulation
     */
    public void shutdown() {
        physicsThreadManager.shutdown();
        worlds.values().forEach(world -> world.getSimulation().close());
        worlds.clear();
    }
}
