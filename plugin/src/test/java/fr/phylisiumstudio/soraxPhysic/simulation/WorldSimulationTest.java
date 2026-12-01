package fr.phylisiumstudio.soraxPhysic.simulation;

import fr.phylisiumstudio.physics.api.BodyDefinition;
import fr.phylisiumstudio.physics.api.PhysicsBody;
import fr.phylisiumstudio.physics.api.PhysicsEngine;
import fr.phylisiumstudio.physics.api.PhysicsWorld;
import fr.phylisiumstudio.physics.api.Shape;
import fr.phylisiumstudio.physics.bullet.BulletPhysicsEngine;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldSimulationTest {

    private PhysicsEngine engine;
    private WorldSimulation simulation;

    @BeforeEach
    void setUp() {
        engine = new BulletPhysicsEngine();
        simulation = new WorldSimulation(UUID.randomUUID(), engine.createWorld());
    }

    @AfterEach
    void tearDown() {
        simulation.close();
        engine.close();
    }

    @Test
    void addedBodyAppearsInSnapshotAfterTick() {
        UUID id = simulation.add(boxAt(10));

        assertFalse(simulation.snapshot().containsKey(id));
        simulation.tick();
        assertTrue(simulation.snapshot().containsKey(id));
    }

    @Test
    void activeWorldMovesDynamicBody() {
        simulation.setActive(true);
        UUID id = simulation.add(boxAt(10));

        ticks(20);

        assertTrue(y(id) < 10, "body should fall, y=" + y(id));
    }

    @Test
    void inactiveWorldDoesNotStep() {
        UUID id = simulation.add(boxAt(10));

        ticks(20);

        assertEquals(10f, y(id));
    }

    @Test
    void frozenWorldStillAddsBodies() {
        simulation.setActive(true);
        simulation.setFrozen(true);
        UUID id = simulation.add(boxAt(10));

        simulation.tick();

        assertTrue(simulation.snapshot().containsKey(id));
        assertEquals(10f, y(id));
    }

    @Test
    void impulseBeforeFirstTickIsAppliedAfterAdd() {
        UUID id = simulation.add(boxAt(10));
        simulation.applyImpulse(id, new Vector3f(10, 0, 0), new Vector3f());
        simulation.setActive(true);

        simulation.tick();

        assertTrue(simulation.snapshot().get(id).position().x() > 0);
    }

    @Test
    void commandsOnRemovedBodyAreIgnored() {
        UUID id = simulation.add(boxAt(10));
        simulation.tick();
        simulation.remove(id);
        simulation.applyImpulse(id, new Vector3f(10, 0, 0), new Vector3f());

        assertDoesNotThrow(simulation::tick);
        assertFalse(simulation.snapshot().containsKey(id));
    }

    @Test
    void tickAfterCloseIsNoOp() {
        simulation.add(boxAt(10));
        simulation.close();

        assertDoesNotThrow(simulation::tick);
        assertDoesNotThrow(simulation::close);
    }

    @Test
    void failingCommandDoesNotBlockTheNextOnes() {
        WorldSimulation failing = new WorldSimulation(UUID.randomUUID(), new FailOnHeavyBodyWorld(engine.createWorld()));
        failing.add(new BodyDefinition(new Shape.Box(new Vector3f(0.5f)), 2, new Vector3f(), new Quaternionf(), 0, 0.5f));
        UUID good = failing.add(boxAt(10));

        assertDoesNotThrow(failing::tick);
        assertTrue(failing.snapshot().containsKey(good));
        failing.close();
    }

    /** Delegates to a real world but refuses bodies of mass 2. */
    private record FailOnHeavyBodyWorld(PhysicsWorld delegate) implements PhysicsWorld {
        @Override
        public PhysicsBody addBody(BodyDefinition definition) {
            if (definition.mass() == 2) {
                throw new IllegalStateException("refused");
            }
            return delegate.addBody(definition);
        }

        @Override
        public void removeBody(PhysicsBody body) {
            delegate.removeBody(body);
        }

        @Override
        public void step(float deltaSeconds, int maxSubSteps) {
            delegate.step(deltaSeconds, maxSubSteps);
        }

        @Override
        public void close() {
            delegate.close();
        }
    }

    private void ticks(int count) {
        for (int i = 0; i < count; i++) {
            simulation.tick();
        }
    }

    private float y(UUID id) {
        return simulation.snapshot().get(id).position().y();
    }

    private static BodyDefinition boxAt(float y) {
        return new BodyDefinition(new Shape.Box(new Vector3f(0.5f)), 1, new Vector3f(0, y, 0), new Quaternionf(), 0, 0.5f);
    }
}
