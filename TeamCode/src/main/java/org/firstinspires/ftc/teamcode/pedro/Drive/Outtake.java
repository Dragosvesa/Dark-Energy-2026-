package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Outtake {
    public DcMotorEx outtake;
    public int target=1692;

    public Outtake(HardwareMap hardwareMap)
    {
        outtake=hardwareMap.get(DcMotorEx.class, "out");
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void runOuttake(GlobalVars.outtake c){
        switch(c){
            case SHOOT:
                outtake.setVelocity(target);
                break;
            case STOP:
                outtake.setVelocity(0);
                break;
        }
    }
    public boolean isAtVelocity()
    {
        return outtake.getVelocity() >= target * 0.99;
    }

}
