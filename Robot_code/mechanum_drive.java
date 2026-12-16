package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Mecanum Drive - REV Control Hub + GoBilda Yellow Jacket motors
 *
 * Wheel / port layout (top-down view of robot, rollers form an X from above):
 *
 *        FRONT
 *   [Port 0]  [Port 1]
 *   FL \\\\    //// FR
 *
 *   BL ////    \\\\ BR
 *   [Port 3]  [Port 2]
 *        BACK
 *
 *   Port 0 -> motor_port0 -> Front Left
 *   Port 1 -> motor_port1 -> Front Right
 *   Port 2 -> motor_port2 -> Back  Right
 *   Port 3 -> motor_port3 -> Back  Left
 *
 * Controls (Gamepad 1 - REV USB Gamepad):
 *   Left  stick Y  -> Forward / Backward
 *   Left  stick X  -> Strafe  Left / Right
 *   Right stick X  -> Rotate  (spin in place)
 *
 * If a wheel spins the wrong direction, flip its setDirection() call below.
 */
@TeleOp(name = "Mecanum Drive", group = "Drive")
public class mechanum_drive extends LinearOpMode {

    // PIDF and speed tuning variables for closed-loop velocity control.
    // kP: proportional gain, reacts to current speed error (higher = snappier, too high = oscillates).
    // kI: integral gain, removes steady-state error over time (keep small to avoid windup/humming).
    // kD: derivative gain, dampens overshoot and oscillation.
    // kF: feedforward gain, baseline power for target speed (32767.0 / motor free-speed ticks/s).
    //     For GoBilda 5203 motors (~2796 ticks/s free speed), 32767.0 / 2796.0 = 11.72.
    public static double kP = 10.0;
    public static double kI = 0.5;
    public static double kD = 0.0;
    public static double kF = 11.72;

    // Target wheel speed at full stick (1.0), in encoder ticks per second.
    // Leaving ~10% headroom below free speed (~2796 ticks/s) lets PID speed up a wheel under load.
    public static double MAX_TICKS_PER_SEC = 2500.0;

    // Small deadband to stop center stick drift from building up integral error at rest.
    public static double STICK_DEADBAND = 0.03;

    private static double applyDeadband(double value, double deadband) {
        return Math.abs(value) < deadband ? 0.0 : value;
    }

    private static void applyVelocityPidf(DcMotorEx[] motors) {
        for (DcMotorEx m : motors) {
            m.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        }
    }

    @Override
    public void runOpMode() {

        // Map each wheel to its configured DcMotorEx port on the Control Hub.
        DcMotorEx frontLeft  = hardwareMap.get(DcMotorEx.class, "motor_port0");
        DcMotorEx frontRight = hardwareMap.get(DcMotorEx.class, "motor_port1");
        DcMotorEx backRight  = hardwareMap.get(DcMotorEx.class, "motor_port2");
        DcMotorEx backLeft   = hardwareMap.get(DcMotorEx.class, "motor_port3");

        // Set motor spin directions based on physical mounting and gamepad test results:
        // Left-side motors (Ports 0 and 3) spun backward with FORWARD, so reverse them
        // so positive velocity drives every wheel forward.
        frontLeft .setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft  .setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight .setDirection(DcMotorSimple.Direction.FORWARD);

        // Reset encoders, enable closed-loop velocity PID control, brake at zero, and apply PIDF.
        DcMotorEx[] allMotors = { frontLeft, frontRight, backLeft, backRight };
        for (DcMotorEx m : allMotors) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
        applyVelocityPidf(allMotors);

        double lastP = kP;
        double lastI = kI;
        double lastD = kD;
        double lastF = kF;

        // Display initialization status and active PIDF settings before Start is pressed.
        telemetry.addData("Status", "Initialized (Velocity PID) - press START");
        telemetry.addData("PIDF", "P=%.2f I=%.2f D=%.2f F=%.2f", kP, kI, kD, kF);
        telemetry.addData("Max Speed", "%.0f ticks/s", MAX_TICKS_PER_SEC);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Re-apply PIDF coefficients only when modified (supports live tuning).
            if (kP != lastP || kI != lastI || kD != lastD || kF != lastF) {
                applyVelocityPidf(allMotors);
                lastP = kP;
                lastI = kI;
                lastD = kD;
                lastF = kF;
            }

            // Read joystick inputs with deadband.
            // Negate left_stick_y because pushing up returns a negative value in FTC.
            double axial   = applyDeadband(-gamepad1.left_stick_y,  STICK_DEADBAND); // forward / backward
            double lateral = applyDeadband( gamepad1.left_stick_x,  STICK_DEADBAND); // strafe left / right
            double yaw     = applyDeadband( gamepad1.right_stick_x, STICK_DEADBAND); // rotate left / right

            // Combine axial, lateral, and yaw into individual mecanum wheel demands.
            double flPower = axial + lateral + yaw;
            double frPower = axial - lateral - yaw;
            double blPower = axial - lateral + yaw;
            double brPower = axial + lateral - yaw;

            // Normalize demands proportionally if any wheel exceeds 1.0 to preserve drive direction.
            double maxPower = Math.max(1.0,
                    Math.max(Math.abs(flPower),
                    Math.max(Math.abs(frPower),
                    Math.max(Math.abs(blPower), Math.abs(brPower)))));

            flPower /= maxPower;
            frPower /= maxPower;
            blPower /= maxPower;
            brPower /= maxPower;

            // Convert normalized (-1..1) wheel demands to target encoder velocities in ticks/s.
            double flTargetVel = flPower * MAX_TICKS_PER_SEC;
            double frTargetVel = frPower * MAX_TICKS_PER_SEC;
            double blTargetVel = blPower * MAX_TICKS_PER_SEC;
            double brTargetVel = brPower * MAX_TICKS_PER_SEC;

            // Command closed-loop velocity PID on all four wheels.
            frontLeft .setVelocity(flTargetVel);
            frontRight.setVelocity(frTargetVel);
            backLeft  .setVelocity(blTargetVel);
            backRight .setVelocity(brTargetVel);

            // Report PIDF settings, joystick inputs, target vs. actual velocities, and applied power.
            telemetry.addData("PIDF Settings", "P=%.2f I=%.2f D=%.2f F=%.2f", kP, kI, kD, kF);

            telemetry.addData("Joystick Input", "");
            telemetry.addData("Axial   (fwd/back)", "%.2f", axial);
            telemetry.addData("Lateral (strafe)",   "%.2f", lateral);
            telemetry.addData("Yaw     (rotate)",   "%.2f", yaw);

            telemetry.addData("Velocity (Set | Actual | Pwr)", "");
            telemetry.addData("FL (Port 0)", "Set: %.0f | Act: %.0f t/s | Pwr: %.2f", flTargetVel, frontLeft.getVelocity(), frontLeft.getPower());
            telemetry.addData("FR (Port 1)", "Set: %.0f | Act: %.0f t/s | Pwr: %.2f", frTargetVel, frontRight.getVelocity(), frontRight.getPower());
            telemetry.addData("BL (Port 3)", "Set: %.0f | Act: %.0f t/s | Pwr: %.2f", blTargetVel, backLeft.getVelocity(), backLeft.getPower());
            telemetry.addData("BR (Port 2)", "Set: %.0f | Act: %.0f t/s | Pwr: %.2f", brTargetVel, backRight.getVelocity(), backRight.getPower());

            telemetry.update();
        }

        // Safety: stop all motors when the OpMode ends.
        for (DcMotorEx m : allMotors) {
            m.setVelocity(0.0);
            m.setPower(0.0);
        }
    }
}
