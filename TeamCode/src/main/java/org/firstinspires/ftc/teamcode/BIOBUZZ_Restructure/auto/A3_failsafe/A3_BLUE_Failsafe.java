package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.auto.A3_failsafe;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.AutoCommands;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.PoseStorage;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti.MiniDash;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.Limelight;

@Autonomous(name = "A3_BLUE_Failsafe", group = "Failsafe")
public class A3_BLUE_Failsafe extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        Globals.faze = Globals.FAZE.AUTO;
        Globals.alliance = Globals.Alliance.BLUE;

        Limelight limelight = new Limelight(hardwareMap);
        MiniDash robot = new MiniDash(hardwareMap);
        A3_failsafe_Paths.buildPoses();
        AutoCommands.init(robot);
        robot.follower.setPose(A3_failsafe_Paths.startPose);
        robot.initAuto(A3_failsafe_Paths.startPose);

        Scheduler.reset();

        waitForStart();
        if (isStopRequested()) return;

        Scheduler.schedule(A3_failsafe_Paths.update(limelight));

        while (opModeIsActive()) {
            Scheduler.execute();
            robot.update();
            PoseStorage.lastPose = robot.follower.pose();
            telemetry.addData("Hive", AutoCommands.hiveDetected());
            robot.updateTelemetry(telemetry);
        }
        limelight.shutdown();
    }
}
