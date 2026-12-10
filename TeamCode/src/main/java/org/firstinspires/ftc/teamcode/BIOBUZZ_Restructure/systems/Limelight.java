package org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.systems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.BIOBUZZ_Restructure.methods.Globals;

@Configurable
public class Limelight {
    public Limelight3A limelight;

    static int POLLEN_PIPELINE = 0;
    static int BLUE_APRIL_TAG_PIPELINE = 1;
    static int RED_APRIL_TAG_PIPELINE = 2;

    public Limelight(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        int pipeline = (Globals.alliance == Globals.Alliance.BLUE
                ? BLUE_APRIL_TAG_PIPELINE : RED_APRIL_TAG_PIPELINE
        );
        limelight.pipelineSwitch(pipeline); /// pipeline ///

        limelight.start(); /// !!! ///
    }

    public boolean checkApriltags(){
        LLResult result = limelight.getLatestResult();
        return (result != null && result.isValid() && !result.getFiducialResults().isEmpty());
    }

    public void shutdown(){
        limelight.shutdown();
    }
}