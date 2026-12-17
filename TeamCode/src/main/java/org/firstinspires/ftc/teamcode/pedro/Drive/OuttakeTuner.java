package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.Locale;

/*
 * Reglaj pentru controllerul outtake-ului, fara sa reincarci codul.
 *
 * gamepad1:
 *   B              porneste / opreste outtake-ul
 *   A (tinut)      trage: transferul merge doar cand outtake-ul e la viteza
 *   trigger dr/st  intake inainte / inapoi (ca sa incarci bile)
 *   dpad st/dr     alegi valoarea de reglat
 *   dpad sus/jos   creste / scade valoarea aleasa
 *   bumper dr/st   pasul x10 / :10
 *
 * Valorile se pot schimba si din Panels, la Configurables -> Outtake.
 * In Panels, la Graph, poti urmari "vel", "target" si "power".
 *
 * Valorile reglate raman (si in Drive) pana repornesti aplicatia Robot Controller.
 * Ca sa le pastrezi, scrie-le in Outtake.java.
 */
@TeleOp(name = "Outtake Tuner", group = "Tuning")
public class OuttakeTuner extends OpMode {

    private Outtake outtake;
    private Intake intake;
    private TelemetryManager panels;

    private final Gamepad current = new Gamepad();
    private final Gamepad previous = new Gamepad();

    private boolean running = false;
    private double minVelocity = 0;

    private static final String[] NAMES = {"target", "feedVelocity", "kP", "kS", "kV", "kI", "kD"};
    private final double[] steps = {20, 20, 0.0005, 0.01, 0.00001, 0.0001, 0.0001};
    private int selected = 0;

    @Override
    public void init() {
        panels = PanelsTelemetry.INSTANCE.getTelemetry();
        outtake = new Outtake(hardwareMap);
        intake = new Intake(hardwareMap);
        telemetry.addLine("B = porneste outtake-ul, A = trage, dpad = reglaj");
    }

    @Override
    public void loop() {
        previous.copy(current);
        current.copy(gamepad1);

        // Alegi valoarea de reglat
        if (pressed(current.dpad_right, previous.dpad_right))
            selected = (selected + 1) % NAMES.length;
        if (pressed(current.dpad_left, previous.dpad_left))
            selected = (selected + NAMES.length - 1) % NAMES.length;

        // Schimbi pasul
        if (pressed(current.right_bumper, previous.right_bumper))
            steps[selected] *= 10;
        if (pressed(current.left_bumper, previous.left_bumper))
        {
            steps[selected] /= 10;
            if (selected < 2) // target si feedVelocity sunt numere intregi
                steps[selected] = Math.max(1, steps[selected]);
        }

        // Schimbi valoarea
        if (pressed(current.dpad_up, previous.dpad_up))
            set(selected, get(selected) + steps[selected]);
        if (pressed(current.dpad_down, previous.dpad_down))
            set(selected, get(selected) - steps[selected]);

        // Porneste / opreste outtake-ul
        if (pressed(current.b, previous.b))
            running = !running;

        boolean shooting = running && current.a;

        if (shooting)
        {
            outtake.shoot(intake); // transferul merge doar cand outtake-ul e la viteza
        }
        else
        {
            outtake.setTargetVelocity(running ? Outtake.target : 0);
            intake.actTransfer(GlobalVars.transfer.STOP);
        }

        if (current.right_trigger > 0)
            intake.actIntake(GlobalVars.intake.COLLECT);
        else if (current.left_trigger > 0)
            intake.actIntake(GlobalVars.intake.REVERSE);
        else
            intake.actIntake(GlobalVars.intake.STOP);

        outtake.update();

        // Cat de mult scade viteza cand tragi (ca sa vezi daca kP e destul de mare)
        if (shooting)
        {
            if (!previous.a)
                minVelocity = outtake.getVelocity();
            minVelocity = Math.min(minVelocity, outtake.getVelocity());
        }

        // Apar si in Panels (Telemetry + Graph) si pe Driver Station
        panels.addData("outtake", running ? "PORNIT" : "oprit");
        panels.addData("vel", outtake.getVelocity());
        panels.addData("target", outtake.getTargetVelocity());
        panels.addData("diferenta", outtake.getTargetVelocity() - outtake.getVelocity());
        panels.addData("power", outtake.getPower());
        panels.addData("battery", outtake.getVoltage());
        panels.addData("vel minima la ultima tragere", minVelocity);
        panels.addLine("");
        for (int i = 0; i < NAMES.length; i++)
            panels.addLine((i == selected ? ">> " : "    ") + NAMES[i] + " = " + format(i, get(i)));
        panels.addData("pas", format(selected, steps[selected]));
        panels.update(telemetry);
    }

    private boolean pressed(boolean now, boolean before) {
        return now && !before;
    }

    private double get(int i) {
        switch (i) {
            case 0: return Outtake.target;
            case 1: return Outtake.feedVelocity;
            case 2: return Outtake.kP;
            case 3: return Outtake.kS;
            case 4: return Outtake.kV;
            case 5: return Outtake.kI;
            default: return Outtake.kD;
        }
    }

    private void set(int i, double value) {
        value = Math.max(0, value);
        switch (i) {
            case 0: Outtake.target = (int) Math.round(value); break;
            case 1: Outtake.feedVelocity = (int) Math.round(value); break;
            case 2: Outtake.kP = value; break;
            case 3: Outtake.kS = value; break;
            case 4: Outtake.kV = value; break;
            case 5: Outtake.kI = value; break;
            default: Outtake.kD = value; break;
        }
    }

    private String format(int i, double value) {
        if (i < 2)
            return String.format(Locale.US, "%.0f", value);
        return String.format(Locale.US, "%.6f", value);
    }
}
