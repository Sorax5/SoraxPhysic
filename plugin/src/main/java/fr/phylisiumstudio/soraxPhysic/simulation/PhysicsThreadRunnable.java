package fr.phylisiumstudio.soraxPhysic.simulation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Ticks the simulations assigned to one physics thread.
 */
public class PhysicsThreadRunnable implements Runnable {
    private final UUID id = UUID.randomUUID();
    private final List<WorldSimulation> simulations = new CopyOnWriteArrayList<>();
    private final Logger logger = LoggerFactory.getLogger(PhysicsThreadRunnable.class);

    @Override
    public void run() {
        try {
            Instant start = Instant.now();
            for (WorldSimulation simulation : simulations) {
                simulation.tick();
            }
            Duration duration = Duration.between(start, Instant.now());
            if (duration.toMillis() > 100) {
                logger.warn("PhysicsTask #{} is running slow: {}ms", id, duration.toMillis());
            }
        } catch (Exception e) {
            logger.error("Error in world physics thread #{}", id, e);
        }
    }

    public void addWorld(WorldSimulation simulation) {
        simulations.add(simulation);
    }

    public void removeWorld(WorldSimulation simulation) {
        simulations.remove(simulation);
    }

    public int getWorldsSize() {
        return simulations.size();
    }

    public WorldSimulation getWorld(UUID worldId) {
        return simulations.stream()
                .filter(simulation -> simulation.worldId().equals(worldId))
                .findFirst()
                .orElse(null);
    }
}
