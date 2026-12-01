package org.firstinspires.ftc.teamcode.methods;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.RobotMethods;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.Shooter;
import org.junit.Before;
import org.junit.Test;

/// FSM-ul robotului: ce face intake/transfer în fiecare stare și cum urmărește starea shooter-ului.
public class RobotMethodsTest {

    private IntakeTransfer it;
    private Shooter shooter;
    private RobotMethods rm;

    @Before
    public void setUp() {
        it = mock(IntakeTransfer.class);
        shooter = mock(Shooter.class);
        rm = new RobotMethods(it, shooter);
    }

    @Test
    public void start_esteDefaultSiOpresteIntake() {
        assertEquals(RobotMethods.RobotStates.DEFAULT, rm.robotState);
        rm.runStateMachine();
        verify(it).off();
    }

    @Test
    public void intake_colecteaza() {
        rm.robotState = RobotMethods.RobotStates.INTAKE;
        rm.runStateMachine();
        verify(it).collect();
    }

    @Test
    public void reverse_daInapoi() {
        rm.robotState = RobotMethods.RobotStates.REVERSE;
        rm.runStateMachine();
        verify(it).reverse();
    }

    @Test
    public void requestShoot_ceareTragereSiTreceInShoot() {
        rm.requestShoot();
        verify(shooter).requestShot();
        assertEquals(RobotMethods.RobotStates.SHOOT, rm.robotState);
    }

    @Test
    public void requestShoot_deDouaOri_ceareODataTragerea() {
        rm.requestShoot();
        rm.requestShoot();
        verify(shooter, times(1)).requestShot();
    }

    private void shootCuShooterIn(Shooter.State state) {
        rm.robotState = RobotMethods.RobotStates.SHOOT;
        when(shooter.getState()).thenReturn(state);
        rm.runStateMachine();
    }

    @Test
    public void shoot_shooterOpening_transferOprit() {
        shootCuShooterIn(Shooter.State.OPENING);
        verify(it).off();
        assertEquals(RobotMethods.RobotStates.SHOOT, rm.robotState);
    }

    @Test
    public void shoot_shooterFeeding_transferOprit() {
        shootCuShooterIn(Shooter.State.FEEDING);
        verify(it).off();
        assertEquals(RobotMethods.RobotStates.SHOOT, rm.robotState);
    }

    @Test
    public void shoot_shooterShooting_transferulImpingeBilele() {
        shootCuShooterIn(Shooter.State.SHOOTING);
        verify(it).shoot();
    }

    @Test
    public void shoot_shooterPaused_cancelShoot() {
        shootCuShooterIn(Shooter.State.PAUSED);
        verify(it).cancelShoot();
        assertEquals(RobotMethods.RobotStates.SHOOT, rm.robotState);
    }

    @Test
    public void shoot_shooterRunning_tragereTerminata_treceInIntake() {
        shootCuShooterIn(Shooter.State.RUNNING);
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
    }

    @Test
    public void shoot_shooterStopped_treceInIntake() {
        shootCuShooterIn(Shooter.State.STOPPED);
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
    }

    @Test
    public void cancelShoot_shooterSpinUpSiRobotInIntake() {
        rm.requestShoot();
        rm.cancelShoot();
        verify(shooter).spinUp();
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
    }
}
