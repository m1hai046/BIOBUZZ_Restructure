package org.firstinspires.ftc.teamcode.methods;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Configurable
public class GoalPose {
    public static double midLine = 70.7;
    public static Pose infGoal = new Pose(57, 52);
    public static Pose supGoal = new Pose(59, 97);

    public static Pose getGoal(double y) {
        return (y < midLine) ? infGoal : supGoal;
    }

    public static double getDistanceFromGoal(double x, double y, double heading, double offset) {

        Pose goalPose = GoalPose.getGoal(y);
        double shooterWorldX = x + (offset * Math.cos(heading));
        double shooterWorldY = y + (offset * Math.sin(heading));
        ///luam distanta de la goal
         return Math.hypot(goalPose.x() - shooterWorldX, goalPose.y() - shooterWorldY);
    }

    public static double getAngleFromGoalDeg( double x, double y, double heading, double offset){
        Pose goalPose = GoalPose.getGoal(y);
        double target_angle, relative_angle;
        double shooterWorldX = x + (offset * Math.cos(heading));
        double shooterWorldY = y + (offset * Math.sin(heading));
        target_angle = Math.atan2(goalPose.y() - shooterWorldY, goalPose.x() - shooterWorldX);
        target_angle = AngleUnit.normalizeRadians(target_angle);
        heading = AngleUnit.normalizeRadians(heading);

        return relative_angle = Math.toDegrees(AngleUnit.normalizeRadians(target_angle - heading));
    }

    public static void hiveOffsetX(){}///offset hive cand nu trage din fata goal ului
    ///cred ca asta merge bagat direct in aia get goal
}
