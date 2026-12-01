package fr.phylisiumstudio.physics.bullet;

import com.bulletphysics.collision.broadphase.DbvtBroadphase;
import com.bulletphysics.collision.dispatch.CollisionDispatcher;
import com.bulletphysics.collision.dispatch.DefaultCollisionConfiguration;
import com.bulletphysics.collision.shapes.CollisionShape;
import com.bulletphysics.dynamics.DiscreteDynamicsWorld;
import com.bulletphysics.dynamics.RigidBody;
import com.bulletphysics.dynamics.RigidBodyConstructionInfo;
import com.bulletphysics.dynamics.constraintsolver.SequentialImpulseConstraintSolver;
import com.bulletphysics.linearmath.Transform;
import fr.phylisiumstudio.physics.api.BodyDefinition;
import fr.phylisiumstudio.physics.api.PhysicsBody;
import fr.phylisiumstudio.physics.api.PhysicsWorld;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;
import java.util.HashSet;
import java.util.Set;

final class BulletPhysicsWorld implements PhysicsWorld {

    private static final float LEGACY_INERTIA_MASS = 3f;

    private final DiscreteDynamicsWorld world;
    private final Set<BulletPhysicsBody> bodies = new HashSet<>();

    BulletPhysicsWorld() {
        DefaultCollisionConfiguration configuration = new DefaultCollisionConfiguration();
        this.world = new DiscreteDynamicsWorld(new CollisionDispatcher(configuration), new DbvtBroadphase(),
                new SequentialImpulseConstraintSolver(), configuration);
    }

    @Override
    public PhysicsBody addBody(BodyDefinition definition) {
        CollisionShape shape = BulletShapes.toBullet(definition.shape());

        Vector3f inertia = new Vector3f();
        if (definition.mass() > 0) {
            shape.calculateLocalInertia(LEGACY_INERTIA_MASS, inertia);
        }

        RigidBodyConstructionInfo info = new RigidBodyConstructionInfo(definition.mass(), null, shape, inertia);
        info.restitution = definition.restitution();
        info.friction = definition.friction();
        RigidBody rigidBody = new RigidBody(info);

        Transform transform = new Transform();
        transform.setIdentity();
        transform.origin.set(definition.position().x(), definition.position().y(), definition.position().z());
        transform.setRotation(new Quat4f(definition.rotation().x(), definition.rotation().y(),
                definition.rotation().z(), definition.rotation().w()));
        rigidBody.setWorldTransform(transform);

        world.addRigidBody(rigidBody);
        BulletPhysicsBody body = new BulletPhysicsBody(rigidBody);
        bodies.add(body);
        return body;
    }

    @Override
    public void removeBody(PhysicsBody body) {
        if (body instanceof BulletPhysicsBody bulletBody && bodies.remove(bulletBody)) {
            world.removeRigidBody(bulletBody.rigidBody());
        }
    }

    @Override
    public void step(float deltaSeconds, int maxSubSteps) {
        world.stepSimulation(deltaSeconds, maxSubSteps);
    }

    @Override
    public void close() {
        for (BulletPhysicsBody body : bodies) {
            world.removeRigidBody(body.rigidBody());
        }
        bodies.clear();
    }
}
