package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.bylazar.gamepad.PanelsGamepad;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.Systems.Intake;
import org.firstinspires.ftc.teamcode.pedro.Systems.Outtake;

// DOAR PENTRU ANTRENAMENT: in meci folositi Drive. Regula R704 interzice Panels
// si laptopul conectat la robot in timpul meciului.
@TeleOp(name = "Drive Panels" , group = "TeleOp")
public class DrivePanels extends OpMode {

    public Follower follower;
    public Intake intake;
    public Outtake outtake;
    boolean ToggleOut = false, lastB = false;

    // Controllerul de pe laptop (Panels) combinat cu cel din Driver Station
    private Gamepad g1;

    private TelemetryManager panels;

    @Override
    public void init() {
        panels = PanelsTelemetry.INSTANCE.getTelemetry();
        follower = Constants.create(hardwareMap);
        intake = new Intake(hardwareMap);
        outtake = new Outtake(hardwareMap);
    }

    @Override

    public void start() {
        follower.update();
    }

    @Override
    public void loop()
    {
        g1 = PanelsGamepad.INSTANCE.getFirstManager().asCombinedFTCGamepad(gamepad1);

        follower.manual(
                -g1.left_stick_y,
                -g1.left_stick_x,
                -g1.right_stick_x
        );
        follower.update();
        gamepad();
        outtake.update();

        // Apar si in Panels (Telemetry + Graph) si pe Driver Station
        Pose pozitie = follower.pose();
        panels.addData("X (inch)", pozitie.x());
        panels.addData("Y (inch)", pozitie.y());
        panels.addData("Unghi (grade)", Math.toDegrees(pozitie.heading()));
        panels.addData("vel", outtake.velocity);
        panels.addData("target", outtake.getTargetVelocity());
        panels.addData("power", outtake.getPower());
        panels.update(telemetry);
    }

    public void gamepad() {

        if (g1.right_trigger > 0)
            intake.actIntake(GlobalVars.intake.COLLECT);
        else if(g1.left_trigger>0)
           intake.actIntake(GlobalVars.intake.REVERSE);
        else
            intake.actIntake(GlobalVars.intake.STOP);

        if(g1.b &&!lastB)
        {
            ToggleOut = !ToggleOut;

            if (!ToggleOut)
            {
                outtake.runOuttake(GlobalVars.outtake.STOP);
                intake.actTransfer(GlobalVars.transfer.STOP);
                intake.actIntake(GlobalVars.intake.STOP);
            }
        }

        if(ToggleOut)
        {
            outtake.runOuttake(GlobalVars.outtake.SHOOT);
            if(outtake.isAtVelocity())
            {
                intake.actTransfer(GlobalVars.transfer.START);
                intake.actIntake(GlobalVars.intake.COLLECT);
            }
            else
                intake.actTransfer(GlobalVars.transfer.STOP);
        }

        lastB =g1.b;
    }

}
