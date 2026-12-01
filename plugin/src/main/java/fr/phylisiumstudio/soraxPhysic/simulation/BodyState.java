package fr.phylisiumstudio.soraxPhysic.simulation;

import org.joml.Quaternionfc;
import org.joml.Vector3fc;

/**
 * Immutable state of a body at the end of a simulation tick.
 *
 * @param position the position of the center of mass
 * @param rotation the orientation
 */
public record BodyState(Vector3fc position, Quaternionfc rotation) {
}
