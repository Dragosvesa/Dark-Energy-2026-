package org.firstinspires.ftc.teamcode.pedro.Autonomie;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.api.Paths.path;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.Drive.GlobalVars;
import org.firstinspires.ftc.teamcode.pedro.Systems.Intake;
import org.firstinspires.ftc.teamcode.pedro.Systems.Outtake;


@Autonomous(name = "Autonomie" , group = "Autonomous")
public class Auto extends OpMode {

    public Follower follower;
    ElapsedTime timer = new ElapsedTime();
    Intake intake;
    Outtake outtake;
    GoBildaPinpointDriver pinpoint;
    private TelemetryManager panels;
    private Harta harta;
    int pas=0;

    @Override
    public void init() {

        intake = new Intake(hardwareMap);
        outtake=new Outtake(hardwareMap);

        panels = PanelsTelemetry.INSTANCE.getTelemetry();
        follower = Constants.create(hardwareMap);
        harta = new Harta(follower);

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        follower.setPose(new Pose(59, 9, Math.toRadians(-90)));
    }

    @Override
    public void start() {
        harta.start();
    }

    @Override
    public void loop() {

        switch (pas)
        {
            case 0:
                outtake.runOuttake(GlobalVars.outtake.SHOOT);
                timer.reset();
                pas++;
                break;
            case 1:
                if(outtake.isAtVelocity())
                {
                    intake.actTransfer(GlobalVars.transfer.START);
                    intake.actIntake(GlobalVars.intake.COLLECT);
                }
                else
                    intake.actTransfer(GlobalVars.transfer.STOP);
                    if(timer.milliseconds()>=3000)
                        pas++;
                break;
            case 2:
                outtake.runOuttake(GlobalVars.outtake.STOP);
                intake.actTransfer(GlobalVars.transfer.STOP);
                intake.actIntake(GlobalVars.intake.STOP);
                Pose tinta = new Pose(12 , 114, Math.toRadians(90));
                Pose A = new Pose(24 , 36 , Math.toRadians(-90));
                Pose B = new Pose(24 , 72 , Math.toRadians(90));
                follower.follow(path(line(follower.pose(), A).constant(A),
                        line(A , B).linear(A , B),
                        line(B, tinta).constant(tinta)));
                timer.reset();
                pas++;
                break;
        }
        outtake.update();
        follower.update();
        harta.arata();
    }


}