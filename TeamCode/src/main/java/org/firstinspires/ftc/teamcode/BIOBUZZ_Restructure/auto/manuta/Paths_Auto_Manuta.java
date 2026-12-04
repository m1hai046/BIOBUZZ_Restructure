package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.auto.manuta;

import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.AutoCommands;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.RobotMethods;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Paths_Auto_Manuta {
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
            park,
            parkControl1;

    /// poze luate din BIOBUZZ_TehnoZ/Auto/Solo/Paths_Auto_Solo (varianta RED)
    public static void buildPoses() {
        PoseFactory poseFactory = PoseFactory.degrees();

        startPose = poseFactory.of(38, 8.5, 180);
        collectgarden = poseFactory.of(6.5, 8, 181);
        shootgarden = poseFactory.of(48, 118, -124.1597);
        shootgardenControl1 = poseFactory.of(29, 90, 0);
        collectflowerStart = poseFactory.of(48, 118, 90);
        collectflower = poseFactory.of(48, 130, 90);
        shootflowerStart = poseFactory.of(48, 128, 90);
        shootflower = poseFactory.of(52, 120, 90);
        collectflower2p1 = poseFactory.of(23, 46, 83.6598);
        collectflower2p1Control1 = poseFactory.of(28, 91, 0);
        collectflower2p2Start = poseFactory.of(23, 46, 180);
        collectflower2p2 = poseFactory.of(11, 47, 180);
        shootflower2Start = poseFactory.of(11, 47, 180);
        shootflower2 = poseFactory.of(41.528, 15.8433, 120);
        park = poseFactory.of(11.9055, 91.4104, 91.0155);
        parkControl1 = poseFactory.of(12.8914, 35.7911, 0);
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
        return Paths.curve(shootflower, collectflower2p1Control1, collectflower2p1).reverseTangent().with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path collectflower2p2() {
        return Paths.line(collectflower2p2Start, collectflower2p2).linear(collectflower2p2Start, collectflower2p2).with(Constants.foresightConfig.maxPathSpeed.at(0.9));
    }

    public static Path shootflower2() {
        return Paths.line(shootflower2Start, shootflower2).linear(shootflower2Start, shootflower2);
    }

    public static Path park() {
        return Paths.curve(shootflower2, parkControl1, park).tangent().with(Constants.foresightConfig.maxPathSpeed.at(0.8));
    }

    ///-------------------------------------------
    ///------------------ AUTO -------------------
    ///-------------------------------------------

    /// aceeași secvență ca FSM-ul din TehnoZ Solo (case 0..9), scrisă cu AutoCommands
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
                // collect flower
                AutoCommands.collectWithFailsafe(collectflower(), true, 2600, 2800),
                AutoCommands.goTo(shootflower()),
                // shoot flower
                AutoCommands.shoot(),
                // collect flower2
                AutoCommands.setState(RobotMethods.RobotStates.REVERSE),
                AutoCommands.goTo(collectflower2p1()),
                AutoCommands.turretOffset(-3),
                AutoCommands.collectWithFailsafe(collectflower2p2(), true, 3000, 3500),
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
