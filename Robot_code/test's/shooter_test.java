package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Controls shooter motors on ports 1 and 2 with the left stick.
 * Controls the intake on port 0 with the right stick.
 */
@TeleOp(name = "Shooter & Intake Test", group = "Test")
public class shooter_test extends LinearOpMode {

    @Override
    public void runOpMode() {

        DcMotor intake    = hardwareMap.get(DcMotor.class, "motor_port0");
        DcMotor shooterA  = hardwareMap.get(DcMotor.class, "motor_port1");
        DcMotor shooterB  = hardwareMap.get(DcMotor.class, "motor_port2");

        intake  .setDirection(DcMotorSimple.Direction.FORWARD);
        shooterA.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterB.setDirection(DcMotorSimple.Direction.REVERSE);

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

            double shooterPower = -gamepad1.left_stick_y;
            double intakePower  = -gamepad1.right_stick_y;

            // Send the same command to both shooter motors.
            shooterA.setPower(shooterPower);
            shooterB.setPower(shooterPower);
            intake  .setPower(intakePower);

            telemetry.addData("Power",           "%.2f", shooterPower);
            telemetry.addData("Encoder A (Port 1)", shooterA.getCurrentPosition());
            telemetry.addData("Encoder B (Port 2)", shooterB.getCurrentPosition());

            telemetry.addData("Power",           "%.2f", intakePower);
            telemetry.addData("Encoder (Port 0)", intake.getCurrentPosition());

            telemetry.update();
        }

        for (DcMotor m : allMotors) {
            m.setPower(0.0);
        }
    }
}
