package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.auto.A3_failsafe;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.AutoCommands;
import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems.Limelight;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class A3_failsafe_Paths {

    public static Pose 
    startPose,
    collectgarden,
    shootgarden,
    shootgardenControl1,
    collectflower1Start,
    collectflower1,
    shootflower1Start,
    shootflower1,
    collectflower2p1,
    collectflower2p1Control1,
    collectflower2p2Start,
    collectflower2p2,
    shootflower2Start,
    shootflower2,
    collectalliancepreload,
    collectalliancepreloadControl1,
    collectalliancepreloadControl2,
    shootalliancepreload,
    park,
    parkControl1,
    shootflowerfailsafe,
    shootflowerfailsafeControl1,
    shootflowerfailsafeControl2,
    park1failsafeStart,
    park1failsafe,
    park1failsafeControl1,
    park1failsafeControl2,
    park1failsafeControl3,
    park2failsafeStart,
    park2failsafe;

    

    public static void buildPoses() {
        PoseFactory poseFactory = PoseFactory.degrees();

        ///auto 3 tip uri
        startPose = poseFactory.of(38, 8.5, 180);
        collectgarden = poseFactory.of(6.5, 8, 181);
        shootgarden = poseFactory.of(48, 118, -124.1597);
        shootgardenControl1 = poseFactory.of(29, 90, 0);
        collectflower1Start = poseFactory.of(48, 118, 90);
        collectflower1 = poseFactory.of(48, 130, 90);
        shootflower1Start = poseFactory.of(48, 130, 90);
        shootflower1 = poseFactory.of(47.2023, 118.2111, 90);
        collectflower2p1 = poseFactory.of(23, 46, 83.6598);
        collectflower2p1Control1 = poseFactory.of(28, 91, 0);
        collectflower2p2Start = poseFactory.of(23, 46, 180);
        collectflower2p2 = poseFactory.of(11, 47, 180);
        shootflower2Start = poseFactory.of(11, 47, 180);
        shootflower2 = poseFactory.of(39.1535, 23.1076, 80);
        //////////////////////////////////////////////////
        ///                 DETECTIE HIVE              ///
        //////////////////////////////////////////////////


        ///daca e jos facem restul de auto
        collectalliancepreload = poseFactory.of(7.5, 96.9604, 92.8394);
        collectalliancepreloadControl1 = poseFactory.of(7, 70.7478, 0);
        collectalliancepreloadControl2 = poseFactory.of(9.6257, 54.1016, 0);
        shootalliancepreload = poseFactory.of(37.3952, 23.3033, 111.7561);
        park = poseFactory.of(13.6833, 94.0291, 91.5892);
        parkControl1 = poseFactory.of(14.9548, 48.1994, 0);

        ////////////////////////////////////////////
        ///                 FAILSAFE             ///
        ////////////////////////////////////////////
        ///daca nu e jos hive-ul facem facem 2 tip uri si ne parcam

        shootflowerfailsafe = poseFactory.of(46.2925, 117.8417, 35.1084);
        shootflowerfailsafeControl1 = poseFactory.of(28.0337, 45.6854, 0);
        shootflowerfailsafeControl2 = poseFactory.of(28.8864, 105.6047, 0);
        park1failsafeStart = poseFactory.of(46.2925, 117.8417, 90);
        park1failsafe = poseFactory.of(8, 94, 90);
        park1failsafeControl1 = poseFactory.of(27.2832, 99.9064, 0);
        park1failsafeControl2 = poseFactory.of(23.2292, 51.9638, 0);
        park1failsafeControl3 = poseFactory.of(5, 61.0624, 0);
        park2failsafeStart = poseFactory.of(8, 94, 90);
        park2failsafe = poseFactory.of(12, 94, 90);
    }

    public static Path collectgarden() {
        return Paths.line(startPose, collectgarden).linear(startPose, collectgarden).with(Constants.foresightConfig.maxPathSpeed.at(0.3));
    }

    public static Path shootgarden() {
        return Paths.curve(collectgarden, shootgardenControl1, shootgarden).reverseTangent();
    }

    public static Path collectflower1() {
        return Paths.line(collectflower1Start, collectflower1).linear(collectflower1Start, collectflower1);
    }

    public static Path shootflower1() {
        return Paths.line(shootflower1Start, shootflower1).linear(shootflower1Start, shootflower1);
    }

    public static Path collectflower2p1() {
        return Paths.curve(shootflower1, collectflower2p1Control1, collectflower2p1).reverseTangent();
    }

    public static Path collectflower2p2() {
        return Paths.line(collectflower2p2Start, collectflower2p2).linear(collectflower2p2Start, collectflower2p2);
    }

    public static Path shootflower2() {
        return Paths.line(shootflower2Start, shootflower2).linear(shootflower2Start, shootflower2);
    }
    //////////////////////////////////////////////////
    ///                 DETECTIE HIVE              ///
    //////////////////////////////////////////////////


    ///daca e jos facem restul de auto
    public static Path collectalliancepreload() {
        return Paths.curve(shootflower2, collectalliancepreloadControl1, collectalliancepreloadControl2, collectalliancepreload).tangent().with(Constants.foresightConfig.maxPathSpeed.at(0.7));
    }

    public static Path shootalliancepreload() {
        return Paths.line(collectalliancepreload, shootalliancepreload).reverseTangent();
    }

    public static Path park() {
        return Paths.curve(shootalliancepreload, parkControl1, park).tangent();
    }

    
    //////////////////////////////////////////////////
    ///                 FAILSAFE paths             ///
    //////////////////////////////////////////////////
    
    ///daca hive ul nu e jos facem 2 tipuri de auto si ne parcam
    public static Path shootflowerfailsafe() {
        return Paths.curve(shootflower2, shootflowerfailsafeControl1, shootflowerfailsafeControl2, shootflowerfailsafe).tangent();
    }

    public static Path park1failsafe() {
        return Paths.curve(park1failsafeStart, park1failsafeControl1, park1failsafeControl2, park1failsafeControl3, park1failsafe).linear(park1failsafeStart, park1failsafe);
    }

    public static Path park2failsafe() {
        return Paths.line(park2failsafeStart, park2failsafe).linear(park2failsafeStart, park2failsafe);
    }

    public static Command update(Limelight limelight) {
        return sequential(
                // preload shoot
                AutoCommands.shooterOffset(20),
                AutoCommands.turretOffset(3),
                AutoCommands.start(1800),
                AutoCommands.shoot(),
                //collect garden
                AutoCommands.collectWithFailsafe(collectgarden(), false, 3100, 3300),
                AutoCommands.goTo(shootgarden()),
                AutoCommands.shooterOffset(0),
                //shoot garden
                AutoCommands.turretOffset(-1),
                AutoCommands.shooterOffset(-8),
                AutoCommands.shoot(),
                //collect flower
                AutoCommands.collectWithFailsafe(collectflower1(), true, 2700, 2900),
                AutoCommands.goTo(shootflower1()),
                AutoCommands.turretOffset(-6),
                //shoot flower
                AutoCommands.shoot(),
                //collect flower2
                ///de adaugat si testat reverse
                ///AutoCommands.setState(RobotMethods.RobotStates.REVERSE),
                AutoCommands.goTo(collectflower2p1()),
                AutoCommands.collectWithFailsafe(collectflower2p2(), true, 3000, 3200),
                //AutoCommands.rampaUp(),///de pus sa nu se ridice rampa instant
                AutoCommands.turretOffset(-9),
                AutoCommands.goTo(shootflower2()),
                AutoCommands.detectHive(limelight, 1000),
                conditional(AutoCommands::hiveDetected, trueCommand(), falseCommand())
        );




    }
    public static Command trueCommand() {
        return sequential(
                AutoCommands.shoot(),
                AutoCommands.collectWithFailsafe(collectalliancepreload(), false, 3300, 3500),
                AutoCommands.goTo(shootalliancepreload()),
                AutoCommands.shoot(),
                AutoCommands.goTo(park())
        );
    }
    public static Command falseCommand() {
        return sequential(
                AutoCommands.goTo(shootflowerfailsafe()),
                AutoCommands.shooterOffset(+12),
                AutoCommands.turretOffset(-1),
                AutoCommands.shoot(),
                // AutoCommands.goTo(park1failsafe()),
                AutoCommands.goTo(park2failsafe())
        );
    }
}