package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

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
    public static double thresholdAmpsTrasfer = 6.7, thresholVelError = 300;
    public double targetVelocity, currentVelocity, nominalVoltage = 12.0, error;
    public static double kP = 0.0004, kV = 0.00036, kS = 0.17;


    /// VARIABILE TRANSFER
    //public static double powTransferCollect = 0.45; /// gate  inchis
    //public static double powTransferShoot = 0.45;   ///gate deschis
    ///
    public static double velTransferCollect = 500, velTransferShoot = 600;

    public IntakeTransfer(HardwareMap hardwareMap){
        motorIntake = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MINT"));
        motorTransfer = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MTR"));
        rampa = new CachingServo(hardwareMap.get(Servo.class, "Rampa"));
        motorIntake.setDirection(CachingDcMotorEx.Direction.REVERSE);
        motorTransfer.setDirection(CachingDcMotorEx.Direction.FORWARD);
        motorIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorTransfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void update(double voltage){
        currentVelocity = motorTransfer.getVelocity();
        if (targetVelocity == 0 ) { motorTransfer.setPower(0); return;}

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
        motorIntake.setPower(powIntake);
        //motorTransfer.setPower(powTransferCollect);
        //motorIntake.setVelocity(velIntake);
        //motorTransfer.setVelocity(velTransferCollect);
        targetVelocity = velTransferCollect;
    }
    public void off(){
        motorIntake.setPower(powOff);
        //motorTransfer.setPower(powOff);
        //motorIntake.setVelocity(velOff);
        //motorTransfer.setVelocity(velOff);
        targetVelocity = velOff;
    }
    public void reverse(){
        reset = true;
        motorIntake.setPower(powReverse);
        //motorTransfer.setPower(powReverse);
        //motorIntake.setVelocity(velReverse);
        //motorTransfer.setVelocity(velReverse);
        targetVelocity = velReverse;
    }
    public void shoot(){
        reset = true;
        motorIntake.setPower(powIntake);
        //motorTransfer.setPower(powTransferShoot);
        //motorIntake.setVelocity(velIntake);
        //motorTransfer.setVelocity(velTransferShoot);
        targetVelocity = velTransferShoot;
    }
    public void cancelShoot(){
        motorIntake.setPower(powIntakeCancel);
        //motorTransfer.setPower(powOff);
        //motorIntake.setVelocity(velIntakeCancel);
        //motorTransfer.setVelocity(velOff);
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
    public double getAmpsIntake() {
        return motorIntake.getCurrent(CurrentUnit.AMPS);
    }
    public double getAmpsTransfer() {
        return motorTransfer.getCurrent(CurrentUnit.AMPS);
    }
    public double getVelIntake() { return motorIntake.getVelocity(); }
    public double getVelTransfer() { return motorTransfer.getVelocity(); }
    public double getTargetVelTransfer() { return targetVelocity; }

//    public boolean hasArtifact() {///de uitat la el ca prob nu e best practice
//        if (!reset) {
//            confirmare = 0;
//            return false;
//        }
//        else {
//            if (getAmpsTransfer() > thresholdAmpsTrasfer && Math.abs(error) > thresholVelError) {
//                confirmare++;
//            } else {
//                confirmare = 0;
//            }
//        }
//        return confirmare > 4;
//    }
}
