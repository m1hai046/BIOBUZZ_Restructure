package org.firstinspires.ftc.teamcode.methods;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.GoalPose;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/// Matematica pentru goal: ce goal se alege, distanța și unghiul relativ (fără hardware).
public class GoalPoseTest {

    private static final double EPS = 1e-6;

    @Test
    public void getGoal_subMidLine_alegeGoalulInferior() {
        assertSame(GoalPose.infGoal, GoalPose.getGoal(GoalPose.midLine - 1));
    }

    @Test
    public void getGoal_pesteMidLine_alegeGoalulSuperior() {
        assertSame(GoalPose.supGoal, GoalPose.getGoal(GoalPose.midLine + 1));
    }

    @Test
    public void getGoal_exactPeMidLine_alegeGoalulSuperior() {
        assertSame(GoalPose.supGoal, GoalPose.getGoal(GoalPose.midLine));
    }

    @Test
    public void distanta_faraOffset() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        // 10 inch sub goal
        assertEquals(10.0, GoalPose.getDistanceFromGoal(gx, gy - 10, 0, 0), EPS);
    }

    @Test
    public void distanta_offsetulMutaShooterulPeDirectiaHeadingului() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        // robot la 12 sub goal, cu fața spre goal (90°), shooter 2 inch în față → 10 inch
        assertEquals(10.0, GoalPose.getDistanceFromGoal(gx, gy - 12, Math.PI / 2, 2), EPS);
        // offset negativ (shooter în spate) → 14 inch
        assertEquals(14.0, GoalPose.getDistanceFromGoal(gx, gy - 12, Math.PI / 2, -2), EPS);
    }

    @Test
    public void unghi_goalDrepInFata_esteZero() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        assertEquals(0.0, GoalPose.getAngleFromGoalDeg(gx - 10, gy, 0, 0), EPS);
    }

    @Test
    public void unghi_goalInStanga_estePlus90() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        // robotul se uită spre -Y (heading -90°), goal-ul e pe +X → e în stânga lui (CCW pozitiv): 0 - (-90) = +90
        assertEquals(90.0, GoalPose.getAngleFromGoalDeg(gx - 10, gy, -Math.PI / 2, 0), EPS);
    }

    @Test
    public void unghi_goalInDreapta_esteMinus90() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        assertEquals(-90.0, GoalPose.getAngleFromGoalDeg(gx - 10, gy, Math.PI / 2, 0), EPS);
    }

    @Test
    public void unghi_goalInSpate_este180InModul() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        double a = GoalPose.getAngleFromGoalDeg(gx + 10, gy, 0, 0);
        assertEquals(180.0, Math.abs(a), EPS);
    }

    @Test
    public void unghi_headingNenormalizat_daAcelasiRezultat() {
        double gx = GoalPose.infGoal.x(), gy = GoalPose.infGoal.y();
        double a1 = GoalPose.getAngleFromGoalDeg(gx - 10, gy, Math.PI / 2, 0);
        double a2 = GoalPose.getAngleFromGoalDeg(gx - 10, gy, Math.PI / 2 + 4 * Math.PI, 0);
        assertEquals(a1, a2, EPS);
    }

    // ---------------- AIM SHIFT (hive offset) ----------------
    // shift = aimGain * (goalDepth / 2) * lateral / max(|dy|, 1), limitat la ±maxAimShift

    private double savedDepth, savedGain, savedMax;

    @Before
    public void salveazaSetarileAim() {
        savedDepth = GoalPose.goalDepth;
        savedGain = GoalPose.aimGain;
        savedMax = GoalPose.maxAimShift;
    }

    @After
    public void restaureazaSetarileAim() {
        GoalPose.goalDepth = savedDepth;
        GoalPose.aimGain = savedGain;
        GoalPose.maxAimShift = savedMax;
    }

    private static double halfDepth() {
        return GoalPose.aimGain * GoalPose.goalDepth / 2.0;
    }

    @Test
    public void aimShift_dinFataGoalului_esteZero() {
        Pose g = GoalPose.infGoal;
        assertEquals(0.0, GoalPose.getAimShift(g.x(), g.y() - 30, g), EPS);
    }

    @Test
    public void aimShift_dinDreapta_estePozitivSiProportional() {
        Pose g = GoalPose.infGoal;
        // 4 inch lateral, 20 inch pe y → 6.02 * 4 / 20
        assertEquals(halfDepth() * 4 / 20, GoalPose.getAimShift(g.x() + 4, g.y() - 20, g), EPS);
    }

    @Test
    public void aimShift_dinStanga_esteNegativSiSimetric() {
        Pose g = GoalPose.infGoal;
        double dreapta = GoalPose.getAimShift(g.x() + 4, g.y() - 20, g);
        double stanga = GoalPose.getAimShift(g.x() - 4, g.y() - 20, g);
        assertTrue(stanga < 0);
        assertEquals(-dreapta, stanga, EPS);
    }

    @Test
    public void aimShift_deasupraSauDedesubt_daAcelasiRezultat() {
        Pose g = GoalPose.infGoal;
        assertEquals(GoalPose.getAimShift(g.x() + 4, g.y() - 20, g),
                GoalPose.getAimShift(g.x() + 4, g.y() + 20, g), EPS);
    }

    @Test
    public void aimShift_foarteLateral_esteLimitatLaMaxAimShift() {
        Pose g = GoalPose.infGoal;
        assertEquals(GoalPose.maxAimShift, GoalPose.getAimShift(g.x() + 50, g.y() - 10, g), EPS);
        assertEquals(-GoalPose.maxAimShift, GoalPose.getAimShift(g.x() - 50, g.y() - 10, g), EPS);
    }

    @Test
    public void aimShift_laAcelasiY_forwardMinimEste1() {
        Pose g = GoalPose.infGoal;
        // dy = 0 → forward = 1 (fără împărțire la 0): 6.02 * 1 / 1 = 6.02 < 8
        assertEquals(halfDepth(), GoalPose.getAimShift(g.x() + 1, g.y(), g), EPS);
    }

    @Test
    public void aimShift_respectaSetarileDinPanels() {
        Pose g = GoalPose.infGoal;
        GoalPose.aimGain = 0;
        assertEquals(0.0, GoalPose.getAimShift(g.x() + 4, g.y() - 20, g), EPS);
        GoalPose.aimGain = 1;
        GoalPose.maxAimShift = 0.5;
        assertEquals(0.5, GoalPose.getAimShift(g.x() + 4, g.y() - 20, g), EPS);
    }

    @Test
    public void distanta_seMasoaraPanaLaPunctulMutat() {
        Pose g = GoalPose.infGoal;
        double sx = g.x() + 4, sy = g.y() - 20;
        double aimX = g.x() + halfDepth() * 4 / 20;
        assertEquals(Math.hypot(aimX - sx, g.y() - sy), GoalPose.getDistanceFromGoal(sx, sy, 0, 0), EPS);
    }

    @Test
    public void unghi_tintesteSprePunctulMutat() {
        Pose g = GoalPose.infGoal;
        double sx = g.x() + 4, sy = g.y() - 20;
        double aimX = g.x() + halfDepth() * 4 / 20;
        // robot cu fața spre +Y (90°) → unghiul spre punctul mutat, relativ la heading
        double asteptat = Math.toDegrees(Math.atan2(g.y() - sy, aimX - sx)) - 90.0;
        assertEquals(asteptat, GoalPose.getAngleFromGoalDeg(sx, sy, Math.PI / 2, 0), EPS);
        // punctul mutat e mai aproape de robot decât centrul → unghiul e mai mic decât spre centru
        double spreCentru = Math.toDegrees(Math.atan2(g.y() - sy, g.x() - sx)) - 90.0;
        assertTrue(Math.abs(asteptat) < Math.abs(spreCentru));
    }

    @Test
    public void unghi_rezultatulEsteMereuIntreMinus180Si180() {
        for (double h = -10; h <= 10; h += 0.37) {
            double a = GoalPose.getAngleFromGoalDeg(20, 30, h, -1.811);
            if (a < -180.0 - EPS || a > 180.0 + EPS) {
                throw new AssertionError("unghi in afara intervalului: " + a + " la heading " + h);
            }
        }
    }
}
