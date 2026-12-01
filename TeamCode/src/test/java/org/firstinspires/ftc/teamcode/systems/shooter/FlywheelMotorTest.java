package org.firstinspires.ftc.teamcode.systems.shooter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.FlywheelMotor;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.ShooterSettings;
import org.junit.Before;
import org.junit.Test;

/// Controlul flywheel-ului: P + feedforward (kV, kS), scalare cu voltajul, clamp, isReady.
public class FlywheelMotorTest {

    private static final double EPS = 1e-9;

    private DcMotorEx motor;
    private FlywheelMotor flywheel;
    private double lastPower = Double.NaN;

    @Before
    public void setUp() {
        ShooterSettings s = new ShooterSettings();
        s.motorName = "MSHT";
        s.kP = 0.005;
        s.kV = 0.00036;
        s.kS = 0.12;
        s.maxErrorVel = 100;
        s.nominalVoltage = 12.0;

        motor = mock(DcMotorEx.class);
        doAnswer(inv -> { lastPower = inv.getArgument(0); return null; })
                .when(motor).setPower(anyDouble());

        HardwareMap hw = mock(HardwareMap.class);
        when(hw.get(DcMotorEx.class, "MSHT")).thenReturn(motor);

        flywheel = new FlywheelMotor(hw, s);
    }

    @Test
    public void putere_PplusFeedforward_la12V() {
        when(motor.getVelocity()).thenReturn(900.0);
        flywheel.update(1000, 12.0);
        // P = 0.005 * 100 = 0.5 ; FF = 0.00036 * 1000 + 0.12 = 0.48
        assertEquals(0.98, lastPower, EPS);
    }

    @Test
    public void putere_voltajMicCresteputerea() {
        when(motor.getVelocity()).thenReturn(1000.0);
        flywheel.update(1000, 10.0);
        // FF = 0.48 ; * 12/10 = 0.576
        assertEquals(0.576, lastPower, EPS);
    }

    @Test
    public void putere_esteLimitataLa1() {
        when(motor.getVelocity()).thenReturn(0.0);
        flywheel.update(1400, 12.0);
        assertEquals(1.0, lastPower, EPS);
    }

    @Test
    public void putere_esteLimitataLaMinus1() {
        when(motor.getVelocity()).thenReturn(3000.0);
        flywheel.update(100, 12.0);
        assertEquals(-1.0, lastPower, EPS);
    }

    @Test
    public void targetZero_opresteMotorul() {
        when(motor.getVelocity()).thenReturn(500.0);
        flywheel.update(1000, 12.0);
        flywheel.update(0, 12.0);
        assertEquals(0.0, lastPower, EPS);
    }

    @Test
    public void stop_opresteMotorulSiNuMaiEReady() {
        when(motor.getVelocity()).thenReturn(1000.0);
        flywheel.update(1000, 12.0);
        flywheel.stop();
        assertEquals(0.0, lastPower, EPS);
        assertFalse(flywheel.isReady());
    }

    @Test
    public void isReady_inToleranta() {
        when(motor.getVelocity()).thenReturn(950.0);
        flywheel.update(1000, 12.0);
        assertTrue(flywheel.isReady());
    }

    @Test
    public void isReady_laLimitaTolerantei() {
        when(motor.getVelocity()).thenReturn(900.0);
        flywheel.update(1000, 12.0);
        assertTrue(flywheel.isReady());
    }

    @Test
    public void isReady_inAfaraTolerantei() {
        when(motor.getVelocity()).thenReturn(850.0);
        flywheel.update(1000, 12.0);
        assertFalse(flywheel.isReady());
    }

    @Test
    public void isReady_falsCandTargetEZero() {
        when(motor.getVelocity()).thenReturn(0.0);
        flywheel.update(0, 12.0);
        assertFalse(flywheel.isReady());
    }
}
