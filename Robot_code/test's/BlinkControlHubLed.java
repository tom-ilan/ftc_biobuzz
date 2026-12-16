package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import android.graphics.Color;
import java.util.List;

@TeleOp(name = "Blink Control Hub LED", group = "Test")
public class BlinkControlHubLed extends LinearOpMode {

    @Override
    public void runOpMode() {
        List<LynxModule> allHubs = hardwareMap.getAll(LynxModule.class);
        LynxModule controlHub = allHubs.get(0);

        waitForStart();

        while (opModeIsActive()) {
            // Alternate the Control Hub LED between green and off.
            controlHub.setConstant(Color.GREEN);
            sleep(500);

            controlHub.setConstant(Color.BLACK);
            sleep(500);
        }
    }
}
