package org.firstinspires.ftc.teamcode.pedro.Systems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.pedro.Drive.GlobalVars;

@Configurable
public class Outtake {

    public DcMotorEx outtake;

    public static int target = 1682;
    public static int feedVelocity = 1650;

    // PID constants
    public static double kP = 0.008;
    public static double kI = 0;
    public static double kD = 0;

    // Feedforward constants
    public static double kS = 0.05;
    public static double kV = 0.00036;
    public double velocity;

    private double targetVelocity = 0;
    private double power = 0;

    private double integral = 0;
    private double lastError = 0;

    private final ElapsedTime loopTimer = new ElapsedTime();

    public Outtake(HardwareMap hardwareMap) {

        outtake = hardwareMap.get(DcMotorEx.class, "out");
        outtake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void runOuttake(GlobalVars.outtake c) {
        switch (c) {
            case SHOOT:
                setTargetVelocity(target);
                break;
            case STOP:
                setTargetVelocity(0);
                break;
        }
    }

    public void setTargetVelocity(double newTarget) {

        if (newTarget != targetVelocity) {
            integral = 0;
            lastError = newTarget - velocity;
        }
        targetVelocity = newTarget;
    }

    public void update() {

        double dt = loopTimer.seconds();
        loopTimer.reset();
        velocity = outtake.getVelocity();


        if (targetVelocity == 0) {

            integral = 0;
            lastError = 0;
            power = 0;

            outtake.setPower(0);
            return;
        }

        double error = targetVelocity - velocity;
        double derivative = dt > 0 ? (error - lastError) / dt : 0;
        lastError = error;
        integral += error * dt; // Integral

        if (kI > 0)
            integral = Range.clip(integral, -0.2 / kI, 0.2 / kI);

        // Feedforward
        double feedforward = kS * Math.signum(targetVelocity) + kV * targetVelocity;

        // PID
        double feedback = kP * error + kI * integral + kD * derivative;

        // Combined controller
        power = feedforward + feedback;

        // Nu dam putere inversa flywheel-ului
        power = Range.clip(power, 0, 1);

        outtake.setPower(power);
    }

    public double getTargetVelocity() {return targetVelocity;}
    public double getPower() {return power; }
    public boolean isAtVelocity() {return velocity >= feedVelocity;}
    
}
