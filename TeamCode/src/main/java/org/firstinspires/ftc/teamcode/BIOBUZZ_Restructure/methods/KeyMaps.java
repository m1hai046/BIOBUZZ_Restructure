package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti.MiniDash;

@Configurable
public class KeyMaps {

    public static double triggerThreshold = 0.5;

    private final MiniDash robot;
    private final Gamepad cur1 = new Gamepad(), prev1 = new Gamepad();
    private final Gamepad cur2 = new Gamepad(), prev2 = new Gamepad();
    private final ElapsedTime timer = new ElapsedTime();

    public KeyMaps(MiniDash robot) {
        this.robot = robot;
    }

    public void handleControls(Gamepad gamepad1, Gamepad gamepad2) {
        prev1.copy(cur1);  cur1.copy(gamepad1);
        prev2.copy(cur2);  cur2.copy(gamepad2);

        RobotMethods robotM = robot.robotMethods;
        boolean shooting = robotM.robotState == RobotMethods.RobotStates.SHOOT;

        // intake
        if (cur1.right_bumper && !prev1.right_bumper && !shooting) {
            robotM.robotState = (robotM.robotState == RobotMethods.RobotStates.INTAKE)
                    ? RobotMethods.RobotStates.DEFAULT : RobotMethods.RobotStates.INTAKE;
        }

        // reverse
        if (cur1.left_bumper && !prev1.left_bumper && !shooting) {
            robotM.robotState = (robotM.robotState == RobotMethods.RobotStates.REVERSE)
                    ? RobotMethods.RobotStates.DEFAULT : RobotMethods.RobotStates.REVERSE;
        }

        // failsafe
        if (cur1.touchpad && !prev1.touchpad) {
            Globals.FAILSAFE_MODE = !Globals.FAILSAFE_MODE;
        }

        // shoot
        if (triggerPressed(cur1.right_trigger, prev1.right_trigger)) {
            timer.reset();
            robotM.requestShoot();
        }

        if(cur1.right_trigger > triggerThreshold && timer.milliseconds() > 500 ){
            robotM.robotState = RobotMethods.RobotStates.SHOOT;
        }

        //daca ramane blocat in shoot
        if ((cur1.b && !prev1.b) && shooting) {
            robotM.cancelShoot(); // anulează și shooter-ul (gate închis), nu doar starea robotului
        }

        // rampa
        if (cur1.right_stick_button && !prev1.right_stick_button) {
            if (robot.intakeTransfer.flower) {
                robot.intakeTransfer.rampaUp();
            } else {
                robot.intakeTransfer.rampaDown();
            }
        }

        // reset pose
        if (cur1.dpad_down && !prev1.dpad_down) {
            robot.follower.setPose(PoseStorage.resetPose);
            robot.turret.angleOffset = 0;
            robot.shooter.velOffset = 0;
        }

        // G2: offset uri
         if (cur2.dpad_up && !prev2.dpad_up) robot.shooter.velOffset += 20;
         if (cur2.dpad_down && !prev2.dpad_down) robot.shooter.velOffset -=20;
         if (cur2.right_bumper && !prev2.right_bumper) robot.turret.angleOffset -=1;
         if (cur2.left_bumper && !prev2.left_bumper)   robot.turret.angleOffset +=1;

        if (robotM.robotState == RobotMethods.RobotStates.INTAKE && !gamepad1.isRumbling()){
            gamepad1.rumble(100);
        }
    }

    private boolean triggerPressed(double now, double before) {
        return now > triggerThreshold && before <= triggerThreshold;
    }
}