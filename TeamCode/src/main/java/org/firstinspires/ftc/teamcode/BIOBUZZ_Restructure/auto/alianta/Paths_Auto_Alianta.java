package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.auto.alianta;

import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.AutoCommands;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.RobotMethods;

public class Paths_Auto_Alianta {
    public static Pose startPose,
            collectgarden,
            shootgarden,
            shootgardenControl1,
            collectflowerStart,
            collectflower,
            shootflower,
            shootflowerControl1,
            collectflower2p1,
            collectflower2p2Start,
            collectflower2p2,
            shootflower2Start,
            shootflower2,
            park,
            parkControl1;

    /// poze luate din BiobuzzSeason/Auto/Alianta/Paths_Auto_Alianta (varianta RED)
    public static void buildPoses() {
        PoseFactory poseFactory = PoseFactory.degrees();

        startPose = poseFactory.of(38, 8.5, 180);
        collectgarden = poseFactory.of(6.5, 8, 181);
        shootgarden = poseFactory.of(48, 120, 55.8403);
        shootgardenControl1 = poseFactory.of(29, 90, 0);
        collectflowerStart = poseFactory.of(48, 118, 90);
        collectflower = poseFactory.of(48, 130, 90);
        shootflower = poseFactory.of(60, 16.2488, 86.2317);
        shootflowerControl1 = poseFactory.of(65.6875, 102.6006, 0);
        collectflower2p1 = poseFactory.of(23, 46, 141.1977);
        collectflower2p2Start = poseFactory.of(23, 46, 180);
        collectflower2p2 = poseFactory.of(11.5, 47, 180);
        shootflower2Start = poseFactory.of(13.5, 47, 180);
        shootflower2 = poseFactory.of(49.7554, 17.3145, 120);
        park = poseFactory.of(10.4861, 94.1629, 99.1834);
        parkControl1 = poseFactory.of(17.1881, 52.7074, 0);
    }

    ///-------------------------------------------
    ///------------------ PATHS ------------------
    ///-------------------------------------------

    public static Path collectgarden() {
        return Paths.line(startPose, collectgarden).linear(startPose, collectgarden);
    }

    public static Path shootgarden() {
        return Paths.curve(collectgarden, shootgardenControl1, shootgarden).tangent();
    }

    public static Path collectflower() {
        return Paths.line(collectflowerStart, collectflower).linear(collectflowerStart, collectflower);
    }

    public static Path shootflower() {
        return Paths.curve(collectflower, shootflowerControl1, shootflower).reverseTangent();
    }

    public static Path collectflower2p1() {
        return Paths.line(shootflower, collectflower2p1).tangent();
    }

    public static Path collectflower2p2() {
        return Paths.line(collectflower2p2Start, collectflower2p2).linear(collectflower2p2Start, collectflower2p2);
    }

    public static Path shootflower2() {
        return Paths.line(shootflower2Start, shootflower2).linear(shootflower2Start, shootflower2);
    }

    public static Path park() {
        return Paths.curve(shootflower2, parkControl1, park).tangent();
    }

    ///-------------------------------------------
    ///------------------ AUTO -------------------
    ///-------------------------------------------

    public static Command update() {
        return sequential(
                // preload shoot
                AutoCommands.turretOffset(-3),
                AutoCommands.start(2000),
                AutoCommands.shoot(),
                // collect garden
                AutoCommands.collectWithFailsafe(collectgarden(), false, 3200, 3200),
                AutoCommands.turretOffset(-5),
                AutoCommands.shooterOffset(-20),
                AutoCommands.goTo(shootgarden()),
                AutoCommands.turretOffset(-12),
                // shoot garden
                AutoCommands.shoot(),
                ///de testat asta cu rampa down si poate pus un wait dupa
                AutoCommands.rampaDown(),
                // collect flower
                AutoCommands.collectWithFailsafe(collectflower(), true, 2600, 2800),
                AutoCommands.shooterOffset(20),
                AutoCommands.goTo(shootflower()),
                // shoot flower
                AutoCommands.shoot(),
                // collect flower2: p1 cu reverse + rampa jos, p2 cu intake
                AutoCommands.setState(RobotMethods.RobotStates.REVERSE),
                AutoCommands.rampaDown(),
                AutoCommands.goTo(collectflower2p1()),
                AutoCommands.collectWithFailsafe(collectflower2p2(), true, 3500, 3700),
                AutoCommands.goTo(shootflower2()),
                // shoot flower2
                AutoCommands.shoot(),
                // park
                AutoCommands.rampaUp(),
                AutoCommands.setState(RobotMethods.RobotStates.DEFAULT),
                AutoCommands.goTo(park())
        );
    }
}
