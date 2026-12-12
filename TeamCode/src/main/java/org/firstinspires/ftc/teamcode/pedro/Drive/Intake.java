package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Intake {
   
   public  DcMotorEx intake1;
   public  DcMotor transfer;
//   public Servo servo;
   
   public double pozitieBlocat=0.9367;
   public double pozitieDeblocat=0.0961;

    public Intake(HardwareMap hardwareMap)
    {
        transfer = hardwareMap.get(DcMotor.class , "transfer");
//        servo=hardwareMap.get(Servo.class , "servo");
        intake1 =  hardwareMap.get(DcMotorEx.class , "in");
        intake1.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
//        servo.setPosition(pozitieDeblocat);

    }


    public void actIntake(GlobalVars.intake c)
    {
        switch (c)
        {
            case COLLECT:
//                servo.setPosition(pozitieDeblocat);
                intake1.setPower(1);
                break;
            case REVERSE:
//                servo.setPosition(pozitieDeblocat);
                intake1.setPower(-1);
                break;
            case STOP:
//                servo.setPosition(pozitieBlocat);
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
