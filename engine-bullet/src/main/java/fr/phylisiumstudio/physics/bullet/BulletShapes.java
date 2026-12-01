package fr.phylisiumstudio.physics.bullet;

import com.bulletphysics.collision.shapes.BoxShape;
import com.bulletphysics.collision.shapes.CollisionShape;
import com.bulletphysics.collision.shapes.CompoundShape;
import com.bulletphysics.collision.shapes.SphereShape;
import com.bulletphysics.linearmath.Transform;
import fr.phylisiumstudio.physics.api.Shape;

import javax.vecmath.Vector3f;

final class BulletShapes {

    private BulletShapes() {
    }

    static CollisionShape toBullet(Shape shape) {
        return switch (shape) {
            case Shape.Box box -> new BoxShape(new Vector3f(box.halfExtents().x(), box.halfExtents().y(), box.halfExtents().z()));
            case Shape.Sphere sphere -> new SphereShape(sphere.radius());
            case Shape.Compound compound -> {
                CompoundShape result = new CompoundShape();
                for (Shape.Compound.Child child : compound.children()) {
                    Transform offset = new Transform();
                    offset.setIdentity();
                    offset.origin.set(child.offset().x(), child.offset().y(), child.offset().z());
                    result.addChildShape(offset, toBullet(child.shape()));
                }
                yield result;
            }
        };
    }
}
