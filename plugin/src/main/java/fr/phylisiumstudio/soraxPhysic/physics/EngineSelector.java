package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.PhysicsEngine;

import java.util.ArrayList;
import java.util.List;

/**
 * Picks the physics engine named in the configuration among the available implementations.
 */
public final class EngineSelector {

    private EngineSelector() {
    }

    /**
     * @param id        the configured engine id
     * @param available the engines found on the classpath
     * @return the engine whose id matches
     * @throws IllegalArgumentException if no engine has this id
     */
    public static PhysicsEngine select(String id, Iterable<PhysicsEngine> available) {
        List<String> ids = new ArrayList<>();
        for (PhysicsEngine engine : available) {
            if (engine.id().equals(id)) {
                return engine;
            }
            ids.add(engine.id());
        }
        throw new IllegalArgumentException("Unknown physics engine '" + id + "'. Available: " + String.join(", ", ids));
    }
}
