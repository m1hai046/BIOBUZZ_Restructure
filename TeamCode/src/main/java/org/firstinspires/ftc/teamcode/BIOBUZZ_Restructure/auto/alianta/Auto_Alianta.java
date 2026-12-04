package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.auto.alianta;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.AutoCommands;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.PoseStorage;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti.MiniDash;

@Autonomous(name = "Auto_Alianta", group = "Auto")
public class Auto_Alianta extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        Globals.faze = Globals.FAZE.AUTO;

        MiniDash robot = new MiniDash(hardwareMap);
        Paths_Auto_Alianta.buildPoses();
        AutoCommands.init(robot);
        robot.follower.setPose(Paths_Auto_Alianta.startPose);
        robot.initAuto(Paths_Auto_Alianta.startPose);

        Scheduler.reset();

        waitForStart();
        if (isStopRequested()) return;

        Scheduler.schedule(Paths_Auto_Alianta.update());

        while (opModeIsActive()) {
            Scheduler.execute();
            robot.update();
            PoseStorage.lastPose = robot.follower.pose();
            robot.updateTelemetry(telemetry);
        }
    }
}
