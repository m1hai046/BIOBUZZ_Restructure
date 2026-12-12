package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter;

import com.pedropathing.utils.Utils;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.GoalPose;

import dev.frozenmilk.dairy.cachinghardware.CachingServo;

public class Shooter {

    public ElapsedTime shootTimer, cancelTimer, openTimer; // openTimer: cât stă în OPENING+FEEDING (vs openTimeoutMs)
    public FlywheelMotor flywheelMotor;
    public CachingServo gate, hood;
    public AnalogInput gate_encoder;
    public ShooterSettings settings;
    private State shooterState = State.RUNNING;
    public double targetVelocity, hoodAngle;
    public boolean gateConfirmed = false;
    public double fixedHoodAngle = 0.8;
    public double velOffset = 0;

    public Shooter(HardwareMap hardwareMap, ShooterSettings settings) {
        this.settings = settings;
        flywheelMotor = new FlywheelMotor(hardwareMap, settings);
        gate = new CachingServo(hardwareMap.get(Servo.class, settings.gateName));
        hood = new CachingServo(hardwareMap.get(Servo.class, settings.hoodName));
        gate_encoder = hardwareMap.get(AnalogInput.class, settings.gateAnalogName);
        shootTimer = new ElapsedTime();
        cancelTimer = new ElapsedTime();
        openTimer = new ElapsedTime();
    }

    public void updateShooter(double x, double y, double heading, double voltage, boolean turretReady) {
        if (shooterState != State.STOPPED) {
            ///luam distanta de la goal
            double distance_from_goal = GoalPose.getDistanceFromGoal(x, y, heading, settings.shooterOffset);

            ///calculam target vel si angle cu interpolarile
            if (!Globals.FAILSAFE_MODE) {
                targetVelocity = optimalVelocity(distance_from_goal) + velOffset;
                hoodAngle = fixedHoodAngle;
            } else {
                targetVelocity = settings.failsafeVel + velOffset;
                hoodAngle = settings.failsafeHoodAngle;
            }

            ///targetVelocity = targetVelocity + velOffset (din gamepad 2)

            ///dam putere la shooter si pos la hood
            flywheelMotor.update(targetVelocity, voltage);
            hood.setPosition(hoodAngle);
        }

        switch (shooterState) {

            case RUNNING:
                closeGate();
                break;

            case OPENING:
                if (openTimedOut()) break; // flywheel/turela n-au fost gata la timp → renunță
                if(flywheelMotor.isReady() && turretReady){
                        openGate();
                        shooterState = State.FEEDING;
                }
                break;

            case FEEDING:
                if (openTimedOut()) break; // gate-ul nu s-a confirmat deschis la timp → renunță
                if (!gateConfirmed){
                if (isGateOpen() && turretReady){
                    gateConfirmed=true;
                }
                }
                else {
                    shootTimer.reset();
                    shooterState = State.SHOOTING;
                }
                break;

            case SHOOTING:
                if(!turretReady){
                    cancelTimer.reset();
                    closeGate();
                    shooterState = State.PAUSED;
                }
                else {
                    if (shootTimer.milliseconds() > settings.shootTimeMs) {
                        closeGate();
                        shooterState = State.RUNNING;
                    }
                }
                break;

            case PAUSED:
                if(cancelTimer.milliseconds() > settings.cancelTimeMs){
                    shooterState = State.RUNNING;
                }
                break;

            case STOPPED:
                flywheelMotor.stop();
                closeGate();
                break;
        }
    }


    /// astia de modif ca sunt la fel mereu (asta pt 2 shootere)
//    public double optimalVelocity(double dist) {
//        double rpm = (((0.0005 * dist - 0.0783333) * dist + 4.55)
//                * dist - 111.16667) * dist + 2290;
//        return Utils.clamp(rpm, settings.minShooterVel, settings.maxShooterVel);
//    }

    public double optimalVelocity(double dist) {
        double rpm = (((-0.0000847896 * dist + 0.005927) * dist + 0.197225) * dist - 15.70664) * dist + 1601.07507;
        return Utils.clamp(rpm, settings.minShooterVel, settings.maxShooterVel);
    }

    public double optimalAngle(double dist) {
        double angle = 0 * dist + 0.8;
//        return Utils.clamp(angle, settings.minHoodPos, settings.maxHoodPos);
        return 0.8;
    }

    public void openGate() {
        gate.setPosition(settings.gateOpen);
    }

    public void closeGate() {
        gate.setPosition(settings.gateClosed);
        gateConfirmed=false;
    }

    public double getGateVoltage() {
        return gate_encoder.getVoltage();
    }

    public boolean isGateOpen() {
        return Math.abs(gate_encoder.getVoltage() - settings.gateOpenVolts) < settings.gateToleranceVolts;
    }

    public boolean isGateClosed() {
        return Math.abs(gate_encoder.getVoltage() - settings.gateClosedVolts) < settings.gateToleranceVolts;
    }

    /// plasa de siguranta: daca OPENING+FEEDING dureaza prea mult, inchide gate-ul si revine in RUNNING
    private boolean openTimedOut() {
        if (openTimer.milliseconds() > settings.openTimeoutMs) {
            closeGate();
            shooterState = State.RUNNING;
            return true;
        }
        return false;
    }

    /// pornește tragerea; timer-ul de timeout pornește o singură dată, aici
    public void requestShot() {
        if (!isBusy()) {
            openTimer.reset();
            shooterState = State.OPENING;
        }
    }

    public void overrideShoot() {
        if (!isBusy()) {
            shooterState = State.OPENING;
        }
    }
    public void spinUp() { shooterState = State.RUNNING; }
    public void stop()   { shooterState = State.STOPPED; }

    public boolean isBusy() {
        return  shooterState == State.OPENING ||
                shooterState == State.FEEDING ||
                shooterState == State.SHOOTING ||
                shooterState == State.PAUSED;
    }

    public State getState() {
        return shooterState;
    }


    public enum State {
        RUNNING, ///flywheel pornit, gate inchis
        OPENING, ///verif flywheel+turela si trece in feeding
        FEEDING, ///gate confirmat deschis + turela in parametrii care trece in shooting cand e ok
        SHOOTING, ///da shoot si daca turela nu mai e ready trece in paused
        PAUSED, ///cancel shoot
        STOPPED
    }
}