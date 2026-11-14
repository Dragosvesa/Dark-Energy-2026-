package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Intake {
   public  DcMotorEx intake1;
   public  DcMotor transfer;

    public Intake(HardwareMap hardwareMap)
    {
//        transfer = hardwareMap.get(DcMotor.class , "transfer");
        intake1 =  hardwareMap.get(DcMotorEx.class , "in");
        intake1.setDirection(DcMotorSimple.Direction.REVERSE);
    }


    public void actIntake(GlobalVars.intake c)
    {
        switch (c)
        {
            case COLLECT:
                intake1.setPower(1);
                break;
            case REVERSE:
                intake1.setPower(-1);
                break;
            case STOP:
                intake1.setPower(0);
                break;
        }
    }

    public void actTransfer(GlobalVars.transfer c)
    {
        switch (c)
        {
            case START:
                transfer.setPower(1);
                break;
            case STOP:
                transfer.setPower(0);
                break;
            case REVERSE:
                transfer.setPower(-1);
        }
    }



}
