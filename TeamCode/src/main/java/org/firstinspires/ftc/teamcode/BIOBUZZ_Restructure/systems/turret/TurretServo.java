package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

public class TurretServo {
    public CachingServo servo1, servo2;
    public AnalogInput analogTurret;
    public TurretSettings settings;
    public double measuredAngleDeg, targetAngleDeg;
    public TurretServo(HardwareMap hardwareMap, TurretSettings settings){
        this.settings = settings;
        servo1 = new CachingServo(hardwareMap.get(Servo.class, settings.servo1Name));
         if (settings.servo2Name !=null) servo2 = new CachingServo(hardwareMap.get(Servo.class, settings.servo2Name));
        analogTurret = hardwareMap.get(AnalogInput.class, settings.servoAnalogName);
    }

    public void update() {
        measuredAngleDeg = getVoltsToAngle(analogTurret.getVoltage());
    }

    public boolean isReady(){
        return Math.abs(targetAngleDeg - measuredAngleDeg) < settings.maxErrorDeg;
    }
    public void moveTo(double targetPos){
        servo1.setPosition(targetPos);
        if(servo2 !=null) servo2.setPosition(targetPos);
    }

    public void setAngle(double angleDeg){
        targetAngleDeg = Range.clip(angleDeg, settings.minAngleDeg, settings.maxAngleDeg);
        double pos = Range.scale(targetAngleDeg, settings.minAngleDeg, settings.maxAngleDeg, settings.minPos, settings.maxPos);
        moveTo(pos);
    }
    public double getAnalogVolts(){
        return analogTurret.getVoltage();
    }

    private double getVoltsToAngle(double volts){
        return Range.scale(volts, settings.voltsAtMin, settings.voltsAtMax, settings.minAngleDeg, settings.maxAngleDeg);
    }
}
