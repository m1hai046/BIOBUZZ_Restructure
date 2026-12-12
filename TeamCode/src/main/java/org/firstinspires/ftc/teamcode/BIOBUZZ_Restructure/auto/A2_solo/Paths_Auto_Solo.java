package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.auto.A2_solo;

import static com.pedropathing.ivy.groups.Groups.sequential;


import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.AutoCommands;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Paths_Auto_Solo {
    public static Pose startPose,
            collectgarden,
            shootgarden,
            shootgardenControl1,
            collectflowerStart,
            collectflower,
            shootflowerStart,
            shootflower,
            collectflower2p1,
            collectflower2p1Control1,
            collectflower2p2Start,
            collectflower2p2,
            shootflower2Start,
            shootflower2,
            shootflower2Control1,
            shootflower2Control2,
            park;

    public static void buildPoses() {
        PoseFactory poseFactory = PoseFactory.degrees();

        startPose = poseFactory.of(38, 8.5, 180);
        collectgarden = poseFactory.of(6.5, 8, 181);
        shootgarden = poseFactory.of(48, 120, -124.1597);
        shootgardenControl1 = poseFactory.of(29, 90, 0);
        collectflowerStart = poseFactory.of(48, 118, 90);
        collectflower = poseFactory.of(48, 130, 90);
        shootflowerStart = poseFactory.of(48, 128, 90);
        shootflower = poseFactory.of(52, 121, 90);
        collectflower2p1 = poseFactory.of(23, 46, 83.6598);
        collectflower2p1Control1 = poseFactory.of(28, 91, 0);
        collectflower2p2Start = poseFactory.of(23, 46, 180);
        collectflower2p2 = poseFactory.of(11, 47, 180);
        shootflower2Start = poseFactory.of(11, 47, 180);
        shootflower2 = poseFactory.of(54, 124, 180);
        shootflower2Control1 = poseFactory.of(33.3793, 43.937, 0);
        shootflower2Control2 = poseFactory.of(22, 115, 0);
        park = poseFactory.of(11, 118, 180);
    }

    ///-------------------------------------------
    ///------------------ PATHS ------------------
    ///-------------------------------------------

    public static Path collectgarden() {
        return Paths.line(startPose, collectgarden).linear(startPose, collectgarden).with(Constants.foresightConfig.maxPathSpeed.at(0.3));
    }

    public static Path shootgarden() {
        return Paths.curve(collectgarden, shootgardenControl1, shootgarden).reverseTangent().with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path collectflower() {
        return Paths.line(collectflowerStart, collectflower).linear(collectflowerStart, collectflower).with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path shootflower() {
        return Paths.line(shootflowerStart, shootflower).linear(shootflowerStart, shootflower).with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path collectflower2p1() {
        return Paths.curve(shootflower, collectflower2p1Control1, collectflower2p1).reverseTangent().with(Constants.foresightConfig.maxPathSpeed.at(0.85));
    }

    public static Path collectflower2p2() {
        return Paths.line(collectflower2p2Start, collectflower2p2).linear(collectflower2p2Start, collectflower2p2).with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path shootflower2() {
        return Paths.curve(shootflower2Start, shootflower2Control1, shootflower2Control2, shootflower2).linear(shootflower2Start, shootflower2).with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path park() {
        return Paths.line(shootflower2, park).tangent().with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    ///-------------------------------------------
    ///------------------ AUTO -------------------
    ///-------------------------------------------

    public static Command update() {
        return sequential(
                // preload shoot
                //AutoCommands.turretOffset(-3),
                AutoCommands.start(2000),
                AutoCommands.shoot(),
                //collect garden
                AutoCommands.collectWithFailsafe(collectgarden(), false, 3500, 3800),
                AutoCommands.shooterOffset(20),
                AutoCommands.turretOffset(-7),
                AutoCommands.goTo(shootgarden()),
                //AutoCommands.turretOffset(-10),
                //shoot garden
                AutoCommands.shooterOffset(+12),
                AutoCommands.shoot(),
                //collect flower
                AutoCommands.collectWithFailsafe(collectflower(), true, 3000, 3200),
                AutoCommands.goTo(shootflower()),
                AutoCommands.turretOffset(-10),
                //shoot flower
                AutoCommands.shoot(),
                //collect flower2
                ///de adaugat si testat reverse
                ///AutoCommands.setState(RobotMethods.RobotStates.REVERSE),
                AutoCommands.goTo(collectflower2p1()),
                AutoCommands.collectWithFailsafe(collectflower2p2(), true, 3500, 3800),
                AutoCommands.rampaUp(),///de pus sa nu se ridice rampa instant
                AutoCommands.turretOffset(-13),
                AutoCommands.goTo(shootflower2()),
                //shoot flower2
                AutoCommands.shoot(),
                //park
                AutoCommands.goTo(park())
        );
    }
}
