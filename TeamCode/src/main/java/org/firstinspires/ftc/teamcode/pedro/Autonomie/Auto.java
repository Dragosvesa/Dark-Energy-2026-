package org.firstinspires.ftc.teamcode.pedro.Autonomie;

import static com.pedropathing.api.Paths.line;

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
                if(timer.milliseconds()>=300)
                {
                    outtake.runOuttake(GlobalVars.outtake.STOP);
                    Pose tinta = new Pose(12 , 114);
                    follower.follow(line(follower.pose() , tinta).constant(tinta));
                    timer.reset();
                    pas++;
                }
                break;

        }

        pinpoint.update();
        follower.update();
        harta.arata();
    }


}