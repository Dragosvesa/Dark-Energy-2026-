package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Drive finaaaal" , group = "TeleOp")
public class Drive extends OpMode {


    public Follower follower;
    public Intake intake;
    public Outtake outtake;
    boolean ToggleOut = false, lastB = false, lastRT = false;

    ElapsedTime timer = new ElapsedTime();

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        intake = new Intake(hardwareMap);
        outtake = new Outtake(hardwareMap);
    }

    @Override
    public void start() {
        follower.update();
    }

    @Override
    public void loop() {
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );
        follower.update();
        gamepad();
        telemetry.addData("velocitate: ", outtake.outtake.getVelocity());
        telemetry.addData("target: ", outtake.target);
        telemetry.addData("servo: ", intake.servo.getPosition());
    }

    public void gamepad() {

        if (gamepad1.right_trigger > 0)
        {
            if (!lastRT)
                timer.reset();

            intake.actServo(GlobalVars.servo.UNBLOCK);

            if (timer.milliseconds() >= 200)
               intake.actIntake(GlobalVars.intake.COLLECT);
        }
        else
        {
            if(lastRT)
                timer.reset();

            intake.actIntake(GlobalVars.intake.STOP);

            if(timer.milliseconds()>=200)
                intake.actServo(GlobalVars.servo.BLOCK);
        }


        if(gamepad1.b &&!lastB)
        {
            ToggleOut = !ToggleOut;

             if (ToggleOut)
                 outtake.runOuttake(GlobalVars.outtake.SHOOT);
            else
             {
                outtake.runOuttake(GlobalVars.outtake.STOP);
                intake.actTransfer(GlobalVars.transfer.STOP);
             }
        }
        if(ToggleOut &&outtake.isAtVelocity())
            intake.actTransfer(GlobalVars.transfer.START);

        lastB =gamepad1.b;
        lastRT =gamepad1.right_trigger>0;
    }


}
