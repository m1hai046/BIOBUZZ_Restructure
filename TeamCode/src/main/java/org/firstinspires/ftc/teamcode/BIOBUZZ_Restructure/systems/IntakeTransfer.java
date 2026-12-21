package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.opencv.core.Mat;

import dev.frozenmilk.dairy.cachinghardware.CachingDcMotorEx;
import dev.frozenmilk.dairy.cachinghardware.CachingServo;

@Configurable
public class IntakeTransfer {///mai e de adaugat rpm ul
public CachingDcMotorEx motorIntake, motorTransfer;
    public CachingServo rampa;

    /// VARIABILE RAMPA
    public static double posRampaSus = 0.1;
    public static double posRampaJos = 0.92;
    public boolean flower = false;


    /// VARIABILE INTAKE
    public static double powIntake = 0.8;
    public static double powReverse = -1;
    public static double powIntakeCancel = 0.3;


    public static double velIntake = 1800, velReverse = -1800, velOff = 0, velIntakeCancel = 800;
    public double powOff = 0;

    /// VARIABILE AMPERAJ
    public boolean reset = true;
    public int confirmare = 0;
    public static double thresholdAmps = 16;
    public double targetVelocity, currentVelocity, nominalVoltage = 12.0, error;
    public static double kP = 0.0004, kV = 0.00036, kS = 0.17;


    /// VARIABILE TRANSFER
    //public static double powTransferCollect = 0.45; /// gate  inchis
    //public static double powTransferShoot = 0.45;   ///gate deschis
    ///
    //public static double velTransferCollect = 600, velTransferShoot = 600;
    public static double velTransferCollect = 600; /// gate  inchis
    public static double velTransferShootHigh = 600;   ///gate deschis
    public static double velTransferShootLow = 550;   ///gate deschis
    public static double cycleTime = 800;

    private boolean during_shooting = false;
    private ElapsedTime timer;

    public IntakeTransfer(HardwareMap hardwareMap){
        motorIntake = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MINT"));
        motorTransfer = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MTR"));
        rampa = new CachingServo(hardwareMap.get(Servo.class, "Rampa"));
        motorIntake.setDirection(CachingDcMotorEx.Direction.REVERSE);
        motorTransfer.setDirection(CachingDcMotorEx.Direction.FORWARD);
        motorIntake.setMode(CachingDcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        motorTransfer.setMode(CachingDcMotorEx.RunMode.RUN_WITHOUT_ENCODER);

        timer = new ElapsedTime();
    }

    public void update(double voltage){
        currentVelocity = motorTransfer.getVelocity();
        if (targetVelocity == 0) { motorTransfer.setPower(0); return;}

        error = targetVelocity - currentVelocity;
        double voltageScaling = nominalVoltage / voltage;

        double proportional = (kP * error);
        double feedforward = (kV * targetVelocity) + kS * Math.signum(targetVelocity);

        double pow = (proportional + feedforward) * voltageScaling;

        pow = Math.max(-1.0, Math.min(1.0, pow));

        motorTransfer.setPower(pow);

    }

    ///METODE INTAKE TRANSFER
    public void collect(){
        during_shooting = false;
        motorIntake.setPower(powIntake);
        targetVelocity = velTransferCollect;
    }
    public void off(){
        during_shooting = false;
        motorIntake.setPower(powOff);
        targetVelocity = velOff;
    }
    public void reverse(){
        during_shooting = false;
        motorIntake.setPower(powReverse);
        targetVelocity = velReverse;
    }

    public double changeSpeed(double t){
        return 0.995533 * Math.pow(0.0321597, t);
    }

    public void shoot(){
        if(!during_shooting){
            timer.reset();
        }

        during_shooting = true;
        motorIntake.setPower(powIntake);

        targetVelocity = (this.velTransferShootLow +
                (this.velTransferShootHigh - this.velTransferShootLow) * changeSpeed(changeSpeed(timer.milliseconds() / cycleTime))
        );
    }
    public void cancelShoot(){
        during_shooting = false;
        motorIntake.setPower(powIntakeCancel);
        targetVelocity = velOff;
    }

    ///METODE RAMPA
    public void rampaUp(){
        rampa.setPosition(posRampaSus);
        flower = false;
    }
    public void rampaDown(){
        rampa.setPosition(posRampaJos);
        flower = true;
    }

    ///GETTERI
    public double getAmps() {
        return motorIntake.getCurrent(CurrentUnit.AMPS);
    }
    public double getVelIntake() { return motorIntake.getVelocity(); }
    public double getVelTransfer() { return motorTransfer.getVelocity(); }
    public double getTargetVelTransfer() { return targetVelocity; }

    // public boolean hasArtifact() {///de uitat la el ca nu e best practice
    //     if (!reset) {
    //         confirmare = 0;
    //         return false;
    //     }
    //     else {
    //         if (getAmps() > thresholdAmps) {
    //             confirmare++;
    //         } else {
    //             confirmare = 0;
    //         }
    //     }
    //     return confirmare > 4;
    // }
}