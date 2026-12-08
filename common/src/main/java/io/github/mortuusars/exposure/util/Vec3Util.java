package io.github.mortuusars.exposure.util;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Vec3Util {
    public static List<Vec3> getProbeVectors(Vec3 direction, float offsetDegrees) {
        Vec3 upVector = new Vec3(0, 1, 0);

        Vec3 rightVector = direction.cross(upVector).normalize();
        if (Mth.equal(rightVector.length(), 0)) {
            // Handle edge case: looking straight up or down
            rightVector = new Vec3(1, 0, 0).cross(direction).normalize();
        }

        upVector = rightVector.cross(direction).normalize();

        float offsetRadians = (float) Math.toRadians(offsetDegrees);

        Vec3 topLeft = calculateOffsetDirection(direction, upVector, rightVector, offsetRadians, offsetRadians);
        Vec3 topRight = calculateOffsetDirection(direction, upVector, rightVector, -offsetRadians, offsetRadians);
        Vec3 bottomLeft = calculateOffsetDirection(direction, upVector, rightVector, offsetRadians, -offsetRadians);
        Vec3 bottomRight = calculateOffsetDirection(direction, upVector, rightVector, -offsetRadians, -offsetRadians);

        return Stream.of(direction, topLeft, topRight, bottomLeft, bottomRight).toList();
    }

    public static Vec3 calculateOffsetDirection(Vec3 forward, Vec3 up, Vec3 right, double horizontalOffset, double verticalOffset) {
        Vec3 horizontalRotated = rotateVector(forward, up, horizontalOffset);
        return rotateVector(horizontalRotated, right, verticalOffset).normalize();
    }

    public static Vec3 rotateVector(Vec3 vec, Vec3 axis, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double dot = vec.dot(axis);
        return vec.scale(cos)
                .add(axis.cross(vec).scale(sin))
                .add(axis.scale(dot * (1 - cos)));
    }

    public static List<Vec3> createCone(Vec3 direction, double maxAngle, double angleStep) {
        direction = direction.normalize();

        Vec3 reference = Math.abs(direction.y) < 0.999
              ? new Vec3(0, 1, 0)
              : new Vec3(1, 0, 0);

        Vec3 right = direction.cross(reference).normalize();
        Vec3 up = right.cross(direction).normalize();

        List<Vec3> result = new ArrayList<>();

        int angularSteps = (int) Math.ceil(maxAngle / angleStep);
        int rotationSteps = (int) Math.ceil(360.0 / angleStep);

        for (int i = 0; i <= angularSteps; i++) {
            double theta = Math.toRadians(Math.min(i * angleStep, maxAngle));

            for (int j = 0; j < rotationSteps; j++) {
                double phi = 2.0 * Math.PI * j / rotationSteps;

                Vec3 offset = right.scale(Math.cos(phi) * Math.sin(theta))
                      .add(up.scale(Math.sin(phi) * Math.sin(theta)));

                result.add(direction.scale(Math.cos(theta)).add(offset));
            }
        }

        return result;
    }

    public static boolean isInPeripheral(Entity viewer, Entity target, float maxDegrees) {
        Vec3 look = viewer.getLookAngle();
        Vec3 toTarget = target.position().subtract(viewer.getEyePosition()).normalize();
        return look.dot(toTarget) >= Math.cos(Math.toRadians(maxDegrees));
    }
}
