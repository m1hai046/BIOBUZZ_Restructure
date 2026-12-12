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
    public double powOff = 0;

    /// VARIABILE AMPERAJ
    public boolean reset = true;
    public int confirmare = 0;
    public static double thresholdAmps = 16;


    /// VARIABILE TRANSFER
    public static double powTransferCollect = 0.45; /// gate  inchis
    public static double powTransferShootHigh = 0.45;   ///gate deschis
    public static double powTransferShootLow = 0.41;   ///gate deschis
    public static double cycleTime = 800;

    private boolean during_shooting = false;
    private ElapsedTime timer;

    // powTransferCancel (-0.4) scos: nu era folosit, cancelShoot() oprește transferul (powOff)

    public IntakeTransfer(HardwareMap hardwareMap){
        motorIntake = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MINT"));
        motorTransfer = new CachingDcMotorEx(hardwareMap.get(DcMotorEx.class,"MTR"));
        rampa = new CachingServo(hardwareMap.get(Servo.class, "Rampa"));
        motorIntake.setDirection(CachingDcMotorEx.Direction.REVERSE);
        motorTransfer.setDirection(CachingDcMotorEx.Direction.FORWARD);

        timer = new ElapsedTime();
    }

    ///METODE INTAKE TRANSFER
    public void collect(){
        during_shooting = false;
        motorIntake.setPower(powIntake);
        motorTransfer.setPower(powTransferCollect);
    }
    public void off(){
        during_shooting = false;
        motorIntake.setPower(powOff);
        motorTransfer.setPower(powOff);
    }

    public void reverse(){
        during_shooting = false;
        motorIntake.setPower(powReverse);
        motorTransfer.setPower(powReverse);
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

        double power = (this.powTransferShootLow +
            (this.powTransferShootHigh - this.powTransferShootLow) * changeSpeed(changeSpeed(timer.milliseconds() / cycleTime))
        );
        motorTransfer.setPower(power);
    }
    public void cancelShoot(){
        during_shooting = false;
        motorIntake.setPower(powIntakeCancel);
        motorTransfer.setPower(powOff);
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
    public double getTicksIntake() { return motorIntake.getVelocity(); }
    public double getTicksTransfer() { return motorTransfer.getVelocity(); }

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
