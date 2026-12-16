package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Motor Test OpMode — GoBilda Yellow Jacket on Control Hub Motor Port 1
 *
 * Hardware setup (REV Control Hub):
 *   - Motor power cable  → Motor Port 1  (the port physically labeled "1" on the hub)
 *   - Encoder cable      → Encoder Port 1 (the 4-pin JST-PH port right next to Motor Port 1)
 *
 * Robot Configuration (Driver Station app):
 *   Configure Robot → Control Hub → Motors → Port 1
 *     - Motor type: goBILDA 5203 Series (choose your gear ratio from the list)
 *     - Name: "motor_port1"   ← must match the string in hardwareMap.get() below
 *
 * GoBilda 5203 Series encoder ticks per output-shaft revolution:
 *   Change TICKS_PER_REV below to match your motor's gear ratio:
 *       312 RPM  → 537.7  ticks/rev
 *       223 RPM  → 753.2  ticks/rev
 *       117 RPM  → 1425.2 ticks/rev
 *        84 RPM  → 1993.6 ticks/rev
 *        43 RPM  → 3895.9 ticks/rev
 *   Formula: ticks/rev = gear_ratio × 28
 */
@TeleOp(name = "Motor Test - Port 1", group = "Test")
public class motor_test extends LinearOpMode {

    // ── Change this to match your specific GoBilda motor's gear ratio ──────
    static final double TICKS_PER_REV = 537.7;  // default: 312 RPM (19.2:1) Yellow Jacket
    // ────────────────────────────────────────────────────────────────────────

    @Override
    public void runOpMode() {

        // "motor_port1" must exactly match the name set in the Robot Configuration
        // for Motor Port 1 on the Control Hub.
        DcMotor motor = hardwareMap.get(DcMotor.class, "motor_port1");

        // Reset encoder to 0, then run open-loop (encoder still readable)
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // FLOAT = coast to stop; use BRAKE if you want it to hold position on stop
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Forward direction — flip to REVERSE if the motor spins the wrong way
        motor.setDirection(DcMotorSimple.Direction.FORWARD);

        ElapsedTime runtime = new ElapsedTime();

        telemetry.addData("Status", "Initialized — press START to spin motor");
        telemetry.addData("Motor port", "Control Hub Port 1");
        telemetry.addData("Ticks/rev setting", TICKS_PER_REV);
        telemetry.update();

        waitForStart();
        runtime.reset();

        // Set power once — motor spins continuously until OpMode is stopped
        motor.setPower(0.5);  // range: -1.0 (full reverse) to 1.0 (full forward)

        while (opModeIsActive()) {
            int    ticks    = motor.getCurrentPosition();
            double degrees  = (ticks / TICKS_PER_REV) * 360.0;
            double rotations = ticks / TICKS_PER_REV;

            telemetry.addData("── Motor Port 1 ──────────────", "");
            telemetry.addData("Power",           "%.2f", motor.getPower());
            telemetry.addData("Encoder (ticks)", ticks);
            telemetry.addData("Rotations",       "%.2f rev", rotations);
            telemetry.addData("Angle",           "%.1f deg", degrees);
            telemetry.addData("Runtime",         "%.1f sec", runtime.seconds());
            telemetry.update();
        }

        // Always cut power when the OpMode ends
        motor.setPower(0.0);
    }
}
