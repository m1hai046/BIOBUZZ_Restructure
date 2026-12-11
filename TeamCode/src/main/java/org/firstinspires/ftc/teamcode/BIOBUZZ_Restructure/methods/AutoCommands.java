package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti.MiniDash;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.Limelight;

public class AutoCommands {

    private static boolean hiveDetected = false;
    private static MiniDash robot;
    private static Follower follower;
    private static IntakeTransfer intake;

    public static void init(MiniDash miniDash) {
        robot = miniDash;
        follower = miniDash.follower;
        intake = miniDash.intakeTransfer;
        robot.shooter.velOffset = 0;
        robot.turret.angleOffset = 0;

    }

    ///start auto
    public static Command start(double waitMs) {
        return sequential(
                instant(() -> {
                    robot.shooter.spinUp();
                    intake.rampaUp();
                    robot.robotMethods.robotState = RobotMethods.RobotStates.DEFAULT;
                }),
                waitMs(waitMs)
        );
    }

    ///state
    public static Command setState(RobotMethods.RobotStates state) {
        return instant(() -> robot.robotMethods.robotState = state);
    }

    ///systems
    public static Command rampaUp()   { return instant(() -> intake.rampaUp()); }
    public static Command rampaUpDelay(int n)   {
        return sequential(
            waitMs(n),
            rampaUp()
    );
    }

    public static Command rampaDown() { return instant(() -> intake.rampaDown()); }

    public static Command shoot() {
        return sequential(
                waitMs(500),
                instant(() -> {
                    intake.rampaUp();
                    robot.robotMethods.requestShoot();
                }),
                waitUntil(() -> robot.robotMethods.robotState != RobotMethods.RobotStates.SHOOT)
        );
    }


    ///offsets
    public static Command shooterOffset(int x){
        return instant(() -> robot.shooter.velOffset = x);
    }
    public static Command turretOffset(int x){
        return instant(() -> robot.turret.angleOffset = x);
    }


    /// follow
    public static Command follow(Path path) {
        return instant(() -> follower.follow(path));
    }

    public static Command goTo(Path path) {
        return sequential(
                instant(() -> follower.follow(path)),
                sequential(
                        waitUntil(() -> !follower.following())
                )
        );
    }

    public static Command goToDelayRampa(Path path) {
        return sequential(
                instant(() -> follower.follow(path)),
                sequential(
                        waitUntil(() -> !follower.following())
                )
        );
    }

    public static Command goToWithFailsafe(Path path, double failsafeMs) {
        return race(
                goTo(path),
                waitMs(failsafeMs)
        );
    }


    ///collect
    public static Command collect(Path path, boolean flower, double minMs) {
        return sequential(
                instant(() -> {
                    robot.robotMethods.robotState = RobotMethods.RobotStates.INTAKE;
                    if (flower) intake.rampaDown();
                    else intake.rampaUp();
                    follower.follow(path);
                }),
                parallel(
                        waitMs(minMs),
                        waitUntil(() -> !follower.following())
                )
        );
    }
    public static Command collectWithFailsafe(Path path, boolean flower, double minMs, double failsafeMs) {
        return race(
                collect(path, flower, minMs),
                waitMs(failsafeMs)
        );
    }

    ///detect hive
    public static Command detectHive(Limelight limelight, double timeoutMs) {
        return sequential(
                instant(() -> hiveDetected = false),
                race(
                        waitUntil(() -> {
                            if (limelight.checkApriltags()) hiveDetected = true;
                            return hiveDetected;
                        }),
                        waitMs(timeoutMs)
                )
        );
    }

    public static boolean hiveDetected() { return hiveDetected; }
}
