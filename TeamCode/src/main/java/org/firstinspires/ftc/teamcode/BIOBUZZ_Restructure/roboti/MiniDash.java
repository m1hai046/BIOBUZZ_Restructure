package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.PoseStorage;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.RobotMethods;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.RobotTelemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.ShooterSettings;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret.Turret;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret.TurretSettings;

import java.util.List;

@Configurable
public class MiniDash {
    public static ShooterSettings shooterSettings = new ShooterSettings();
    public static TurretSettings turretSettings = new TurretSettings();
    public Follower follower;
    public IntakeTransfer intakeTransfer;
    public Shooter shooter;
    public Turret turret;
    public VoltageSensor voltageSensor;
    public RobotMethods robotMethods;
    public RobotTelemetry robotTelemetry = new RobotTelemetry();
    private final List<LynxModule> hubs;
    private final ElapsedTime voltageTimer = new ElapsedTime();
    private double voltage = 12.0;


    public MiniDash(HardwareMap hardwareMap){
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs){
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        intakeTransfer = new IntakeTransfer(hardwareMap);
        turret = new Turret(hardwareMap, turretSettings);
        shooter = new Shooter(hardwareMap, shooterSettings);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        robotMethods = new RobotMethods(intakeTransfer, shooter);

        Globals.FAILSAFE_MODE = false;
        follower = Constants.create(hardwareMap);
        follower.setPose(PoseStorage.lastPose);
    }

    public void initAuto(Pose pose){
        intakeTransfer.rampaUp();
        turret.updateTurret(pose.x(), pose.y(), pose.heading());
    }

    public void initTeleop(){
        intakeTransfer.rampaUp();
    }

    public void update(){
        for (LynxModule hub : hubs) {
            hub.clearBulkCache();
        }
        follower.update();

        Pose currentPose = follower.pose();
        if (voltageTimer.milliseconds() > 200){
            voltage = voltageSensor.getVoltage();
            voltageTimer.reset();
        }

        turret.updateTurret(
                currentPose.x(),
                currentPose.y(),
                currentPose.heading()
        );
        shooter.updateShooter(
                currentPose.x(),
                currentPose.y(),
                currentPose.heading(),
                voltage,
                turret.isReady()
        );
        intakeTransfer.update(voltage);
        robotMethods.runStateMachine();
    }

    public void updateTelemetry(Telemetry telemetry) {
        Pose currentPose = follower.pose();
        robotTelemetry.robot(telemetry, robotMethods.robotState, voltage);
        robotTelemetry.shooter(telemetry, "shooter_polen", shooter, currentPose);
        robotTelemetry.turret(telemetry, "turela_polen", turret);
        robotTelemetry.intakeTransfer(telemetry, intakeTransfer);
        robotTelemetry.pose(telemetry, currentPose);
        robotTelemetry.update(telemetry);
    }

    static {
        // ---------- SHOOTER ----------
        shooterSettings.motorName = "MSHT";
        shooterSettings.gateName = "Gate";
        shooterSettings.hoodName = "Reglaj";
        shooterSettings.gateAnalogName = "Servo_gate_analog";
        shooterSettings.motorReversed = false;        // false->forward

//        shooterSettings.kP = 0.008;
//        shooterSettings.kI = 0.0;
//        shooterSettings.kD = 0.00001;
//        shooterSettings.kF = 0.00038;

        shooterSettings.kP = 0.005;
        shooterSettings.kI = 0.0;
        shooterSettings.kD = 0.000003;
        shooterSettings.kF = 0.00044;

        shooterSettings.maxIntegral = 200;            // anti-windup (ticks/s * s); conteaza doar cu kI > 0
        shooterSettings.maxErrorVel = 100;            // SHOOT_TOLERANCE (ticks/s)
        shooterSettings.nominalVoltage = 12.0;

        shooterSettings.gateOpen = 0.8;
        shooterSettings.gateClosed = 0.54;
        shooterSettings.shootTimeMs = 800;            // SHOOT_TIME
        shooterSettings.cancelTimeMs = 300;           // cancel shoot time
        shooterSettings.openTimeoutMs = 1500;         // max OPENING+FEEDING, apoi renunta (de tunat)
        shooterSettings.gateOpenVolts = 2.015;
        shooterSettings.gateClosedVolts = 1.610; /// at closing ///
        shooterSettings.gateToleranceVolts = 0.1;       // de măsurat (ex. 0.1)

        shooterSettings.minHoodPos = 0.8;
        shooterSettings.maxHoodPos = 0.8;             // în sezon min = max = 0.8 (hood fix)
        shooterSettings.minShooterVel = 1470.0;
        shooterSettings.maxShooterVel = 1660.0;

        shooterSettings.failsafeVel = 1460.0;
        shooterSettings.failsafeHoodAngle = 0.8;
        shooterSettings.shooterOffset = -1.811;

        // ---------- TURRET ----------
        turretSettings.servo1Name = "Turela_left";
        turretSettings.servo2Name = "Turela_right";
        turretSettings.servoAnalogName = "Servo_turela_analog";

        turretSettings.maxErrorDeg = 15.0;             // de tunat
        turretSettings.minAngleDeg = -180.0;
        turretSettings.maxAngleDeg = 180.0;
        turretSettings.minPos = 0.045;
        turretSettings.maxPos = 0.96;
        turretSettings.voltsAtMin = 0.318;
        turretSettings.voltsAtMax = 2.952;

        turretSettings.turretOffset = -1.811;
        turretSettings.failsafe_position = 0.28;
        turretSettings.centerOffset = -90.0;
    }
}