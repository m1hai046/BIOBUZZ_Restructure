package org.firstinspires.ftc.teamcode.methods;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.KeyMaps;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.PoseStorage;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.RobotMethods;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.roboti.MiniDash;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.shooter.Shooter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/// Butoanele G1: apăsare = un singur eveniment (rising edge), blocările cât trage, B, rampa, failsafe, reset pose.
public class KeyMapsTest {

    private MiniDash robot;
    private RobotMethods rm;
    private Shooter shooter;
    private IntakeTransfer it;
    private KeyMaps keyMaps;
    private Gamepad g1, g2;

    @Before
    public void setUp() {
        Globals.FAILSAFE_MODE = false;

        shooter = mock(Shooter.class);
        it = mock(IntakeTransfer.class);
        rm = new RobotMethods(it, shooter);

        robot = mock(MiniDash.class);
        robot.robotMethods = rm;
        robot.intakeTransfer = it;
        robot.follower = mock(Follower.class);

        keyMaps = new KeyMaps(robot);
        g1 = new Gamepad();
        g2 = new Gamepad();
    }

    @After
    public void tearDown() {
        Globals.FAILSAFE_MODE = false;
    }

    private void loop() {
        keyMaps.handleControls(g1, g2);
    }

    /// apasă și ține un loop, apoi eliberează un loop
    private void tap(Runnable press, Runnable release) {
        press.run();
        loop();
        release.run();
        loop();
    }

    // ---------- intake / reverse ----------

    @Test
    public void rb_pornesteSiOpresteIntake() {
        tap(() -> g1.right_bumper = true, () -> g1.right_bumper = false);
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
        tap(() -> g1.right_bumper = true, () -> g1.right_bumper = false);
        assertEquals(RobotMethods.RobotStates.DEFAULT, rm.robotState);
    }

    @Test
    public void rb_tinutApasat_comutaODataSingura() {
        g1.right_bumper = true;
        loop();
        loop();
        loop();
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
    }

    @Test
    public void lb_pornesteSiOpresteReverse() {
        tap(() -> g1.left_bumper = true, () -> g1.left_bumper = false);
        assertEquals(RobotMethods.RobotStates.REVERSE, rm.robotState);
        tap(() -> g1.left_bumper = true, () -> g1.left_bumper = false);
        assertEquals(RobotMethods.RobotStates.DEFAULT, rm.robotState);
    }

    @Test
    public void rbSiLb_suntBlocateCatTrage() {
        rm.robotState = RobotMethods.RobotStates.SHOOT;
        tap(() -> g1.right_bumper = true, () -> g1.right_bumper = false);
        tap(() -> g1.left_bumper = true, () -> g1.left_bumper = false);
        assertEquals(RobotMethods.RobotStates.SHOOT, rm.robotState);
    }

    // ---------- shoot ----------

    @Test
    public void rt_ceareTragere() {
        tap(() -> g1.right_trigger = 1f, () -> g1.right_trigger = 0f);
        verify(shooter).requestShot();
        assertEquals(RobotMethods.RobotStates.SHOOT, rm.robotState);
    }

    @Test
    public void rt_subPrag_nuFaceNimic() {
        tap(() -> g1.right_trigger = 0.3f, () -> g1.right_trigger = 0f);
        verify(shooter, never()).requestShot();
    }

    @Test
    public void rt_tinutApasat_ceareODataSingura() {
        g1.right_trigger = 1f;
        loop();
        rm.robotState = RobotMethods.RobotStates.INTAKE; // chiar dacă tragerea s-a terminat între timp
        loop();
        loop();
        verify(shooter, times(1)).requestShot();
    }

    // ---------- B (anulare) ----------

    @Test
    public void b_inTimpulTragerii_anuleaza() {
        tap(() -> g1.right_trigger = 1f, () -> g1.right_trigger = 0f);
        tap(() -> g1.b = true, () -> g1.b = false);
        verify(shooter).spinUp();
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
    }

    @Test
    public void b_candNuTrage_nuSchimbaStarea() {
        for (RobotMethods.RobotStates st : new RobotMethods.RobotStates[]{
                RobotMethods.RobotStates.DEFAULT, RobotMethods.RobotStates.INTAKE, RobotMethods.RobotStates.REVERSE}) {
            rm.robotState = st;
            tap(() -> g1.b = true, () -> g1.b = false);
            assertEquals(st, rm.robotState);
        }
        verify(shooter, never()).spinUp();
    }

    // ---------- rampa ----------

    @Test
    public void lt_rampaJosCandESus() {
        it.flower = false;
        tap(() -> g1.left_trigger = 1f, () -> g1.left_trigger = 0f);
        verify(it).rampaDown();
    }

    @Test
    public void lt_rampaSusCandEJos() {
        it.flower = true;
        tap(() -> g1.left_trigger = 1f, () -> g1.left_trigger = 0f);
        verify(it).rampaUp();
    }

    // ---------- failsafe / reset ----------

    @Test
    public void touchpad_comutaFailsafe() {
        tap(() -> g1.touchpad = true, () -> g1.touchpad = false);
        assertTrue(Globals.FAILSAFE_MODE);
        tap(() -> g1.touchpad = true, () -> g1.touchpad = false);
        assertFalse(Globals.FAILSAFE_MODE);
    }

    @Test
    public void dpadDown_reseteazaPozitia() {
        tap(() -> g1.dpad_down = true, () -> g1.dpad_down = false);
        verify(robot.follower).setPose(PoseStorage.resetPose);
    }

    // ---------- rumble ----------

    /// gamepad real cu rumble simulat: isRumbling() îl controlăm noi, rumble() nu trimite nimic
    private Gamepad gamepadCuRumble(boolean[] rumbling) {
        Gamepad g = spy(new Gamepad());
        doAnswer(inv -> rumbling[0]).when(g).isRumbling();
        doNothing().when(g).rumble(anyInt());
        return g;
    }

    @Test
    public void intake_daRumbleDoarCandNuVibreazaDeja() {
        boolean[] rumbling = {false};
        Gamepad g = gamepadCuRumble(rumbling);
        rm.robotState = RobotMethods.RobotStates.INTAKE;

        keyMaps.handleControls(g, g2);
        verify(g, times(1)).rumble(anyInt());

        rumbling[0] = true;                       // pulsul încă rulează → nu trimite alte comenzi
        for (int i = 0; i < 50; i++) keyMaps.handleControls(g, g2);
        verify(g, times(1)).rumble(anyInt());

        rumbling[0] = false;                      // pulsul s-a terminat → următorul
        keyMaps.handleControls(g, g2);
        verify(g, times(2)).rumble(anyInt());
    }

    @Test
    public void inAfaraIntake_nuDaRumble() {
        boolean[] rumbling = {false};
        Gamepad g = gamepadCuRumble(rumbling);
        for (RobotMethods.RobotStates st : new RobotMethods.RobotStates[]{
                RobotMethods.RobotStates.DEFAULT, RobotMethods.RobotStates.REVERSE, RobotMethods.RobotStates.SHOOT}) {
            rm.robotState = st;
            keyMaps.handleControls(g, g2);
        }
        verify(g, never()).rumble(anyInt());
    }

    @Test
    public void intakePornitDinButon_daRumbleInAcelasiLoop() {
        boolean[] rumbling = {false};
        Gamepad g = gamepadCuRumble(rumbling);
        g.right_bumper = true;                    // RB → INTAKE
        keyMaps.handleControls(g, g2);
        assertEquals(RobotMethods.RobotStates.INTAKE, rm.robotState);
        verify(g, times(1)).rumble(anyInt());
    }
}
