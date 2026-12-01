package org.firstinspires.ftc.teamcode.systems.turret;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.GoalPose;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret.Turret;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret.TurretServo;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.turret.TurretSettings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/// Turela: unghi → poziție servo, volți → unghi măsurat, isReady, atLimit, failsafe.
public class TurretTest {

    private static final double EPS = 1e-9;

    private TurretSettings s;
    private HardwareMap hw;
    private double lastPos1 = Double.NaN, lastPos2 = Double.NaN, volts;

    @Before
    public void setUp() {
        Globals.FAILSAFE_MODE = false;

        s = new TurretSettings();
        s.servo1Name = "T1"; s.servo2Name = "T2"; s.servoAnalogName = "TA";
        s.maxErrorDeg = 10;
        s.minAngleDeg = -180; s.maxAngleDeg = 180;
        s.minPos = 0.045; s.maxPos = 0.96;
        s.voltsAtMin = 0.318; s.voltsAtMax = 2.952;
        s.turretOffset = 0; s.centerOffset = 0;
        s.failsafe_position = 0.5025;

        Servo servo1 = mock(Servo.class), servo2 = mock(Servo.class);
        doAnswer(inv -> { lastPos1 = inv.getArgument(0); return null; }).when(servo1).setPosition(anyDouble());
        doAnswer(inv -> { lastPos2 = inv.getArgument(0); return null; }).when(servo2).setPosition(anyDouble());

        AnalogInput analog = mock(AnalogInput.class);
        when(analog.getVoltage()).thenAnswer(inv -> volts);

        hw = mock(HardwareMap.class);
        when(hw.get(Servo.class, "T1")).thenReturn(servo1);
        when(hw.get(Servo.class, "T2")).thenReturn(servo2);
        when(hw.get(AnalogInput.class, "TA")).thenReturn(analog);
    }

    @After
    public void tearDown() {
        Globals.FAILSAFE_MODE = false;
    }

    private double voltsForAngle(double deg) {
        return s.voltsAtMin + (deg - s.minAngleDeg) / (s.maxAngleDeg - s.minAngleDeg) * (s.voltsAtMax - s.voltsAtMin);
    }

    // ---------- TurretServo ----------

    @Test
    public void setAngle_zero_daMijloculIntervaluluiPeAmbeleServouri() {
        TurretServo ts = new TurretServo(hw, s);
        ts.setAngle(0);
        assertEquals((s.minPos + s.maxPos) / 2, lastPos1, EPS);
        assertEquals(lastPos1, lastPos2, EPS);
    }

    @Test
    public void setAngle_capeteleIntervalului() {
        TurretServo ts = new TurretServo(hw, s);
        ts.setAngle(-180);
        assertEquals(s.minPos, lastPos1, EPS);
        ts.setAngle(180);
        assertEquals(s.maxPos, lastPos1, EPS);
    }

    @Test
    public void setAngle_peste_limita_esteTaiat() {
        TurretServo ts = new TurretServo(hw, s);
        ts.setAngle(500);
        assertEquals(180, ts.targetAngleDeg, EPS);
        assertEquals(s.maxPos, lastPos1, EPS);
        ts.setAngle(-500);
        assertEquals(-180, ts.targetAngleDeg, EPS);
        assertEquals(s.minPos, lastPos1, EPS);
    }

    @Test
    public void faraServo2_mergeDoarCuServo1() {
        s.servo2Name = null;
        TurretServo ts = new TurretServo(hw, s);
        assertNull(ts.servo2);
        ts.setAngle(0);
        assertEquals((s.minPos + s.maxPos) / 2, lastPos1, EPS);
        assertTrue(Double.isNaN(lastPos2));
    }

    @Test
    public void update_voltiInUnghi() {
        TurretServo ts = new TurretServo(hw, s);
        volts = voltsForAngle(45);
        ts.update();
        assertEquals(45, ts.measuredAngleDeg, 1e-6);
        volts = s.voltsAtMin;
        ts.update();
        assertEquals(-180, ts.measuredAngleDeg, 1e-6);
    }

    @Test
    public void isReady_dupaEroareaDeUnghi() {
        TurretServo ts = new TurretServo(hw, s);
        ts.setAngle(30);
        volts = voltsForAngle(25);
        ts.update();
        assertTrue(ts.isReady());   // eroare 5° < 10°
        volts = voltsForAngle(15);
        ts.update();
        assertFalse(ts.isReady());  // eroare 15°
    }

    @Test
    public void voltiNecalibrati_unghiNaN_niciodataReady() {
        s.voltsAtMin = 0; s.voltsAtMax = 0; // necalibrat (vezi plan §8 punctul 2)
        TurretServo ts = new TurretServo(hw, s);
        ts.setAngle(0);
        volts = 1.0;
        ts.update();
        assertFalse(ts.isReady());
    }

    // ---------- Turret ----------

    @Test
    public void turret_goalInFata_unghiZeroSiReady() {
        Turret t = new Turret(hw, s);
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        volts = voltsForAngle(0);
        t.updateTurret(gx - 20, gy, 0);
        assertEquals(0, t.angle, 1e-6);
        assertFalse(t.atLimit);
        assertTrue(t.isReady());
    }

    @Test
    public void turret_centerOffsetSeAdunaLaUnghi() {
        s.centerOffset = -6;
        Turret t = new Turret(hw, s);
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        t.updateTurret(gx - 20, gy, 0);
        assertEquals(-6, t.angle, 1e-6);
    }

    @Test
    public void turret_goalInSpateCuCenterOffset_seNormalizeazaLa174() {
        s.centerOffset = -6;
        Turret t = new Turret(hw, s);
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        volts = voltsForAngle(174);
        t.updateTurret(gx + 20, gy, 0);     // goal la ±180°, -6 → -186° → normalizat 174° (D1)
        assertEquals(174.0, t.angle, 1e-6);
        assertFalse(t.atLimit);
        assertTrue(t.isReady());
    }

    @Test
    public void turret_failsafe_mergeLaPozitiaFixaSiEReady() {
        Globals.FAILSAFE_MODE = true;
        Turret t = new Turret(hw, s);
        volts = 0; // orice citire
        t.updateTurret(0, 0, 0);
        assertEquals(s.failsafe_position, lastPos1, EPS);
        assertEquals(s.failsafe_position, lastPos2, EPS);
        assertTrue(t.isReady());
    }
}
