package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

@Configurable
public class PoseStorage {

    public static Pose lastPose = new Pose(0,0,0);
    //public static Pose resetPose = new Pose(9, 9, Math.toRadians(90));
    public static Pose resetPose = new Pose(41, 64, Math.toRadians(180));
}
