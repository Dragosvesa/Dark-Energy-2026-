package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

@Configurable
public class Outtake {

    public DcMotorEx outtake;
    private final VoltageSensor battery;

    public static int target = 1682;
    public static int feedVelocity = 1650;

    // PID constants
    public static double kP = 0.008;
    public static double kI = 0;
    public static double kD = 0;

    // Feedforward constants
    public static double kS = 0.05;
    public static double kV = 0.00036;

    // Boost
    public static int boostThreshold = 60;

    private boolean boosting = false;

    private double targetVelocity = 0;
    private double velocity = 0;
    private double power = 0;

    private double integral = 0;
    private double lastError = 0;

    // Doar pentru telemetrie: controllerul nu foloseste tensiunea
    private double voltage = 0;

    private final ElapsedTime loopTimer = new ElapsedTime();
    private final ElapsedTime voltageTimer = new ElapsedTime();

    public Outtake(HardwareMap hardwareMap) {

        outtake = hardwareMap.get(DcMotorEx.class, "out");

        outtake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);

        battery = hardwareMap.voltageSensor.iterator().next();
        voltage = battery.getVoltage();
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

    // Trebuie apelat o data in fiecare loop()
    public void update() {

        double dt = loopTimer.seconds();
        loopTimer.reset();

        velocity = outtake.getVelocity();

        // Citim bateria doar de doua ori pe secunda, ca sa nu incetinim loop-ul
        if (voltageTimer.seconds() > 0.5) {
            voltage = battery.getVoltage();
            voltageTimer.reset();
        }

        if (targetVelocity == 0) {

            integral = 0;
            lastError = 0;
            power = 0;
            boosting = false;

            outtake.setPower(0);
            return;
        }

        double error = targetVelocity - velocity;

        double derivative = dt > 0
                ? (error - lastError) / dt
                : 0;

        lastError = error;

        // Boost daca viteza scade prea mult
        boosting = boostThreshold > 0 && error > boostThreshold;

        if (boosting) {
            power = 1;
            outtake.setPower(power);
            return;
        }

        // Integral
        integral += error * dt;

        if (kI > 0) {
            integral = Range.clip(integral, -0.2 / kI, 0.2 / kI);
        }

        // Feedforward
        double feedforward =
                kS * Math.signum(targetVelocity) +
                kV * targetVelocity;

        // PID
        double feedback =
                kP * error +
                kI * integral +
                kD * derivative;

        // Combined controller
        power = feedforward + feedback;

        // Nu dam putere inversa flywheel-ului
        power = Range.clip(power, 0, 1);

        outtake.setPower(power);
    }

    public void shoot(Intake intake) {

        setTargetVelocity(target);

        if (isAtVelocity()) {
            intake.actTransfer(GlobalVars.transfer.START);
            intake.actIntake(GlobalVars.intake.COLLECT);
        } else {
            intake.actTransfer(GlobalVars.transfer.STOP);
        }
    }

    public double getVelocity() {return velocity;}
    public double getTargetVelocity() {return targetVelocity;}
    public double getPower() {return power; }
    public double getVoltage() {return voltage;}
    public boolean isBoosting() { return boosting; }
    public boolean isAtVelocity() {return velocity >= feedVelocity;}
    
}
