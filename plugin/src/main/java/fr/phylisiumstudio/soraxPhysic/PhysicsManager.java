package fr.phylisiumstudio.soraxPhysic;

import fr.phylisiumstudio.physics.api.PhysicsEngine;
import fr.phylisiumstudio.soraxPhysic.models.RigidBlock;
import fr.phylisiumstudio.soraxPhysic.physics.WorldManager;
import fr.phylisiumstudio.soraxPhysic.physics.WorldPhysics;
import fr.phylisiumstudio.soraxPhysic.simulation.WorldSimulation;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;

import java.util.List;
import java.util.UUID;

public class PhysicsManager {
    private final PhysicsEngine engine;
    private final WorldManager worldManager;

    /**
     * Create a new physics manager
     * @param engine the physics engine used for every world
     */
    public PhysicsManager(PhysicsEngine engine) {
        this.engine = engine;
        this.worldManager = new WorldManager();
    }

    /**
     * Start simulating a world
     * @param world The Bukkit world
     * @return the world physics
     */
    public WorldPhysics createWorld(World world) {
        WorldPhysics worldPhysics = new WorldPhysics(world, new WorldSimulation(world.getUID(), engine.createWorld()));
        worldManager.registerWorld(worldPhysics);
        return worldPhysics;
    }

    /**
     * Stop simulating a world. Unknown worlds are ignored.
     * @param worldId The world id
     */
    public void unregisterWorld(UUID worldId) {
        worldManager.unregisterWorld(worldId);
    }

    /**
     * Create a box
     * @param location The location of the box
     * @param data The block data
     * @param mass The mass of the box
     * @param xScale The x scale of the box
     * @param yScale The y scale of the box
     * @param zScale The z scale of the box
     * @return The rigid block
     */
    public RigidBlock createBox(Location location, BlockData data, float mass, float xScale, float yScale, float zScale) {
        return requireWorld(location).createBox(location, data, mass, xScale, yScale, zScale);
    }

    /**
     * Create a sphere
     * @param location The location of the sphere
     * @param data The block data
     * @param mass The mass of the sphere
     * @param radius The radius of the sphere
     */
    public void createSphere(Location location, BlockData data, float mass, float radius) {
        requireWorld(location).createSphere(location, data, radius, mass);
    }

    private WorldPhysics requireWorld(Location location) {
        WorldPhysics world = getWorldPhysics(location.getWorld().getUID());
        if (world == null) {
            throw new IllegalArgumentException("The world is not managed by the physics engine");
        }
        return world;
    }

    /**
     * @param uniqueId The unique id of the world
     * @return The world physics or null if not found
     */
    public WorldPhysics getWorldPhysics(UUID uniqueId) {
        return worldManager.getWorld(uniqueId);
    }

    /**
     * Clear all the physics objects
     */
    public void clear() {
        worldManager.getWorlds().forEach(WorldPhysics::clear);
    }

    /**
     * Stop the physics threads and release the engine
     */
    public void stop() {
        worldManager.shutdown();
        engine.close();
    }

    /**
     * Pause the physics simulation for all worlds
     */
    public void pauseAllWorlds() {
        worldManager.getWorlds().forEach(world -> world.setFreeze(true));
    }

    /**
     * Resume the physics simulation for all worlds
     */
    public void resumeAllWorlds() {
        worldManager.getWorlds().forEach(world -> world.setFreeze(false));
    }

    /**
     * @return The worlds being simulated
     */
    public List<WorldPhysics> getAllWorlds() {
        return worldManager.getWorlds();
    }

    /**
     * @param worldId The unique id of the world
     * @return True if the world is being simulated
     */
    public boolean isWorldSimulated(UUID worldId) {
        return worldManager.isWorldRegistered(worldId);
    }
}
