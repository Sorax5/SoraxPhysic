package fr.phylisiumstudio.physics.api;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Behavior every {@link PhysicsEngine} implementation must honor.
 * Each engine module extends this class and provides its engine.
 */
public abstract class PhysicsEngineContractTest {

    private static final float DT = 1f / 20f;
    private static final int SUB_STEPS = 30;

    private PhysicsEngine engine;
    private PhysicsWorld world;

    protected abstract PhysicsEngine engine();

    @BeforeEach
    void createWorld() {
        engine = engine();
        world = engine.createWorld();
    }

    @AfterEach
    void closeWorld() {
        world.close();
        engine.close();
    }

    @Test
    void dynamicBoxRestsOnStaticBox() {
        world.addBody(staticBody(new Shape.Box(new Vector3f(5, 0.5f, 5)), new Vector3f(0, 0, 0)));
        PhysicsBody box = world.addBody(dynamicBody(new Shape.Box(new Vector3f(0.5f)), new Vector3f(0, 5, 0)));

        steps(100);

        float y = box.position(new Vector3f()).y;
        assertTrue(y >= 0.9f && y <= 1.1f, "box should rest on top of the ground, y=" + y);
    }

    @Test
    void sphereDoesNotFallThroughCompound() {
        List<Shape.Compound.Child> children = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                children.add(new Shape.Compound.Child(new Shape.Box(new Vector3f(0.5f)), new Vector3f(x + 0.5f, 0.5f, z + 0.5f)));
            }
        }
        world.addBody(staticBody(new Shape.Compound(children), new Vector3f()));
        PhysicsBody sphere = world.addBody(dynamicBody(new Shape.Sphere(0.5f), new Vector3f(0.5f, 4, 0.5f)));

        steps(100);

        float y = sphere.position(new Vector3f()).y;
        assertTrue(y > 1.3f, "sphere should rest on the compound, y=" + y);
    }

    @Test
    void impulseMovesBodyAlongImpulse() {
        PhysicsBody box = world.addBody(dynamicBody(new Shape.Box(new Vector3f(0.5f)), new Vector3f(0, 100, 0)));

        box.applyImpulse(new Vector3f(10, 0, 0), new Vector3f());
        steps(1);

        float x = box.position(new Vector3f()).x;
        assertTrue(x > 0, "body should move along +x, x=" + x);
    }

    @Test
    void removedBodyNoLongerCollides() {
        PhysicsBody ground = world.addBody(staticBody(new Shape.Box(new Vector3f(5, 0.5f, 5)), new Vector3f(0, 0, 0)));
        PhysicsBody box = world.addBody(dynamicBody(new Shape.Box(new Vector3f(0.5f)), new Vector3f(0, 5, 0)));

        world.removeBody(ground);
        steps(100);

        float y = box.position(new Vector3f()).y;
        assertTrue(y < 0, "box should fall through the removed ground, y=" + y);
    }

    @Test
    void stepOnEmptyWorldDoesNotThrow() {
        assertDoesNotThrow(() -> steps(10));
    }

    private void steps(int count) {
        for (int i = 0; i < count; i++) {
            world.step(DT, SUB_STEPS);
        }
    }

    private static BodyDefinition staticBody(Shape shape, Vector3f position) {
        return new BodyDefinition(shape, 0, position, new Quaternionf(), 0, 0.5f);
    }

    private static BodyDefinition dynamicBody(Shape shape, Vector3f position) {
        return new BodyDefinition(shape, 1, position, new Quaternionf(), 0, 0.5f);
    }
}
