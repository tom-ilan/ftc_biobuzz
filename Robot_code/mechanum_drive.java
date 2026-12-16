package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Drives a mecanum robot with Gamepad 1.
 * Ports 0–3 map to front-left, front-right, back-right, and back-left.
 */
@TeleOp(name = "Mecanum Drive", group = "Drive")
public class mechanum_drive extends LinearOpMode {

    // Velocity PIDF gains applied to each drive motor.
    public static double kP = 10.0;
    public static double kI = 0.5;
    public static double kD = 0.0;
    public static double kF = 11.72;

    // Maximum target wheel speed at full joystick input, in encoder ticks per second.
    public static double MAX_TICKS_PER_SEC = 2500.0;

    // Joystick values below this magnitude are treated as zero.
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

        DcMotorEx frontLeft  = hardwareMap.get(DcMotorEx.class, "motor_port0");
        DcMotorEx frontRight = hardwareMap.get(DcMotorEx.class, "motor_port1");
        DcMotorEx backRight  = hardwareMap.get(DcMotorEx.class, "motor_port2");
        DcMotorEx backLeft   = hardwareMap.get(DcMotorEx.class, "motor_port3");

        // Reverse the left-side motors so positive velocity moves the robot forward.
        frontLeft .setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft  .setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight .setDirection(DcMotorSimple.Direction.FORWARD);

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

        telemetry.addData("Status", "Initialized (Velocity PID) - press START");
        telemetry.addData("PIDF", "P=%.2f I=%.2f D=%.2f F=%.2f", kP, kI, kD, kF);
        telemetry.addData("Max Speed", "%.0f ticks/s", MAX_TICKS_PER_SEC);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            if (kP != lastP || kI != lastI || kD != lastD || kF != lastF) {
                applyVelocityPidf(allMotors);
                lastP = kP;
                lastI = kI;
                lastD = kD;
                lastF = kF;
            }

            // Negate Y because FTC reports negative values when pushed forward.
            double axial = applyDeadband(-gamepad1.left_stick_y, STICK_DEADBAND);
            double lateral = applyDeadband(gamepad1.left_stick_x, STICK_DEADBAND);
            double yaw = applyDeadband(gamepad1.right_stick_x, STICK_DEADBAND);

            double flPower = axial + lateral + yaw;
            double frPower = axial - lateral - yaw;
            double blPower = axial - lateral + yaw;
            double brPower = axial + lateral - yaw;

            double maxPower = Math.max(1.0,
                    Math.max(Math.abs(flPower),
                    Math.max(Math.abs(frPower),
                    Math.max(Math.abs(blPower), Math.abs(brPower)))));

            flPower /= maxPower;
            frPower /= maxPower;
            blPower /= maxPower;
            brPower /= maxPower;

            double flTargetVel = flPower * MAX_TICKS_PER_SEC;
            double frTargetVel = frPower * MAX_TICKS_PER_SEC;
            double blTargetVel = blPower * MAX_TICKS_PER_SEC;
            double brTargetVel = brPower * MAX_TICKS_PER_SEC;

            frontLeft .setVelocity(flTargetVel);
            frontRight.setVelocity(frTargetVel);
            backLeft  .setVelocity(blTargetVel);
            backRight .setVelocity(brTargetVel);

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

        for (DcMotorEx m : allMotors) {
            m.setVelocity(0.0);
            m.setPower(0.0);
        }
    }
}
