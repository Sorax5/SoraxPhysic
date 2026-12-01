package fr.phylisiumstudio.physics.bullet;

import fr.phylisiumstudio.physics.api.PhysicsEngine;
import fr.phylisiumstudio.physics.api.PhysicsEngineContractTest;

class BulletEngineContractTest extends PhysicsEngineContractTest {

    @Override
    protected PhysicsEngine engine() {
        return new BulletPhysicsEngine();
    }
}
