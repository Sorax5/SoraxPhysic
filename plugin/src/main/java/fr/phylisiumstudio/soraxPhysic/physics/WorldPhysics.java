package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.BodyDefinition;
import fr.phylisiumstudio.physics.api.Shape;
import fr.phylisiumstudio.soraxPhysic.models.RigidBlock;
import fr.phylisiumstudio.soraxPhysic.simulation.WorldSimulation;
import org.bukkit.Chunk;
import org.bukkit.ChunkSnapshot;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Interaction;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Physics of one Bukkit world: spawns the display entities and drives a {@link WorldSimulation}.
 * Main thread only.
 */
public class WorldPhysics {

    private static final float RESTITUTION = 0.0f;
    private static final float FRICTION = 0.5f;

    private final World world;
    private final WorldSimulation simulation;
    private final List<RigidBlock> blocks = new CopyOnWriteArrayList<>();

    public WorldPhysics(World world, WorldSimulation simulation) {
        this.world = world;
        this.simulation = simulation;
    }

    public UUID getUniqueId() {
        return world.getUID();
    }

    public String getWorldName() {
        return world.getName();
    }

    public World getWorld() {
        return world;
    }

    public WorldSimulation getSimulation() {
        return simulation;
    }

    /**
     * @return an unmodifiable view of the blocks
     */
    public List<RigidBlock> getBlocks() {
        return Collections.unmodifiableList(blocks);
    }

    @Nullable
    public RigidBlock getBlock(UUID id) {
        return blocks.stream().filter(block -> block.getUniqueId().equals(id)).findFirst().orElse(null);
    }

    /**
     * Create a box
     *
     * @param location  the location (must be in the same world)
     * @param blockData the block data to display
     * @param mass      the mass
     * @param xScale    the x size
     * @param yScale    the y size
     * @param zScale    the z size
     * @return the box
     */
    public RigidBlock createBox(Location location, BlockData blockData, float mass, float xScale, float yScale, float zScale) {
        BlockDisplay display = spawnDisplay(location, blockData, xScale, yScale, zScale);
        Interaction interaction = world.spawn(location, Interaction.class, hitbox -> {
            hitbox.setInteractionHeight(xScale);
            hitbox.setInteractionWidth(zScale);
            hitbox.setResponsive(true);
        });
        return addBlock(location, new Shape.Box(new Vector3f(xScale / 2, yScale / 2, zScale / 2)), mass, display, interaction);
    }

    /**
     * Create a sphere
     *
     * @param location the location (must be in the same world)
     * @param data     the block data to display
     * @param radius   the radius
     * @param mass     the mass
     * @return the sphere
     */
    public RigidBlock createSphere(Location location, BlockData data, float radius, float mass) {
        float length = (float) (radius * Math.sqrt(2));
        BlockDisplay display = spawnDisplay(location, data, length, length, length);
        display.setInterpolationDuration(1);
        Interaction interaction = world.spawn(location, Interaction.class, hitbox -> {
            hitbox.setInteractionHeight(length);
            hitbox.setInteractionWidth(length);
            hitbox.setResponsive(true);
        });
        return addBlock(location, new Shape.Sphere(radius), mass, display, interaction);
    }

    private BlockDisplay spawnDisplay(Location location, BlockData blockData, float xScale, float yScale, float zScale) {
        return world.spawn(location, BlockDisplay.class, display -> {
            display.setBlock(blockData);
            display.setRotation(0, 0);
            display.setTeleportDuration(1);

            Transformation transformation = display.getTransformation();
            Vector3f translation = new Vector3f(-xScale / 2, -yScale / 2, -zScale / 2);
            Vector3f scale = new Vector3f(xScale, yScale, zScale);
            display.setTransformation(new Transformation(translation, transformation.getLeftRotation(), scale, transformation.getRightRotation()));
        });
    }

    private RigidBlock addBlock(Location location, Shape shape, float mass, BlockDisplay display, Interaction interaction) {
        Vector3f position = new Vector3f((float) location.getX(), (float) location.getY(), (float) location.getZ());
        UUID id = simulation.add(new BodyDefinition(shape, mass, position, new Quaternionf(), RESTITUTION, FRICTION));
        RigidBlock rigidBlock = new RigidBlock(id, simulation, display, interaction, position);
        blocks.add(rigidBlock);

        Chunk chunk = location.getChunk();
        convertRegion(chunk.getX() * 16, 0, chunk.getZ() * 16, chunk.getX() * 16 + 16, 256, chunk.getZ() * 16 + 16);
        return rigidBlock;
    }

    /**
     * Remove a block and its entities
     */
    public void removeBlock(RigidBlock block) {
        simulation.remove(block.getUniqueId());
        block.getBlockDisplay().remove();
        block.getInteraction().remove();
        blocks.remove(block);
    }

    /**
     * Remove every body, terrain included, and their entities
     */
    public void clear() {
        simulation.clear();
        for (RigidBlock block : blocks) {
            block.getBlockDisplay().remove();
            block.getInteraction().remove();
        }
        blocks.clear();
    }

    /**
     * Add the surface blocks of a region as a static body. Bounds may be given in any order; max is exclusive.
     */
    public void convertRegion(int x1, int y1, int z1, int x2, int y2, int z2) {
        int minX = Math.min(x1, x2), minY = Math.min(y1, y2), minZ = Math.min(z1, z2);
        int maxX = Math.max(x1, x2), maxY = Math.max(y1, y2), maxZ = Math.max(z1, z2);

        Map<Long, ChunkSnapshot> snapshots = new HashMap<>();
        for (int chunkX = minX >> 4; chunkX <= (maxX - 1) >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= (maxZ - 1) >> 4; chunkZ++) {
                snapshots.put(chunkKey(chunkX, chunkZ), world.getChunkAt(chunkX, chunkZ).getChunkSnapshot());
            }
        }

        int worldMinY = world.getMinHeight();
        int worldMaxY = world.getMaxHeight();
        TerrainConverter.AirTest air = (x, y, z) -> {
            ChunkSnapshot snapshot = snapshots.get(chunkKey(x >> 4, z >> 4));
            // outside of the captured chunks or of the world height: treated as air
            return snapshot == null || y < worldMinY || y >= worldMaxY || snapshot.getBlockType(x & 15, y, z & 15).isAir();
        };

        TerrainConverter.surfaceBoxes(minX, minY, minZ, maxX, maxY, maxZ, air).ifPresent(terrain ->
                simulation.add(new BodyDefinition(terrain, 0, new Vector3f(), new Quaternionf(), RESTITUTION, FRICTION)));
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    public float getTimespan() {
        return simulation.getTimespan();
    }

    public void setTimespan(float timespan) {
        simulation.setTimespan(timespan);
    }

    public int getMaxSubSteps() {
        return simulation.getMaxSubSteps();
    }

    public void setMaxSubSteps(int maxSubSteps) {
        simulation.setMaxSubSteps(maxSubSteps);
    }

    public boolean isFrozen() {
        return simulation.isFrozen();
    }

    public void setFreeze(boolean freeze) {
        simulation.setFrozen(freeze);
    }
}
