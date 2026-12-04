package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.KeyMaps;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti.MiniDash;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.Drive;

@TeleOp(name = "TeleOp_FC", group = "TeleOp")
public class TeleOp_FC extends LinearOpMode {

    public MiniDash miniDash;
    public KeyMaps keyMaps;
    public Drive drive;

    @Override
    public void runOpMode() throws InterruptedException {
        Globals.faze = Globals.FAZE.TELEOP; // Globals.alliance nu mai e setat aici → rămâne null în telemetrie

        miniDash = new MiniDash(hardwareMap);
        drive = new Drive(hardwareMap);
        keyMaps = new KeyMaps(miniDash);


        waitForStart();

        miniDash.initTeleop();///
        while (opModeIsActive() && !isStopRequested()){

            keyMaps.handleControls(gamepad1, gamepad2);
            drive.pedro_FC(miniDash.follower, gamepad1);
            miniDash.update();
            miniDash.updateTelemetry(telemetry);
        }
    }
}
