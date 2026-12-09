package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Configurable
public class GoalPose {
    public static double midLine = 70.7;
    public static Pose infGoal = new Pose(60, 52);
    public static Pose supGoal = new Pose(61, 97);
    public static double goalDepth = 12.04, aimGain = 1.0, maxAimShift = 8.0;
    public static double underHiveTop = 101, underHiveBottom = 48; ///sa nu traga de sub goal

    public static double hiveTop = 98, hiveBottom = 51; ///sa ramana turela cu fata spre goal

    public static Pose getGoal(double y) {
        return (y < midLine) ? infGoal : supGoal;
    }

    private static double aimY(double y) {
        //if (!isUnderHive(y))
            return y;
        //return (y < midLine) ? hiveBottom : hiveTop;
    }

//    public static Pose getGoal(double y) {
//        if (y < hiveBottom) {
//            return infGoal;
//        } else if (y >= hiveBottom && y < midLine) {
//            return supGoal;
//        } else if (y > midLine && y <= hiveTop) {
//            return infGoal;
//        }
//        else return supGoal;
//    }

    public static boolean isUnderHive(double y) {
        return y < underHiveTop && y > underHiveBottom;
    }

    public static double getDistanceFromGoal(double x, double y, double heading, double offset) {
        Pose goalPose = GoalPose.getGoal(y);
        double shooterWorldX = x + (offset * Math.cos(heading));
        double shooterWorldY = aimY(y) + (offset * Math.sin(heading));
        double aimX = goalPose.x() + getAimShift(shooterWorldX, shooterWorldY, goalPose);
        double aimY = goalPose.y();
        ///luam distanta de la goal
         return Math.hypot(aimX - shooterWorldX, aimY - shooterWorldY);
    }

    public static double getAngleFromGoalDeg( double x, double y, double heading, double offset){
        Pose goalPose = GoalPose.getGoal(y);
        double target_angle;
        double shooterWorldX = x + (offset * Math.cos(heading));
        double shooterWorldY = aimY(y) + (offset * Math.sin(heading));
        double aimX = goalPose.x() + getAimShift(shooterWorldX, shooterWorldY, goalPose);
        double aimY = goalPose.y();
        target_angle = Math.atan2(aimY - shooterWorldY, aimX - shooterWorldX);
        target_angle = AngleUnit.normalizeRadians(target_angle);
        heading = AngleUnit.normalizeRadians(heading);

        return Math.toDegrees(AngleUnit.normalizeRadians(target_angle - heading));
    }

    public static double getAimShift(double shooterX, double shooterY, Pose goal) {
        double lateral = shooterX - goal.x();
        double forward = Math.max(Math.abs(shooterY - goal.y()), 1.0);
        return Range.clip(aimGain * (goalDepth / 2.0) * lateral / forward, -maxAimShift, maxAimShift);
    }
}
