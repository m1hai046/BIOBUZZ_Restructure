package org.firstinspires.ftc.teamcode.systems.shooter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.ShooterSettings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/// FSM-ul shooter-ului: RUNNING → OPENING → FEEDING → SHOOTING → RUNNING, plus PAUSED, timeout, STOPPED.
/// Hardware-ul e simulat; timerele sunt mock-uri, deci timpul îl setăm noi (fără sleep).
public class ShooterTest {

    private static final double EPS = 1e-9;
    private static final double GATE_OPEN = 0.8, GATE_CLOSED = 0.54, GATE_OPEN_VOLTS = 2.0;

    private Shooter shooter;
    private ShooterSettings s;
    private ElapsedTime shootTimer, cancelTimer, openTimer;

    // starea "fizică" simulată
    private double flywheelVel;       // ce citește encoder-ul motorului
    private double gateVolts;         // ce citește analogul gate-ului
    private double lastGatePos = Double.NaN, lastMotorPower = Double.NaN;

    @Before
    public void setUp() {
        Globals.FAILSAFE_MODE = true; // target fix = failsafeVel, nu depinde de distanță

        s = new ShooterSettings();
        s.motorName = "MSHT"; s.gateName = "Gate"; s.hoodName = "Reglaj"; s.gateAnalogName = "GateA";
        s.kP = 0.005; s.kV = 0.00036; s.kS = 0.12; s.maxErrorVel = 100; s.nominalVoltage = 12;
        s.gateOpen = GATE_OPEN; s.gateClosed = GATE_CLOSED;
        s.shootTimeMs = 800; s.cancelTimeMs = 300; s.openTimeoutMs = 1500;
        s.gateOpenVolts = GATE_OPEN_VOLTS; s.gateToleranceVolts = 0.1;
        s.minShooterVel = 1370; s.maxShooterVel = 1480;
        s.failsafeVel = 1420; s.failsafeHoodAngle = 0.8;
        s.minHoodPos = 0.8; s.maxHoodPos = 0.8;

        DcMotorEx motor = mock(DcMotorEx.class);
        when(motor.getVelocity()).thenAnswer(inv -> flywheelVel);
        doAnswer(inv -> { lastMotorPower = inv.getArgument(0); return null; })
                .when(motor).setPower(anyDouble());

        Servo gate = mock(Servo.class);
        doAnswer(inv -> { lastGatePos = inv.getArgument(0); return null; })
                .when(gate).setPosition(anyDouble());

        AnalogInput gateAnalog = mock(AnalogInput.class);
        when(gateAnalog.getVoltage()).thenAnswer(inv -> gateVolts);

        HardwareMap hw = mock(HardwareMap.class);
        when(hw.get(DcMotorEx.class, "MSHT")).thenReturn(motor);
        when(hw.get(Servo.class, "Gate")).thenReturn(gate);
        when(hw.get(Servo.class, "Reglaj")).thenReturn(mock(Servo.class));
        when(hw.get(AnalogInput.class, "GateA")).thenReturn(gateAnalog);

        shooter = new Shooter(hw, s);

        shootTimer = mock(ElapsedTime.class);
        cancelTimer = mock(ElapsedTime.class);
        openTimer = mock(ElapsedTime.class);
        shooter.shootTimer = shootTimer;
        shooter.cancelTimer = cancelTimer;
        shooter.openTimer = openTimer;

        flywheelVel = 0;
        gateVolts = 0.5; // gate închis
    }

    @After
    public void tearDown() {
        Globals.FAILSAFE_MODE = false;
    }

    // ---------- helpers ----------

    private void loop(boolean turretReady) {
        shooter.updateShooter(0, 0, 0, 12.0, turretReady);
    }

    private void flywheelLaViteza() { flywheelVel = s.failsafeVel; }

    private void gateFizicDeschis() { gateVolts = GATE_OPEN_VOLTS; }

    /// duce shooter-ul până în SHOOTING pe drumul normal
    private void ajungiInShooting() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);                 // OPENING → FEEDING
        gateFizicDeschis();
        loop(true);                 // FEEDING: confirmă gate-ul
        loop(true);                 // FEEDING → SHOOTING
        assertEquals(Shooter.State.SHOOTING, shooter.getState());
    }

    // ---------- RUNNING ----------

    @Test
    public void start_esteRunningCuGateInchis() {
        loop(true);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
        assertFalse(shooter.isBusy());
    }

    @Test
    public void running_daPutereLaFlywheel() {
        loop(true);
        assertTrue(lastMotorPower > 0);
        assertEquals(s.failsafeVel, shooter.targetVelocity, EPS);
    }

    @Test
    public void running_faraFailsafe_targetEsteInIntervalulMinMax() {
        Globals.FAILSAFE_MODE = false;
        for (double x = 0; x <= 140; x += 10) {
            shooter.updateShooter(x, 20, 0, 12.0, true);
            assertTrue("target sub min la x=" + x, shooter.targetVelocity >= s.minShooterVel - EPS);
            assertTrue("target peste max la x=" + x, shooter.targetVelocity <= s.maxShooterVel + EPS);
        }
    }

    // ---------- OPENING ----------

    @Test
    public void requestShot_treceInOpening() {
        shooter.requestShot();
        assertEquals(Shooter.State.OPENING, shooter.getState());
        assertTrue(shooter.isBusy());
    }

    @Test
    public void opening_flywheelNepregatit_asteapta() {
        flywheelVel = 0;
        shooter.requestShot();
        loop(true);
        assertEquals(Shooter.State.OPENING, shooter.getState());
        assertTrue("gate-ul nu trebuie deschis", lastGatePos != GATE_OPEN);
    }

    @Test
    public void opening_turelaNepregatita_asteapta() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(false);
        assertEquals(Shooter.State.OPENING, shooter.getState());
    }

    @Test
    public void opening_totulGata_deschideGateSiTreceInFeeding() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);
        assertEquals(Shooter.State.FEEDING, shooter.getState());
        assertEquals(GATE_OPEN, lastGatePos, EPS);
    }

    @Test
    public void opening_timeout_inchideGateSiRevineInRunning() {
        shooter.requestShot();
        when(openTimer.milliseconds()).thenReturn(s.openTimeoutMs + 1);
        loop(true);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    // ---------- FEEDING ----------

    @Test
    public void feeding_gateNeconfirmat_asteapta() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);          // → FEEDING
        loop(true);
        loop(true);
        assertEquals(Shooter.State.FEEDING, shooter.getState());
    }

    @Test
    public void feeding_gateConfirmat_treceInShootingLaLoopulUrmator() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);          // → FEEDING
        gateFizicDeschis();
        loop(true);          // confirmă
        assertTrue(shooter.gateConfirmed);
        assertEquals(Shooter.State.FEEDING, shooter.getState()); // un loop în plus (vezi plan A4)
        loop(true);
        assertEquals(Shooter.State.SHOOTING, shooter.getState());
    }

    @Test
    public void feeding_gateLaMargineaTolerantei() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);
        gateVolts = GATE_OPEN_VOLTS + 0.15; // în afara toleranței de 0.1
        loop(true);
        assertFalse(shooter.gateConfirmed);
        gateVolts = GATE_OPEN_VOLTS + 0.05; // în toleranță
        loop(true);
        assertTrue(shooter.gateConfirmed);
    }

    @Test
    public void feeding_turelaNepregatita_nuConfirma() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);
        gateFizicDeschis();
        loop(false);
        assertFalse(shooter.gateConfirmed);
    }

    @Test
    public void feeding_timeout_inchideGateSiRevineInRunning() {
        flywheelLaViteza();
        shooter.requestShot();
        loop(true);          // → FEEDING, gate-ul fizic nu se deschide niciodată
        when(openTimer.milliseconds()).thenReturn(s.openTimeoutMs + 1);
        loop(true);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    // ---------- SHOOTING ----------

    @Test
    public void shooting_dupaShootTime_revineInRunningSiInchideGate() {
        ajungiInShooting();
        when(shootTimer.milliseconds()).thenReturn(s.shootTimeMs + 1);
        loop(true);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        loop(true);
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
        assertFalse(shooter.gateConfirmed);
    }

    @Test
    public void shooting_inainteDeShootTime_ramaneInShooting() {
        ajungiInShooting();
        when(shootTimer.milliseconds()).thenReturn(s.shootTimeMs - 1);
        loop(true);
        assertEquals(Shooter.State.SHOOTING, shooter.getState());
    }

    @Test
    public void shooting_turelaPierdeTinta_treceInPaused() {
        ajungiInShooting();
        loop(false);
        assertEquals(Shooter.State.PAUSED, shooter.getState());
        assertTrue(shooter.isBusy());
    }

    @Test
    public void shooting_requestShotIgnorat() {
        ajungiInShooting();
        shooter.requestShot();
        assertEquals(Shooter.State.SHOOTING, shooter.getState());
    }

    // ---------- PAUSED ----------

    @Test
    public void paused_dupaCancelTime_treceInOpeningCuGateInchis() {
        ajungiInShooting();
        loop(false);         // → PAUSED
        when(cancelTimer.milliseconds()).thenReturn(s.cancelTimeMs + 1);
        loop(false);
        assertEquals(Shooter.State.OPENING, shooter.getState());
        assertTrue(shooter.isBusy());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
        assertFalse("trebuie să reconfirme gate-ul", shooter.gateConfirmed);
        verify(openTimer, times(2)).reset(); // o dată la requestShot, o dată la reluare
    }

    @Test
    public void paused_reluarea_nuEAnulataDeTimeoutulDeLaPrimaDeschidere() {
        // openTimer-ul simulat: reset() îl aduce la 0
        final double[] openMs = {0};
        when(openTimer.milliseconds()).thenAnswer(inv -> openMs[0]);
        doAnswer(inv -> { openMs[0] = 0; return null; }).when(openTimer).reset();

        ajungiInShooting();
        openMs[0] = s.openTimeoutMs + 500;  // tragerea + pauza au durat mai mult decât openTimeoutMs
        loop(false);         // → PAUSED
        when(cancelTimer.milliseconds()).thenReturn(s.cancelTimeMs + 1);
        loop(false);         // → OPENING (openTimer resetat)
        loop(true);          // turela a revenit
        assertEquals("nu trebuie să dea timeout", Shooter.State.FEEDING, shooter.getState());
    }

    @Test
    public void paused_inainteDeCancelTime_ramaneInPaused() {
        ajungiInShooting();
        loop(false);
        when(cancelTimer.milliseconds()).thenReturn(s.cancelTimeMs - 1);
        loop(false);
        assertEquals(Shooter.State.PAUSED, shooter.getState());
    }

    @Test
    public void paused_inchideGateulImediat() {
        ajungiInShooting();
        loop(false);         // → PAUSED
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
        assertFalse(shooter.gateConfirmed);
        loop(false);         // rămâne închis cât stă în PAUSED
        assertEquals(Shooter.State.PAUSED, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    @Test
    public void paused_turelaIsiRevine_reiaTragereaPanaInShooting() {
        ajungiInShooting();
        loop(false);         // → PAUSED
        when(cancelTimer.milliseconds()).thenReturn(s.cancelTimeMs + 1);
        loop(true);          // → OPENING
        loop(true);          // turela + flywheel gata → redeschide gate-ul, FEEDING
        assertEquals(Shooter.State.FEEDING, shooter.getState());
        assertEquals(GATE_OPEN, lastGatePos, EPS);
        loop(true);          // gate-ul (fizic deschis) se confirmă
        assertTrue(shooter.gateConfirmed);
        loop(true);          // → SHOOTING, cu timp de tragere nou
        assertEquals(Shooter.State.SHOOTING, shooter.getState());
        verify(shootTimer, times(2)).reset();
    }

    @Test
    public void paused_turelaNuRevine_asteaptaInOpeningCuGateInchis() {
        ajungiInShooting();
        loop(false);         // → PAUSED
        when(cancelTimer.milliseconds()).thenReturn(s.cancelTimeMs + 1);
        loop(false);         // → OPENING
        loop(false);
        loop(false);
        assertEquals(Shooter.State.OPENING, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    @Test
    public void paused_turelaNuRevineLaTimp_renuntaSiRevineInRunning() {
        ajungiInShooting();
        loop(false);         // → PAUSED
        when(cancelTimer.milliseconds()).thenReturn(s.cancelTimeMs + 1);
        loop(false);         // → OPENING
        when(openTimer.milliseconds()).thenReturn(s.openTimeoutMs + 1);
        loop(false);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        assertFalse(shooter.isBusy());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    @Test
    public void paused_spinUp_anuleaza() {
        ajungiInShooting();
        loop(false);         // → PAUSED
        shooter.spinUp();    // butonul B
        loop(false);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    // ---------- STOPPED / spinUp ----------

    @Test
    public void stop_opresteMotorulSiInchideGate() {
        flywheelLaViteza();
        loop(true);
        shooter.stop();
        loop(true);
        assertEquals(Shooter.State.STOPPED, shooter.getState());
        assertEquals(0.0, lastMotorPower, EPS);
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    @Test
    public void spinUp_dinShooting_anuleazaSiInchideGate() {
        ajungiInShooting();
        shooter.spinUp();
        loop(true);
        assertEquals(Shooter.State.RUNNING, shooter.getState());
        assertEquals(GATE_CLOSED, lastGatePos, EPS);
    }

    @Test
    public void tragereCompleta_apoiAltaTragere() {
        ajungiInShooting();
        when(shootTimer.milliseconds()).thenReturn(s.shootTimeMs + 1);
        loop(true);          // → RUNNING
        gateVolts = 0.5;     // gate-ul fizic s-a închis
        loop(true);
        when(shootTimer.milliseconds()).thenReturn(0.0);
        ajungiInShooting();  // a doua tragere merge la fel
    }
}
