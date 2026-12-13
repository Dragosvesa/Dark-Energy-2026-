package org.firstinspires.ftc.teamcode.pedro.Drive;
import static java.lang.Math.abs;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Drive final" , group = "TeleOp")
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
                -gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );
        follower.update();
        gamepad();
        telemetry.addData("velocitate: " , outtake.outtake.getVelocity());
        telemetry.addData("target: " , outtake.target);
    }

    public void gamepad()
    {

        if (gamepad1.right_trigger>0) intake.actIntake(GlobalVars.intake.COLLECT);
        else intake.actIntake(GlobalVars.intake.STOP);
        
        if (gamepad1.b && !lastB)
        {
            ToggleOut = !ToggleOut;

            if (ToggleOut) actSystems(GlobalVars.systems.OUTTAKE , GlobalVars.action.START);
            else {actSystems(GlobalVars.systems.TRANSFER , GlobalVars.action.STOP);actSystems(GlobalVars.systems.OUTTAKE, GlobalVars.action.STOP);}
        }
        if(outtake.isAtVelocity()) actSystems(GlobalVars.systems.TRANSFER , GlobalVars.action.START);
        lastB = gamepad1.b;
        
        if(gamepad1.left_trigger>0)
            outtake.target+=1;

    }
    
    public void actSystems(GlobalVars.systems s , GlobalVars.action a)
    {
        switch (s)
        {
            case INTAKE:
                if(a==GlobalVars.action.START) intake.actIntake(GlobalVars.intake.COLLECT);
                else  intake.actIntake(GlobalVars.intake.STOP);
                break;
                
            case TRANSFER:
                if(a==GlobalVars.action.START) intake.actTransfer(GlobalVars.transfer.START);
                else  intake.actTransfer(GlobalVars.transfer.STOP);
                break;
                
            case OUTTAKE:
                if(a==GlobalVars.action.START) outtake.runOuttake(GlobalVars.outtake.SHOOT);
                else {intake.actTransfer(GlobalVars.transfer.STOP);
                    outtake.runOuttake(GlobalVars.outtake.STOP);}
                break;
        }
    }
    
}
