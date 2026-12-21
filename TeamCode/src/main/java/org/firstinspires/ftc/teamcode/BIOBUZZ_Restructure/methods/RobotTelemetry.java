package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.FlywheelMotor;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret.Turret;

public class RobotTelemetry {

    private final TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();
    private final ElapsedTime loopTimer = new ElapsedTime();

    public void robot(Telemetry telemetry, RobotMethods.RobotStates robotState, double batteryVoltage) {
        telemetry.addLine("-------- ROBOT --------");
        telemetry.addData(" State", robotState);
        telemetry.addData(" Failsafe", Globals.FAILSAFE_MODE);
        telemetry.addData(" Alliance", Globals.alliance);
        telemetry.addData(" Battery", "%.2f V", batteryVoltage);

        panels.addData("graph.battery", batteryVoltage);
    }

    public void shooter(Telemetry telemetry, String name, Shooter shooter, Pose pose) {
        double distance = GoalPose.getDistanceFromGoal(
                pose.x(), pose.y(), pose.heading(), shooter.settings.shooterOffset);
        double vel = shooter.flywheelMotor.getVelocity();
        double target = shooter.flywheelMotor.getTargetVelocity();
        double pow = FlywheelMotor.getPow();

        telemetry.addLine("-------- SHOOTER " + name + " --------");
        telemetry.addData(" State", shooter.getState());
        telemetry.addData(" Vel / target", "%.0f / %.0f (ready %b)", vel, target, shooter.flywheelMotor.isReady());
        telemetry.addData("pow", pow);
        telemetry.addData(" Hood", "%.3f", shooter.hoodAngle);
        telemetry.addData(" Distance", "%.1f", distance);
        telemetry.addData(" Gate volts", "%.3f (open %b)", shooter.getGateVoltage(), shooter.isGateOpen());
        if (shooter.isBusy()) {
            telemetry.addData(" Shoot timer", "%.0f / %.0f ms",
                    shooter.shootTimer.milliseconds(), shooter.settings.shootTimeMs);
        }

        panels.addData("graph.shooter" + name + ".target", target);
        panels.addData("graph.shooter" + name + ".actual", vel);
        panels.addData("graph.pow", pow);
    }

    public void turret(Telemetry telemetry, String name, Turret turret) {
        telemetry.addLine("-------- TURRET " + name + " --------");
        telemetry.addData(" Target / measured", "%.1f° / %.1f°",
                turret.turretServo.targetAngleDeg, turret.turretServo.measuredAngleDeg);
        telemetry.addData(" Raw angle", "%.1f° (atLimit %b)", turret.angle, turret.atLimit);
        telemetry.addData(" Analog volts", "%.3f", turret.turretServo.getAnalogVolts());
        telemetry.addData(" Ready", turret.isReady());

        panels.addData("graph.turret" + name + ".target", turret.turretServo.targetAngleDeg);
        panels.addData("graph.turret" + name + ".measured", turret.turretServo.measuredAngleDeg);
    }

    public void intakeTransfer(Telemetry telemetry, IntakeTransfer intakeTransfer) {
        telemetry.addLine("-------- INTAKE / TRANSFER --------");
        telemetry.addData(" Intake pow", "%.2f", intakeTransfer.motorIntake.getPower());
        telemetry.addData(" Transfer pow", "%.2f", intakeTransfer.motorTransfer.getPower());
        telemetry.addData(" Flower (rampa jos)", intakeTransfer.flower);

        telemetry.addData(" current vel transfer", intakeTransfer.getVelTransfer());
        telemetry.addData(" target vel transfer", intakeTransfer.getTargetVelTransfer());

        panels.addData("graph.current vel transfer", intakeTransfer.getVelTransfer());
        panels.addData("graph.target vel transfer", intakeTransfer.getTargetVelTransfer());
        // telemetry.addData(" Amps", "%.1f", intakeTransfer.getAmps());
    }

    public void pose(Telemetry telemetry, Pose pose) {
        telemetry.addLine("-------- LOCALIZARE --------");
        telemetry.addData(" X / Y", "%.1f / %.1f", pose.x(), pose.y());
        telemetry.addData(" Heading", "%.1f°", Math.toDegrees(pose.heading()));

        panels.addData("graph.poseX", pose.x());
        panels.addData("graph.poseY", pose.y());
        panels.addData("graph.poseHeading", Math.toDegrees(pose.heading()));
    }

    public void update(Telemetry telemetry) {
        double loopMs = loopTimer.milliseconds();
        loopTimer.reset();

        telemetry.addLine("-------- PROFILING --------");
        telemetry.addData(" Loop", "%.1f ms (%.0f Hz)", loopMs, loopMs > 0 ? 1000.0 / loopMs : 0);
        panels.addData("graph.loopMs", loopMs);


        panels.update(telemetry);
        telemetry.update();
    }
}
