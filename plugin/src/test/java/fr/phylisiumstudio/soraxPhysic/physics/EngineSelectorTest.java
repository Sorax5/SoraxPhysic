package fr.phylisiumstudio.soraxPhysic.physics;

import fr.phylisiumstudio.physics.api.PhysicsEngine;
import fr.phylisiumstudio.physics.api.PhysicsWorld;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngineSelectorTest {

    private static PhysicsEngine fakeEngine(String id) {
        return new PhysicsEngine() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public PhysicsWorld createWorld() {
                throw new UnsupportedOperationException();
            }

            @Override
            public void close() {
            }
        };
    }

    @Test
    void selectsById() {
        PhysicsEngine bullet = fakeEngine("bullet");

        assertSame(bullet, EngineSelector.select("bullet", List.of(fakeEngine("jolt"), bullet)));
    }

    @Test
    void unknownIdListsAvailable() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> EngineSelector.select("nope", List.of(fakeEngine("bullet"))));

        assertTrue(error.getMessage().contains("nope"), error.getMessage());
        assertTrue(error.getMessage().contains("bullet"), error.getMessage());
    }
}
