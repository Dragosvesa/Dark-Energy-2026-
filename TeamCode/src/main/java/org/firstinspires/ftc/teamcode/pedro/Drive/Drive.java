package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.internal.camera.delegating.DelegatingCaptureSequence;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Drive" , group = "TeleOp")
public class Drive extends OpMode {


    public Follower follower;
    public Intake intake;
    public Outtake outtake;
    boolean ToggleOut = false, lastB = false;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        intake = new Intake(hardwareMap);
        outtake = new Outtake(hardwareMap);

    }

    @Override
    public void start()
    {
        follower.update();
    }

    @Override
    public void loop() {
        follower.manual(
                -gamepad1.left_stick_y,
                gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );
        follower.update();
        gamepad();
    }

    public void gamepad()
    {

        if (gamepad1.cross)
            intake.actIntake(GlobalVars.intake.COLLECT);
        else
            intake.actIntake(GlobalVars.intake.STOP);
        
        // --- TOGGLE PENTRU OUTTAKE (Butonul B) ---
        if (gamepad1.b && !lastB)
        {
            ToggleOut = !ToggleOut;

            if (ToggleOut)
            {
                intake.actTransfer(GlobalVars.transfer.START);
                outtake.runOuttake(GlobalVars.outtake.SHOOT); 
            }
            else
            {
                intake.actTransfer(GlobalVars.transfer.STOP);
                outtake.runOuttake(GlobalVars.outtake.STOP);
            }
                
        }
        
        // Salvăm starea anterioară a butoanelor (FOARTE IMPORTANT pentru toggle)
        lastB = gamepad1.b;
        // --- TOGGLE PENTRU OUTTAKE (Butonul B) ---

    }
    
}
