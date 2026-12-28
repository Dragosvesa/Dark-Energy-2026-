package org.firstinspires.ftc.teamcode.pedro.Drive;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.utils.Angle;
import com.qualcomm.robotcore.util.ElapsedTime;

// Arata robotul pe harta terenului din Panels: http://192.168.43.1:8001, la Field.
//
// Pozitiile sunt in inch: (0, 0) e coltul dintre public si peretele rosu,
// X creste spre albastru, Y creste dinspre public spre fundul terenului.
// Unghiul e 0 cu intake-ul spre albastru si 90 cu intake-ul spre fundul terenului.
@Configurable
public class Harta {

    // Unde sta robotul la START. Pinpoint-ul stie doar cat s-a miscat, deci trebuie sa ii spunem.
    // Acum: lipit de perete, cu outtake-ul spre HIVE-ul rosu. Pe albastru: 85, 135, 90
    public static double startX = 59;
    public static double startY = 9;
    public static double startUnghi = -90;

    private static final double RAZA_ROBOT = 9;
    private static final double SECUNDE_VALABILA = 30;

    // Raman si dupa ce se opreste OpMode-ul, ca Drive sa continue de unde a ramas autonomia
    private static Pose ultimaPozitie = null;
    private static final ElapsedTime deLaUltima = new ElapsedTime();

    private final FieldManager teren = PanelsField.INSTANCE.getField();
    private final Follower follower;

    public Harta(Follower follower)
    {
        this.follower = follower;
        teren.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());
    }

    // Se cheama in start(), in autonomie
    public void start()
    {
        follower.setPose(new Pose(startX, startY, Math.toRadians(startUnghi)));
    }

    // Se cheama in start(), in TeleOp: continua de unde s-a oprit OpMode-ul dinainte,
    // daca a fost acum cel mult 30 de secunde. Altfel porneste ca start().
    public void continua()
    {
        if (ultimaPozitie != null && deLaUltima.seconds() < SECUNDE_VALABILA)
            follower.setPose(ultimaPozitie);
        else
            start();
    }

    // Se cheama in loop(), dupa follower.update()
    public void arata()
    {
        Pose p = follower.pose();
        ultimaPozitie = p;
        deLaUltima.reset();

        teren.setStyle("", "#00E676", 0.75);
        teren.moveCursor(p.x(), p.y());
        teren.circle(RAZA_ROBOT);
        // Linia arata partea cu intake-ul
        teren.line(p.x() + RAZA_ROBOT * Math.cos(p.heading()), p.y() + RAZA_ROBOT * Math.sin(p.heading()));
        teren.update();
    }

    public double getX() { return follower.pose().x(); }
    public double getY() { return follower.pose().y(); }
    // Intre -180 si 180
    public double getUnghi() { return Math.toDegrees(Angle.normalizeSigned(follower.pose().heading())); }
}
