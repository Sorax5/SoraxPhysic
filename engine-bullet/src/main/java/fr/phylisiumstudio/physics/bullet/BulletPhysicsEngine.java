package fr.phylisiumstudio.physics.bullet;

import fr.phylisiumstudio.physics.api.PhysicsEngine;
import fr.phylisiumstudio.physics.api.PhysicsWorld;

/**
 * Legacy physics engine backed by JBullet (pure Java).
 */
public final class BulletPhysicsEngine implements PhysicsEngine {

    @Override
    public String id() {
        return "bullet";
    }

    @Override
    public PhysicsWorld createWorld() {
        return new BulletPhysicsWorld();
    }

    @Override
    public void close() {
    }
}
