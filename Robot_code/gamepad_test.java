package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Gamepad Motor Test — REV USB Gamepad (Gamepad 1)
 *
 * Hold a face button to spin the corresponding motor at 50% power.
 * Release the button to stop that motor.
 *
 *   Square   → motor_port1  (Control Hub Motor Port 1)
 *   Cross/X  → motor_port0  (Control Hub Motor Port 0)
 *   Triangle → motor_port2  (Control Hub Motor Port 2)
 *   Circle   → motor_port3  (Control Hub Motor Port 3)
 *
 * Robot Configuration names (set in Driver Station app):
 *   Port 0 → "motor_port0"
 *   Port 1 → "motor_port1"
 *   Port 2 → "motor_port2"
 *   Port 3 → "motor_port3"
 */
@TeleOp(name = "Gamepad Motor Test", group = "Test")
public class gamepad_test extends LinearOpMode {

    static final double MOTOR_POWER = 0.5; // 0.0–1.0; flip sign to reverse a motor

    @Override
    public void runOpMode() {

        // Map all four Control Hub motor ports
        DcMotor mPort0 = hardwareMap.get(DcMotor.class, "motor_port0");
        DcMotor mPort1 = hardwareMap.get(DcMotor.class, "motor_port1");
        DcMotor mPort2 = hardwareMap.get(DcMotor.class, "motor_port2");
        DcMotor mPort3 = hardwareMap.get(DcMotor.class, "motor_port3");

        // Apply settings to every motor
        DcMotor[] allMotors = { mPort0, mPort1, mPort2, mPort3 };
        for (DcMotor m : allMotors) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            m.setDirection(DcMotorSimple.Direction.FORWARD);
        }

        telemetry.addData("Status", "Initialized — press START");
        telemetry.addData("Controls", "Square=Port1  Cross=Port0  Triangle=Port2  Circle=Port3");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // ── Button → Motor mapping ───────────────────────────────────────
            // Square   → Port 1
            mPort1.setPower(gamepad1.square   ? MOTOR_POWER : 0.0);

            // Cross/X  → Port 0
            mPort0.setPower(gamepad1.cross    ? MOTOR_POWER : 0.0);

            // Triangle → Port 2
            mPort2.setPower(gamepad1.triangle ? MOTOR_POWER : 0.0);

            // Circle   → Port 3
            mPort3.setPower(gamepad1.circle   ? MOTOR_POWER : 0.0);
            // ────────────────────────────────────────────────────────────────

            // Live telemetry for all four motors
            telemetry.addData("── Gamepad ────────────────────", "");
            telemetry.addData("Square   (Port 1)", gamepad1.square   ? "SPINNING" : "off");
            telemetry.addData("Cross    (Port 0)", gamepad1.cross    ? "SPINNING" : "off");
            telemetry.addData("Triangle (Port 2)", gamepad1.triangle ? "SPINNING" : "off");
            telemetry.addData("Circle   (Port 3)", gamepad1.circle   ? "SPINNING" : "off");

            telemetry.addData("── Encoder Ticks ──────────────", "");
            telemetry.addData("Port 0", mPort0.getCurrentPosition());
            telemetry.addData("Port 1", mPort1.getCurrentPosition());
            telemetry.addData("Port 2", mPort2.getCurrentPosition());
            telemetry.addData("Port 3", mPort3.getCurrentPosition());

            telemetry.update();
        }

        // Cut power to all motors on stop
        for (DcMotor m : allMotors) {
            m.setPower(0.0);
        }
    }
}
