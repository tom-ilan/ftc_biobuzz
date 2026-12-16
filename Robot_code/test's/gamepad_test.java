package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Tests the four motors with Gamepad 1 face buttons.
 * Cross, square, triangle, and circle control ports 0, 1, 2, and 3.
 */
@TeleOp(name = "Gamepad Motor Test", group = "Test")
public class gamepad_test extends LinearOpMode {

    static final double MOTOR_POWER = 0.5;

    @Override
    public void runOpMode() {

        DcMotor mPort0 = hardwareMap.get(DcMotor.class, "motor_port0");
        DcMotor mPort1 = hardwareMap.get(DcMotor.class, "motor_port1");
        DcMotor mPort2 = hardwareMap.get(DcMotor.class, "motor_port2");
        DcMotor mPort3 = hardwareMap.get(DcMotor.class, "motor_port3");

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

            // Each face button controls one motor independently.
            mPort1.setPower(gamepad1.square   ? MOTOR_POWER : 0.0);

            mPort0.setPower(gamepad1.cross    ? MOTOR_POWER : 0.0);

            mPort2.setPower(gamepad1.triangle ? MOTOR_POWER : 0.0);

            mPort3.setPower(gamepad1.circle   ? MOTOR_POWER : 0.0);

            telemetry.addData("Square   (Port 1)", gamepad1.square   ? "SPINNING" : "off");
            telemetry.addData("Cross    (Port 0)", gamepad1.cross    ? "SPINNING" : "off");
            telemetry.addData("Triangle (Port 2)", gamepad1.triangle ? "SPINNING" : "off");
            telemetry.addData("Circle   (Port 3)", gamepad1.circle   ? "SPINNING" : "off");

            telemetry.addData("Port 0", mPort0.getCurrentPosition());
            telemetry.addData("Port 1", mPort1.getCurrentPosition());
            telemetry.addData("Port 2", mPort2.getCurrentPosition());
            telemetry.addData("Port 3", mPort3.getCurrentPosition());

            telemetry.update();
        }

        for (DcMotor m : allMotors) {
            m.setPower(0.0);
        }
    }
}
