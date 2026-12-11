package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotor;
import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;

public class FlywheelMotor {
    private final ShooterSettings settings;
    private double targetVelocity, currentVelocity;
    private final CachingDcMotorEx motor_shooter;
    private final ElapsedTime timer = new ElapsedTime();
    private double integralSum, lastError, lastTargetVelocity;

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

    public void update(double velocity, double voltage) {
        targetVelocity = velocity;
        currentVelocity = motor_shooter.getVelocity();

        double dt = Math.max(timer.seconds(), 1e-3);
        timer.reset();

        /// oprit -> fara putere, resetam integrala
        if (targetVelocity <= 0) {
            integralSum = 0;
            lastTargetVelocity = 0;
            motor_shooter.setPower(0);
            return;
        }

        double error = targetVelocity - currentVelocity;

        /// tinta noua -> resetam integrala si derivata (fara spike)
        if (targetVelocity != lastTargetVelocity) {
            integralSum = 0;
            lastError = error;
            lastTargetVelocity = targetVelocity;
        }

        integralSum += error * dt;
        integralSum = Math.max(-settings.maxIntegral, Math.min(settings.maxIntegral, integralSum)); /// anti-windup
        double derivative = (error - lastError) / dt;
        lastError = error;

        double feedforward = (settings.kF * targetVelocity);
        double voltageScaling = settings.nominalVoltage / voltage;

        double pow = ((settings.kP * error) + (settings.kI * integralSum) + (settings.kD * derivative) + feedforward)
                * voltageScaling;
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
    public double getTargetVelocity(){
        return targetVelocity;
    }
}
