package org.firstinspires.ftc.teamcode;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

/** Tracks BioBuzz field AprilTags with a positional turret servo. */
@TeleOp(name = "Turret Tracking", group = "Drive")
public class turret_tracking extends LinearOpMode {

    // Servo positions are normalized from 0.0 to 1.0.
    public static double SERVO_MIN_POSITION = 0.0;
    public static double SERVO_MAX_POSITION = 1.0;
    public static double SERVO_START_POSITION = 0.5;

    // Set to -1.0 if the servo moves away from the target.
    public static double SERVO_DIRECTION = 1.0;

    // Tracking response and movement limits for each OpMode loop.
    public static double PIXEL_GAIN = 0.0005;
    public static double MAX_POSITION_STEP = 0.02;
    public static double CENTER_DEADBAND_PIXELS = 16.0;

    private static final int FIRST_BIOBUZZ_TAG_ID = 30;
    private static final int LAST_BIOBUZZ_TAG_ID = 45;
    private static final double IMAGE_CENTER_X = 320.0;

    private static double clip(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public void runOpMode() {
        Servo turret = hardwareMap.get(Servo.class, "servo_port1");
        WebcamName webcam = hardwareMap.get(WebcamName.class, "Webcam 1");

        AprilTagProcessor aprilTagProcessor = new AprilTagProcessor.Builder().build();
        VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(webcam)
                .setCameraResolution(new Size(640, 480))
                .addProcessor(aprilTagProcessor)
                .build();

        double servoPosition = clip(
                SERVO_START_POSITION,
                SERVO_MIN_POSITION,
                SERVO_MAX_POSITION);
        turret.setPosition(servoPosition);

        telemetry.addData("Status", "Initialized - press START");
        telemetry.addData("Camera", "Webcam 1");
        telemetry.addData("Target", "BioBuzz AprilTags 30-45");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            AprilTagDetection target = findLargestBioBuzzTag(aprilTagProcessor.getDetections());

            if (target != null) {
                double offsetPixels = target.center.x - IMAGE_CENTER_X;

                if (Math.abs(offsetPixels) > CENTER_DEADBAND_PIXELS) {
                    double positionStep = clip(
                            offsetPixels * PIXEL_GAIN * SERVO_DIRECTION,
                            -MAX_POSITION_STEP,
                            MAX_POSITION_STEP);
                    servoPosition = clip(
                            servoPosition + positionStep,
                            SERVO_MIN_POSITION,
                            SERVO_MAX_POSITION);
                    turret.setPosition(servoPosition);
                }

                telemetry.addData("Target", "AprilTag %d", target.id);
                telemetry.addData("Horizontal offset", "%.1f px", offsetPixels);
            } else {
                telemetry.addData("Target", "Not detected; holding position");
                telemetry.addData("Horizontal offset", "--");
            }

            telemetry.addData("Servo position", "%.3f", servoPosition);
            telemetry.addData("Servo limits", "%.2f to %.2f",
                    SERVO_MIN_POSITION, SERVO_MAX_POSITION);
            telemetry.update();
            idle();
        }

        visionPortal.close();
        turret.setPosition(servoPosition);
    }

    private AprilTagDetection findLargestBioBuzzTag(List<AprilTagDetection> detections) {
        AprilTagDetection largestTag = null;
        double largestArea = -1.0;

        for (AprilTagDetection detection : detections) {
            if (detection.id < FIRST_BIOBUZZ_TAG_ID || detection.id > LAST_BIOBUZZ_TAG_ID) {
                continue;
            }

            double deltaX = detection.corners[0].x - detection.corners[2].x;
            double deltaY = detection.corners[0].y - detection.corners[2].y;
            double area = deltaX * deltaX + deltaY * deltaY;
            if (area > largestArea) {
                largestArea = area;
                largestTag = detection;
            }
        }

        return largestTag;
    }
}
