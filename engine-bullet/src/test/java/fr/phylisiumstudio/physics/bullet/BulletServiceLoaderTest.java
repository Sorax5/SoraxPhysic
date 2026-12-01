package fr.phylisiumstudio.physics.bullet;

import fr.phylisiumstudio.physics.api.PhysicsEngine;
import org.junit.jupiter.api.Test;

import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BulletServiceLoaderTest {

    @Test
    void findsBulletEngine() {
        boolean found = ServiceLoader.load(PhysicsEngine.class).stream()
                .anyMatch(provider -> provider.get().id().equals("bullet"));
        assertTrue(found, "ServiceLoader should find the bullet engine");
    }
}
