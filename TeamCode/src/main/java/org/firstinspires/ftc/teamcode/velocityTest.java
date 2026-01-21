// Code Purpose: Driving the robot, intaking, and launch with velocity control
// Date: November 14th, 2025
// NT

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp
public class velocityTest extends LinearOpMode {

    double driveCoefficient = 1;

    boolean intakeRunning = false;
    boolean bWasPressed = false;

    boolean intakeRunning2 = false;
    boolean b2WasPressed = false;
    boolean yWasPressed = false;
    boolean launchRunning = false;

    boolean xWasPressed = false;
    boolean outtakeRunning = false;

    boolean x2WasPressed = false;
    boolean outtakeRunning2 = false;

    // Shooter RPM presets
    double launchRPM = 100; // default target RPM

    // Encoder spec for goBILDA Yellow Jacket
    static final double TICKS_PER_REV = 537.6;

    @Override
    public void runOpMode() {

        DcMotor rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        DcMotor rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        DcMotor leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        DcMotor leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");
        CRServo intakeServo    = hardwareMap.crservo.get("intakeServo");
        CRServo intakeServo2   = hardwareMap.crservo.get("intakeServo2");
        CRServo intakeTransport= hardwareMap.crservo.get("intakeTransport");

        Servo paddleServo1     = hardwareMap.servo.get("paddleServo1");
        Servo paddleServo2     = hardwareMap.servo.get("paddleServo2");

        // Shooter motor must be DcMotorEx
        DcMotorEx outMotor     = hardwareMap.get(DcMotorEx.class, "outMotor");

        paddleServo2.setDirection(Servo.Direction.REVERSE);
        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);

        outMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        outMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        paddleServo1.setPosition(0.0);
        paddleServo2.setPosition(0.0);

        waitForStart();

        while (opModeIsActive()) {

            double drive  = -gamepad1.left_stick_y;
            double strafe =  gamepad1.left_stick_x;
            double turn   =  gamepad1.right_stick_x;
            double frontLeftPower  = (drive + strafe + turn);
            double backLeftPower   = (drive - strafe + turn);
            double frontRightPower = (drive - strafe - turn);
            double backRightPower  = (drive + strafe - turn);

            // Intake toggles
            if (gamepad1.b && !bWasPressed) {
                intakeRunning = !intakeRunning;
                if (intakeRunning) outtakeRunning = false;
                bWasPressed = true;
            } else if (!gamepad1.b) {
                bWasPressed = false;
            }

            if (gamepad2.b && !b2WasPressed) {
                intakeRunning2 = !intakeRunning2;
                if (intakeRunning2) outtakeRunning2 = false;
                b2WasPressed = true;
            } else if (!gamepad2.b) {
                b2WasPressed = false;
            }

            // Launch presets
            if (gamepad2.dpad_up) {
                launchRPM = 200;
            } else if (gamepad2.dpad_down) {
                launchRPM = 100;
            }

            // Launch toggle
            if (gamepad2.y && !yWasPressed) {
                launchRunning = !launchRunning;
                yWasPressed = true;
            } else if (!gamepad2.y) {
                yWasPressed = false;
            }

            // Outtake toggles
            if (gamepad1.x && !xWasPressed) {
                outtakeRunning = !outtakeRunning;
                if (outtakeRunning) intakeRunning = false;
                xWasPressed = true;
            } else if (!gamepad1.x) {
                xWasPressed = false;
            }

            if (gamepad2.x && !x2WasPressed) {
                outtakeRunning2 = !outtakeRunning2;
                if (outtakeRunning2) intakeRunning2 = false;
                x2WasPressed = true;
            } else if (!gamepad2.x) {
                x2WasPressed = false;
            }

            // Intake/outtake servo control
            intakeServo.setPower(intakeRunning ? 1.0 : outtakeRunning ? -1.0 : 0.0);
            intakeServo2.setPower(intakeRunning2 ? -1.0 : outtakeRunning2 ? 1.0 : 0.0);

            // Paddle control
            paddleServo1.setPosition(gamepad2.left_bumper ? 0.4 : 0.0);
            paddleServo2.setPosition(gamepad2.right_bumper ? 0.6 : 0.0);

            // Shooter velocity control
            if (launchRunning) {
                double targetTicksPerSecond = (launchRPM / 60.0) * TICKS_PER_REV;
                outMotor.setVelocity(targetTicksPerSecond);
                intakeTransport.setPower(-1.0);
            } else {
                outMotor.setVelocity(0.0);
                intakeTransport.setPower(0.0);
            }

            // Speed modulation
            driveCoefficient = (gamepad1.right_trigger > 0.25) ? 0.3 : 0.75;

            // Apply drive power
            rightAntDrive.setPower(Math.pow(frontRightPower, 3) * driveCoefficient);
            rightPostDrive.setPower(Math.pow(backRightPower, 3) * driveCoefficient);
            leftPostDrive.setPower(Math.pow(backLeftPower, 3) * driveCoefficient);
            leftAntDrive.setPower(Math.pow(frontLeftPower, 3) * driveCoefficient);

            // Telemetry
            double currentTicksPerSecond = outMotor.getVelocity();
            double currentRPM = (currentTicksPerSecond / TICKS_PER_REV) * 60.0;
            telemetry.addData("Shooter Target RPM", launchRPM);
            telemetry.addData("Shooter Current RPM", currentRPM);
            telemetry.addData("Shooter Position", outMotor.getCurrentPosition());

            telemetry.update();
        }
    }
}
