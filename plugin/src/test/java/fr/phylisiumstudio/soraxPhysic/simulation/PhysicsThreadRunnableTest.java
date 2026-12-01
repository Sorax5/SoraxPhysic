package fr.phylisiumstudio.soraxPhysic.simulation;

import fr.phylisiumstudio.physics.api.BodyDefinition;
import fr.phylisiumstudio.physics.api.PhysicsBody;
import fr.phylisiumstudio.physics.api.PhysicsWorld;
import fr.phylisiumstudio.physics.api.Shape;
import fr.phylisiumstudio.physics.bullet.BulletPhysicsEngine;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhysicsThreadRunnableTest {

    /** A world whose step fails like a broken native engine would. */
    private static final class ExplodingWorld implements PhysicsWorld {
        @Override
        public PhysicsBody addBody(BodyDefinition definition) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void removeBody(PhysicsBody body) {
        }

        @Override
        public void step(float deltaSeconds, int maxSubSteps) {
            throw new AssertionError("engine failure");
        }

        @Override
        public void close() {
        }
    }

    @Test
    void errorInOneWorldDoesNotStopTheOthers() {
        WorldSimulation broken = new WorldSimulation(UUID.randomUUID(), new ExplodingWorld());
        broken.setActive(true);
        WorldSimulation healthy = new WorldSimulation(UUID.randomUUID(), new BulletPhysicsEngine().createWorld());
        UUID body = healthy.add(new BodyDefinition(new Shape.Box(new Vector3f(0.5f)), 1, new Vector3f(), new Quaternionf(), 0, 0.5f));

        PhysicsThreadRunnable runnable = new PhysicsThreadRunnable();
        runnable.addWorld(broken);
        runnable.addWorld(healthy);

        assertDoesNotThrow(runnable::run);
        assertTrue(healthy.snapshot().containsKey(body), "healthy world should still be ticked");
    }
}
