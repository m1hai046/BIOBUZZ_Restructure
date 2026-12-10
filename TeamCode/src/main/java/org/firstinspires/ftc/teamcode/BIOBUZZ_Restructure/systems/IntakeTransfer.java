package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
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


    public static double velIntake = 1800, velReverse = 2000, velOff = 0, velIntakeCancel = 800;
    public double powOff = 0;

    /// VARIABILE AMPERAJ
    public boolean reset = true;
    public int confirmare = 0;
    public static double thresholdAmps = 16;


    /// VARIABILE TRANSFER
//    public static double powTransferCollect = 0.45; /// gate  inchis
//    public static double powTransferShoot = 0.45;   ///gate deschis
    ///
    public static double velTransferCollect = 800, velTransferShoot = 800;
    // powTransferCancel (-0.4) scos: nu era folosit, cancelShoot() oprește transferul (powOff)

    public IntakeTransfer(HardwareMap hardwareMap){
        motorIntake = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MINT"));
        motorTransfer = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MTR"));
        rampa = new CachingServo(hardwareMap.get(Servo.class, "Rampa"));
        motorIntake.setDirection(CachingDcMotorEx.Direction.REVERSE);
        motorTransfer.setDirection(CachingDcMotorEx.Direction.FORWARD);
    }

    ///METODE INTAKE TRANSFER
    public void collect(){
        motorIntake.setPower(powIntake);
//        motorTransfer.setPower(powTransferCollect);
        //motorIntake.setVelocity(velIntake);
        motorTransfer.setVelocity(velTransferCollect);
    }
    public void off(){
        motorIntake.setPower(powOff);
//        motorTransfer.setPower(powOff);
        //motorIntake.setVelocity(velOff);
        motorTransfer.setVelocity(velOff);
    }
    public void reverse(){
        motorIntake.setPower(powReverse);
//        motorTransfer.setPower(powReverse);
        //motorIntake.setVelocity(velReverse);
        motorTransfer.setVelocity(velReverse);
    }
    public void shoot(){
        motorIntake.setPower(powIntake);
//        motorTransfer.setPower(powTransferShoot);
        //motorIntake.setVelocity(velIntake);
        motorTransfer.setVelocity(velTransferShoot);
    }
    public void cancelShoot(){
        motorIntake.setPower(powIntakeCancel);
//        motorTransfer.setPower(powOff);
        //motorIntake.setVelocity(velIntakeCancel);
        motorTransfer.setVelocity(velOff);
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

//    public boolean hasArtifact() {///de uitat la el ca nu e best practice
//        if (!reset) {
//            confirmare = 0;
//            return false;
//        }
//        else {
//            if (getAmps() > thresholdAmps) {
//                confirmare++;
//            } else {
//                confirmare = 0;
//            }
//        }
//        return confirmare > 4;
//    }
}
