# FTC Robot Code Requirements

## Project purpose

FTC BioBuzz is the 2026–2027 FIRST Tech Challenge game, presented by RTX as part of the FIRST CANOPY season. It invites teams to use engineering to bring the energy of the natural world to the playing field. This project contains Driver Station code for a robot built around a REV Control Hub and four goBILDA Yellow Jacket motors, with a mecanum drive OpMode and supporting hardware-check OpModes.

The primary OpMode must be selectable from the FTC Driver Station as **Mecanum Drive** and support the drive behavior described below. Supporting motor and LED checks belong in `Robot_code/test's/`; keep test-only OpModes in that folder. The code must use the Robot Configuration names documented here, provide telemetry useful for observing operation, and stop commanded motors when an OpMode ends. With the expected hardware configured, each OpMode must initialize its required devices and perform the controls and outputs specified below. Drive inputs must produce the expected forward/backward, strafe, and rotation motions, with wheel targets limited to the configured speed.

## How to write comments

- Keep comments simple and direct.
- Make comments descriptive of the code or intent they explain.
- Avoid flowery language.
- Use minimal decoration in comments.

## Hardware configuration

Configure the Control Hub motors in the Driver Station Robot Configuration with these exact names:

| Control Hub port | Configuration name | Mecanum wheel assignment |
| --- | --- | --- |
| 0 | `motor_port0` | Front left |
| 1 | `motor_port1` | Front right |
| 2 | `motor_port2` | Back right |
| 3 | `motor_port3` | Back left |

The mecanum OpMode expects all four configured motors to support encoder velocity control (`DcMotorEx`). Other motor test OpModes use `DcMotor`. Motor direction settings must account for physical mounting so that the requested robot motion matches the driver controls.

Configure the turret servo and USB webcam with these names:

| Device | Configuration name | Hardware |
| --- | --- | --- |
| Turret | `servo_port1` | Positional servo connected to Control Hub Servo Port 1 |
| Camera | `Webcam 1` | Logitech C270 HD webcam connected by USB to the FTC controller |

## OpMode requirements

### Current work: Turret Tracking

- Implement this feature in `Robot_code/turret_tracking.java` as a selectable TeleOp named **Turret Tracking**.
- Detect the BIOBUZZ field AprilTags (36h11 family, IDs 30–45) with the Logitech C270 HD webcam. Use the 640 × 480 camera stream and track the largest visible supported tag.
- Use the horizontal image offset between the selected tag and the camera center to adjust the positional servo on `servo_port1`.
- Stop adjusting the servo when the target is within a configurable center tolerance. Hold the last servo position when no supported tag is visible; do not use stale detections.
- Keep the servo position within configurable minimum and maximum limits. Make the correction direction, gain, maximum per-loop adjustment, and center tolerance configurable for calibration.
- Report target ID or loss of target, horizontal pixel offset, and servo position through telemetry.
- Close the vision portal when the OpMode ends.

### Mecanum Drive

- Register as a TeleOp named **Mecanum Drive** in the **Drive** group.
- Use Gamepad 1 left stick Y for forward and backward, left stick X for strafing, and right stick X for rotation.
- Apply a small configurable stick deadband to suppress joystick drift.
- Mix the three driver inputs into four wheel velocity targets and normalize them together to preserve the requested direction when combined inputs exceed the wheel limit.
- Use encoder-based velocity control with configurable PIDF coefficients and maximum target speed. Reapply PIDF values if they are changed while the OpMode is active.
- Display the inputs, PIDF values, and each wheel's target velocity, measured velocity, and applied power.
- Command all drive motors to stop when the OpMode ends.

### Test folder: `Robot_code/test's/`

The following supporting OpModes are tests and belong in this folder.

#### Motor Test - Port 1

- Register as a TeleOp named **Motor Test - Port 1** in the **Test** group.
- Run `motor_port1` at a fixed 0.5 power after Start until the OpMode stops.
- Display encoder ticks, calculated rotations and angle, power, and elapsed time.
- Keep the ticks-per-revolution setting configurable for the installed motor gear ratio.
- Set motor power to zero when the OpMode ends.

#### Gamepad Motor Test

- Register as a TeleOp named **Gamepad Motor Test** in the **Test** group.
- While held, command motors at 0.5 power using this mapping: Cross/X to Port 0, Square to Port 1, Triangle to Port 2, and Circle to Port 3.
- Stop each motor when its button is released; allow buttons to control their motors independently.
- Display button state and encoder ticks for all four motors.
- Set all motor powers to zero when the OpMode ends.

#### Shooter & Intake Test

- Register as a TeleOp named **Shooter & Intake Test** in the **Test** group.
- Use `motor_port0` as the intake, `motor_port1` as shooter motor A, and `motor_port2` as shooter motor B.
- Use Gamepad 1 left stick Y to control both shooter motors together and right stick Y to control the intake. Pushing a stick forward commands positive power; pulling it backward commands reverse power.
- Configure the two shooter motor directions to account for mirrored mounting.
- Display motor power and encoder counts for the shooter and intake.
- Set all three motor powers to zero when the OpMode ends.

#### Blink Control Hub LED

- Register as a TeleOp named **Blink Control Hub LED** in the **Test** group.
- After Start, repeatedly set the Control Hub LED to green for 500 ms and off for 500 ms while active.

