package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.GoalPose;

public class Turret {

    public TurretSettings settings;
    public TurretServo turretServo;
    public double angle;
    public boolean atLimit;
    public double angleOffset = 0;

    public Turret(HardwareMap hardwareMap, TurretSettings settings){
        this.settings = settings;
        turretServo = new TurretServo(hardwareMap, settings);
    }

    public void updateTurret(double x, double y, double heading){
        turretServo.update();

        if (Globals.FAILSAFE_MODE) {
            turretServo.moveTo(settings.failsafe_position);
            return;
        }
        angle = AngleUnit.normalizeDegrees(
                GoalPose.getAngleFromGoalDeg(x, y, heading, settings.turretOffset) + settings.centerOffset + angleOffset);

        ///angle = angle + angleOffset (din gamepad 2)
        //settings.maxErrorDeg = settings.maxErrorDeg; + settings.angleOffset;


        atLimit = angle < settings.minAngleDeg || angle
                > settings.maxAngleDeg;
        turretServo.setAngle(angle);

    }

    public boolean isReady(){
        return Globals.FAILSAFE_MODE || (!atLimit && turretServo.isReady());
    }
}
