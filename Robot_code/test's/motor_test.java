package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Runs motor_port1 at fixed power and reports its encoder position.
 * TICKS_PER_REV must match the configured motor gear ratio.
 */
@TeleOp(name = "Motor Test - Port 1", group = "Test")
public class motor_test extends LinearOpMode {

    static final double TICKS_PER_REV = 537.7;

    @Override
    public void runOpMode() {

        DcMotor motor = hardwareMap.get(DcMotor.class, "motor_port1");

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        motor.setDirection(DcMotorSimple.Direction.FORWARD);

        ElapsedTime runtime = new ElapsedTime();

        telemetry.addData("Status", "Initialized — press START to spin motor");
        telemetry.addData("Motor port", "Control Hub Port 1");
        telemetry.addData("Ticks/rev setting", TICKS_PER_REV);
        telemetry.update();

        waitForStart();
        runtime.reset();

        motor.setPower(0.5);

        while (opModeIsActive()) {
            int ticks = motor.getCurrentPosition();
            double degrees = (ticks / TICKS_PER_REV) * 360.0;
            double rotations = ticks / TICKS_PER_REV;

            telemetry.addData("Power",           "%.2f", motor.getPower());
            telemetry.addData("Encoder (ticks)", ticks);
            telemetry.addData("Rotations",       "%.2f rev", rotations);
            telemetry.addData("Angle",           "%.1f deg", degrees);
            telemetry.addData("Runtime",         "%.1f sec", runtime.seconds());
            telemetry.update();
        }

        motor.setPower(0.0);
    }
}
