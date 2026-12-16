package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Shooter & Intake Test
 *
 * Hardware layout (Control Hub):
 *   Port 0 → "motor_port0" → Intake
 *   Port 1 → "motor_port1" → Shooter Motor A  (spin together)
 *   Port 2 → "motor_port2" → Shooter Motor B  (spin together)
 *
 * Controls (Gamepad 1):
 *   Left  stick Y  →  Shooter (Ports 1 & 2 spin together)
 *   Right stick Y  →  Intake  (Port 0)
 *
 * Push stick forward (up) = positive power.
 * Pull stick backward (down) = negative power (reverse).
 */
@TeleOp(name = "Shooter & Intake Test", group = "Test")
public class shooter_test extends LinearOpMode {

    @Override
    public void runOpMode() {

        // ── Hardware map ─────────────────────────────────────────────────────
        DcMotor intake    = hardwareMap.get(DcMotor.class, "motor_port0");
        DcMotor shooterA  = hardwareMap.get(DcMotor.class, "motor_port1");
        DcMotor shooterB  = hardwareMap.get(DcMotor.class, "motor_port2");

        // ── Motor directions ─────────────────────────────────────────────────
        // If the two shooter motors are mounted mirrored, reverse one so they
        // both push the ball the same direction. Flip REVERSE ↔ FORWARD if needed.
        intake  .setDirection(DcMotorSimple.Direction.FORWARD);
        shooterA.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterB.setDirection(DcMotorSimple.Direction.REVERSE); // mirrored mount

        // ── Run mode / brake behavior ────────────────────────────────────────
        DcMotor[] allMotors = { intake, shooterA, shooterB };
        for (DcMotor m : allMotors) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        }

        telemetry.addData("Status", "Initialized — press START");
        telemetry.addData("Left  stick Y", "Shooter (Ports 1 & 2)");
        telemetry.addData("Right stick Y", "Intake  (Port 0)");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // ── Read joystick inputs ─────────────────────────────────────────
            // Negate Y axes: stick up = positive value = forward power
            double shooterPower = -gamepad1.left_stick_y;
            double intakePower  = -gamepad1.right_stick_y;

            // ── Send power ───────────────────────────────────────────────────
            shooterA.setPower(shooterPower);
            shooterB.setPower(shooterPower); // both shooter motors get the same command
            intake  .setPower(intakePower);

            // ── Telemetry ────────────────────────────────────────────────────
            telemetry.addData("── Shooter (Ports 1 & 2) ──────", "");
            telemetry.addData("Power",           "%.2f", shooterPower);
            telemetry.addData("Encoder A (Port 1)", shooterA.getCurrentPosition());
            telemetry.addData("Encoder B (Port 2)", shooterB.getCurrentPosition());

            telemetry.addData("── Intake (Port 0) ────────────", "");
            telemetry.addData("Power",           "%.2f", intakePower);
            telemetry.addData("Encoder (Port 0)", intake.getCurrentPosition());

            telemetry.update();
        }

        // Safety: cut all power on stop
        for (DcMotor m : allMotors) {
            m.setPower(0.0);
        }
    }
}
