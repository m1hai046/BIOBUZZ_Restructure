package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotor;
import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;

public class FlywheelMotor {
    private final ShooterSettings settings;
    private double targetVelocity, currentVelocity;
    public static double pow;
    private final CachingDcMotorEx motor_shooter;

    public FlywheelMotor(HardwareMap hardwareMap, ShooterSettings settings) {
        this.settings = settings;
        motor_shooter = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class, settings.motorName));

        motor_shooter.setZeroPowerBehavior(CachingDcMotor.ZeroPowerBehavior.FLOAT);
        motor_shooter.setMode(CachingDcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor_shooter.setDirection(settings.motorReversed
                ? CachingDcMotor.Direction.REVERSE
                : CachingDcMotor.Direction.FORWARD);
        motor_shooter.setCachingTolerance(0.001);
    }

    public void update(double velocity, double voltage){
        targetVelocity = velocity;
        currentVelocity = motor_shooter.getVelocity();
        if (targetVelocity <= 0) { motor_shooter.setPower(0); return;}

        double error = targetVelocity - currentVelocity;
        double voltageScaling = settings.nominalVoltage / voltage;

        double proportional = (settings.kP * error);
        double feedforward = (settings.kV * targetVelocity) + settings.kS;

        pow = (proportional + feedforward) * voltageScaling;

        pow = Math.max(-1.0, Math.min(1.0, pow));

        motor_shooter.setPower(pow);
    }

    public void stop(){
        targetVelocity = 0;
        motor_shooter.setPower(0);
    }

    public boolean isReady(){
        return targetVelocity>0 && Math.abs(targetVelocity - currentVelocity) <= settings.maxErrorVel;
    }

    public double getVelocity(){
         return currentVelocity;
    }
    public static double getPow(){
         return pow;
    }
    public double getTargetVelocity(){
        return targetVelocity;
    }
}
