package org.firstinspires.ftc.teamcode.pedro.Systems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Drive.GlobalVars;

public class Intake {
   
   public  DcMotorEx intake;
   public  DcMotor transfer;
   public Servo servo;
   
   public double pozitieBlocat=0.4178;
   public double pozitieDeblocat=0.7167;

    public Intake(HardwareMap hardwareMap)
    {
        transfer = hardwareMap.get(DcMotor.class , "transfer");
//        servo=hardwareMap.get(Servo.class , "servo");
        intake =  hardwareMap.get(DcMotorEx.class , "in");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
//        servo.setPosition(pozitieDeblocat);
    }

    public void actIntake(GlobalVars.intake c)
    {
        switch (c)
        {
            case COLLECT:
                intake.setPower(1);
                break;
            case REVERSE:
                intake.setPower(-1);
                break;
            case STOP:
                intake.setPower(0);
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

    public void actServo(GlobalVars.servo c)
    {
        switch (c)
        {
            case BLOCK:
                servo.setPosition(pozitieBlocat);
                break;
            case UNBLOCK:
                servo.setPosition(pozitieDeblocat);
                break;
        }
    }


}
