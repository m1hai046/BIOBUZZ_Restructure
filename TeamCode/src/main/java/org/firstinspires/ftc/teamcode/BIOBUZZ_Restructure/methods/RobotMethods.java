package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.Shooter;

public class RobotMethods {

    public RobotStates robotState;
    public IntakeTransfer intakeTransfer;
    public Shooter shooter;
    private ElapsedTime timer;
    public static double max_gate_closing_time = 50; /// ms
    public boolean need_to_rev = false;

    public RobotMethods(IntakeTransfer intakeTransfer, Shooter shooter) {
        this.intakeTransfer = intakeTransfer;
        this.shooter = shooter;
        robotState = RobotStates.DEFAULT;
        timer = new ElapsedTime();
    }

    public void requestShoot() {
        if (robotState != RobotStates.SHOOT) {
            shooter.requestShot();
            robotState = RobotStates.SHOOT;
        }
    }
    public enum RobotStates {
        DEFAULT,
        INTAKE,
        REVERSE,
        SHOOT
    }

    public void runStateMachine() {/// in loop
        RobotStates pp = robotState;

        switch (robotState) {
            case DEFAULT:
                intakeTransfer.off();
                break;

            case INTAKE:
                intakeTransfer.collect();
                break;

            case REVERSE:
                intakeTransfer.reverse();
                break;

            case SHOOT:
                switch (shooter.getState()) {
                    case OPENING:
                        intakeTransfer.off();
                        break;
                    case FEEDING:
                        intakeTransfer.off();
                        break; // gate-ul încă se deschide → transfer
                    case SHOOTING:
                        intakeTransfer.shoot();
                        break;
                    case PAUSED:
                        intakeTransfer.cancelShoot();
                        break;
                    default:
                        robotState = RobotStates.INTAKE;
                        break;
                }
                break;
        }

        // if(pp == RobotStates.SHOOT && robotState != RobotStates.SHOOT && !shooter.isGateClosed()){
        //     timer.reset(); need_to_rev = true;
        // }
        //
        // if(need_to_rev || timer.milliseconds() < max_gate_closing_time){
        //     intakeTransfer.motorTransfer.setPower(-1);
        // }
        //
        // if(shooter.isGateClosed()){
        //     need_to_rev = false;
        // }
    }

    /// anulare manuală (G1 B): shooter → RUNNING (gate închis, flywheel rămâne pornit), robot → INTAKE
    public void cancelShoot(){
        shooter.spinUp();
        robotState = RobotStates.INTAKE;
    }
}