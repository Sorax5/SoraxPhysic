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
        Instant start = Instant.now();
        for (WorldSimulation simulation : simulations) {
            try {
                simulation.tick();
            } catch (Throwable e) {
                logger.error("Error in world {} on physics thread #{}", simulation.worldId(), id, e);
            }
        }
        Duration duration = Duration.between(start, Instant.now());
        if (duration.toMillis() > 100) {
            logger.warn("PhysicsTask #{} is running slow: {}ms", id, duration.toMillis());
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
