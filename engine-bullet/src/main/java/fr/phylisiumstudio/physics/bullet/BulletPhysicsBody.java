package fr.phylisiumstudio.physics.bullet;

import com.bulletphysics.dynamics.RigidBody;
import com.bulletphysics.linearmath.Transform;
import fr.phylisiumstudio.physics.api.PhysicsBody;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import javax.vecmath.Quat4f;

final class BulletPhysicsBody implements PhysicsBody {

    private final RigidBody rigidBody;
    private final Transform transform = new Transform();
    private final Quat4f quaternion = new Quat4f();

    BulletPhysicsBody(RigidBody rigidBody) {
        this.rigidBody = rigidBody;
    }

    RigidBody rigidBody() {
        return rigidBody;
    }

    @Override
    public Vector3f position(Vector3f dest) {
        rigidBody.getWorldTransform(transform);
        return dest.set(transform.origin.x, transform.origin.y, transform.origin.z);
    }

    @Override
    public Quaternionf rotation(Quaternionf dest) {
        rigidBody.getWorldTransform(transform);
        transform.getRotation(quaternion);
        return dest.set(quaternion.x, quaternion.y, quaternion.z, quaternion.w);
    }

    @Override
    public void applyImpulse(Vector3fc impulse, Vector3fc relativePosition) {
        if (!rigidBody.isActive()) {
            rigidBody.activate();
        }
        rigidBody.applyImpulse(new javax.vecmath.Vector3f(impulse.x(), impulse.y(), impulse.z()),
                new javax.vecmath.Vector3f(relativePosition.x(), relativePosition.y(), relativePosition.z()));
        rigidBody.updateInertiaTensor();
    }

    @Override
    public boolean isStatic() {
        return rigidBody.isStaticObject();
    }
}
