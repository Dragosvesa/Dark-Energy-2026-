package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

// @Configurable: valorile "public static" de mai jos apar in Panels, la Configurables,
// si se pot schimba de acolo in timp ce robotul merge.
@Configurable
public class Outtake {
    public DcMotorEx outtake;
    public VoltageSensor battery;

    public static int target=1682;       // viteza outtake-ului (ticks/s)
    public static int feedVelocity=1650; // transferul porneste doar peste viteza asta (ticks/s)

    // Controller de viteza:
    // putere = kS + kV * tinta + kP * eroare (+ kI * integrala + kD * derivata)
    // Valorile de mai jos sunt doar de pornire: trebuie reglate pe robot.
    public static double kP = 0.008;    // cat de tare corecteaza diferenta de viteza
    public static double kI = 0;        // de obicei ramane 0 la outtake
    public static double kD = 0;        // de obicei ramane 0 la outtake
    public static double kS = 0.05;     // puterea minima la care incepe sa se invarta
    public static double kV = 0.00036;  // putere pentru 1 tick/s (aprox. 1 / viteza maxima)

    // Boost: daca viteza e cu mai mult de atat sub tinta (de ex. cand mingea loveste roata),
    // motorul primeste putere maxima pana revine. 0 = boost oprit.
    public static int boostThreshold = 60;

    public static double NOMINAL_VOLTAGE = 12.0; // tensiunea la care au fost reglate kS si kV

    private boolean boosting = false;
    private double targetVelocity = 0;
    private double velocity = 0;
    private double power = 0;
    private double integral = 0;
    private double lastError = 0;
    private double voltage = NOMINAL_VOLTAGE;

    private final ElapsedTime loopTimer = new ElapsedTime();
    private final ElapsedTime voltageTimer = new ElapsedTime();

    public Outtake(HardwareMap hardwareMap)
    {
        outtake=hardwareMap.get(DcMotorEx.class, "out");
        // Puterea o calculeaza controllerul nostru, nu PID-ul din hub.
        // Encoderul se citeste in continuare (getVelocity merge si asa).
        outtake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);

        battery = hardwareMap.voltageSensor.iterator().next();
        voltage = battery.getVoltage();
    }

    public void runOuttake(GlobalVars.outtake c){
        switch(c){
            case SHOOT:
                setTargetVelocity(target);
                break;
            case STOP:
                setTargetVelocity(0);
                break;
        }
    }

    public void setTargetVelocity(double newTarget)
    {
        if (newTarget != targetVelocity)
        {
            integral = 0;
            lastError = newTarget - velocity;
        }
        targetVelocity = newTarget;
    }

    // Trebuie apelat o data in fiecare loop(), altfel motorul nu primeste putere noua.
    public void update()
    {
        double dt = loopTimer.seconds();
        loopTimer.reset();

        velocity = outtake.getVelocity();

        // Citim bateria doar de doua ori pe secunda, ca sa nu incetinim loop-ul.
        if (voltageTimer.seconds() > 0.5)
        {
            voltage = battery.getVoltage();
            voltageTimer.reset();
        }

        if (targetVelocity == 0)
        {
            integral = 0;
            lastError = 0;
            power = 0;
            boosting = false;
            outtake.setPower(0);
            return;
        }

        double error = targetVelocity - velocity;

        double derivative = dt > 0 ? (error - lastError) / dt : 0;
        lastError = error;

        // Viteza a scazut mult (mingea a luat din energia rotii): putere maxima, ca sa revina cat mai repede.
        boosting = boostThreshold > 0 && error > boostThreshold;
        if (boosting)
        {
            power = 1;
            outtake.setPower(power);
            return; // integrala nu creste in boost, altfel ar depasi tinta dupa ce revine
        }

        integral += error * dt;
        if (kI > 0)
            integral = Range.clip(integral, -0.2 / kI, 0.2 / kI); // I-ul da maxim 0.2 putere

        double feedforward = kS * Math.signum(targetVelocity) + kV * targetVelocity;
        double feedback = kP * error + kI * integral + kD * derivative;

        // Cand bateria scade, trebuie mai multa putere pentru aceeasi viteza.
        double v = voltage > 6 ? voltage : NOMINAL_VOLTAGE;
        power = (feedforward + feedback) * NOMINAL_VOLTAGE / v;

        // Nu dam putere inversa flywheel-ului: daca e prea repede, doar se lasa sa incetineasca.
        power = Range.clip(power, 0, 1);
        outtake.setPower(power);
    }

    public boolean isAtVelocity()
    {
        return velocity >= feedVelocity;
    }

    // Porneste outtake-ul si da drumul la transfer doar cand outtake-ul a ajuns la viteza.
    // Odata cu transferul merge si intake-ul, ca sa duca spre outtake si bilele ramase in zona intake-ului.
    // Daca viteza scade sub feedVelocity (dupa o aruncare), transferul se opreste pana revine;
    // intake-ul ramane cum l-au pus triggerele (de-asta shoot() se apeleaza DUPA codul de triggere).
    // Se apeleaza in fiecare loop() cat timp vrei sa tragi.
    public void shoot(Intake intake)
    {
        setTargetVelocity(target);

        if (isAtVelocity())
        {
            intake.actTransfer(GlobalVars.transfer.START);
            intake.actIntake(GlobalVars.intake.COLLECT);
        }
        else
            intake.actTransfer(GlobalVars.transfer.STOP);
    }

    public double getVelocity() { return velocity; }
    public double getTargetVelocity() { return targetVelocity; }
    public double getPower() { return power; }
    public double getVoltage() { return voltage; }
    public boolean isBoosting() { return boosting; }
}
