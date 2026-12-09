package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Drive {

    public Drive drive;

    public Drive(HardwareMap hardwareMap){

    }
    public void pedro_RC(Follower follower, Gamepad gamepad1) {
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x);
    }

    public void pedro_FC(Follower follower, Gamepad gamepad1) {
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x * 0.9,
                follower.pose().heading());

        follower.manual(powers);
    }
    public void pedro_FC_triggers(Follower follower, Gamepad gamepad1) {///de testat
        double turn = gamepad1.right_trigger - gamepad1.left_trigger;
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                turn,
                follower.pose().heading());

        follower.manual(powers);
    }
}