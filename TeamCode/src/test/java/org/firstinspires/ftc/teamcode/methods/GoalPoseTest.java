package org.firstinspires.ftc.teamcode.methods;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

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
