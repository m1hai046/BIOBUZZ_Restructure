package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter;

public class ShooterSettings {
    public String motorName, hoodName, gateName, gateAnalogName;
    public boolean motorReversed = false;
    public double kP, kV, kS, maxErrorVel, nominalVoltage = 12.0;
    public double gateOpen, gateClosed, shootTimeMs, cancelTimeMs, openTimeoutMs, gateOpenVolts, gateClosedVolts, gateToleranceVolts; // openTimeoutMs = max ms în OPENING+FEEDING
    public double minHoodPos, maxHoodPos, minShooterVel, maxShooterVel;
    public double failsafeVel, failsafeHoodAngle;
    public double shooterOffset;
}