package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.soraxPhysic.PhysicsManager;
import fr.phylisiumstudio.soraxPhysic.models.RigidBlock;
import fr.phylisiumstudio.soraxPhysic.simulation.BodyState;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Interaction;
import org.bukkit.util.Transformation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Main thread, every tick: tells each simulation whether players are present
 * and moves the display entities to the last published body states.
 */
public class DisplaySyncTask implements Runnable {

    private final PhysicsManager physicsManager;
    private final Map<UUID, BodyState> lastApplied = new HashMap<>();

    public DisplaySyncTask(PhysicsManager physicsManager) {
        this.physicsManager = physicsManager;
    }

    @Override
    public void run() {
        Set<UUID> live = new HashSet<>();
        for (WorldPhysics world : physicsManager.getAllWorlds()) {
            world.getSimulation().setActive(!world.getWorld().getPlayers().isEmpty());
            Map<UUID, BodyState> snapshot = world.getSimulation().snapshot();
            for (RigidBlock block : world.getBlocks()) {
                live.add(block.getUniqueId());
                BodyState state = snapshot.get(block.getUniqueId());
                BodyState previous = lastApplied.get(block.getUniqueId());
                if (state == null || state.equals(previous) || !block.getBlockDisplay().isValid()) {
                    continue;
                }
                apply(block, state);
                lastApplied.put(block.getUniqueId(), state);
            }
        }
        lastApplied.keySet().retainAll(live);
    }

    private static void apply(RigidBlock block, BodyState state) {
        BlockDisplay blockDisplay = block.getBlockDisplay();
        Interaction interaction = block.getInteraction();
        Quaternionf rotation = new Quaternionf(state.rotation());

        Location displayLocation = blockDisplay.getLocation();
        Transformation displayTransformation = blockDisplay.getTransformation();
        blockDisplay.setTransformation(rotated(rotation, displayTransformation));

        displayLocation.setX(state.position().x());
        displayLocation.setY(state.position().y());
        displayLocation.setZ(state.position().z());
        blockDisplay.teleport(displayLocation);

        displayLocation.setY(state.position().y() - (displayTransformation.getScale().y / 2));
        interaction.teleport(displayLocation);
    }

    private static Transformation rotated(Quaternionf rotation, Transformation displayTransformation) {
        Vector3f scale = displayTransformation.getScale();
        Vector3f centreOffset = new Vector3f(-scale.x / 2, -scale.y / 2, -scale.z / 2);
        Vector3f rotatedOffset = new Matrix4f().rotation(rotation).transformPosition(centreOffset, new Vector3f());
        return new Transformation(rotatedOffset, displayTransformation.getLeftRotation(), scale, rotation);
    }
}
