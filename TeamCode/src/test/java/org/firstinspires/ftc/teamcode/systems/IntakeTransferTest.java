package org.firstinspires.ftc.teamcode.systems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.junit.Before;
import org.junit.Test;

/// Puterile intake/transfer pe fiecare comandă și starea rampei.
public class IntakeTransferTest {

    private static final double EPS = 1e-9;

    private IntakeTransfer it;
    private double intakePow = Double.NaN, transferPow = Double.NaN, rampaPos = Double.NaN;

    @Before
    public void setUp() {
        DcMotorEx intake = mock(DcMotorEx.class), transfer = mock(DcMotorEx.class);
        Servo rampa = mock(Servo.class);
        doAnswer(inv -> { intakePow = inv.getArgument(0); return null; }).when(intake).setPower(anyDouble());
        doAnswer(inv -> { transferPow = inv.getArgument(0); return null; }).when(transfer).setPower(anyDouble());
        doAnswer(inv -> { rampaPos = inv.getArgument(0); return null; }).when(rampa).setPosition(anyDouble());

        HardwareMap hw = mock(HardwareMap.class);
        when(hw.get(DcMotorEx.class, "MINT")).thenReturn(intake);
        when(hw.get(DcMotorEx.class, "MTR")).thenReturn(transfer);
        when(hw.get(Servo.class, "Rampa")).thenReturn(rampa);

        it = new IntakeTransfer(hw);
    }

    @Test
    public void collect() {
        it.collect();
        assertEquals(IntakeTransfer.powIntake, intakePow, EPS);
        assertEquals(IntakeTransfer.powTransferCollect, transferPow, EPS);
    }

    @Test
    public void off_dupaCollect() {
        it.collect();
        it.off();
        assertEquals(0.0, intakePow, EPS);
        assertEquals(0.0, transferPow, EPS);
    }

    @Test
    public void reverse() {
        it.reverse();
        assertEquals(IntakeTransfer.powReverse, intakePow, EPS);
        assertEquals(IntakeTransfer.powReverse, transferPow, EPS);
    }

    @Test
    public void shoot() {
        it.shoot();
        assertEquals(IntakeTransfer.powIntake, intakePow, EPS);
        assertEquals(IntakeTransfer.powTransferShoot, transferPow, EPS);
    }

    @Test
    public void cancelShoot_intakeIncetTransferOprit() {
        it.shoot();
        it.cancelShoot();
        assertEquals(IntakeTransfer.powIntakeCancel, intakePow, EPS);
        assertEquals(0.0, transferPow, EPS);
    }

    @Test
    public void rampa_josSiSus() {
        it.rampaDown();
        assertTrue(it.flower);
        assertEquals(IntakeTransfer.posRampaJos, rampaPos, EPS);
        it.rampaUp();
        assertFalse(it.flower);
        assertEquals(IntakeTransfer.posRampaSus, rampaPos, EPS);
    }
}
