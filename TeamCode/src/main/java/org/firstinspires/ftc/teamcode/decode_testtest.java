
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;










@TeleOp
public class decode_testtest extends OpMode {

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


    DcMotor rightAntDrive, rightPostDrive, leftPostDrive, leftAntDrive;
    CRServo intakeServo, intakeServo2, intakeTransport;
    Servo paddleServo1, paddleServo2;
    DcMotorEx outMotor;

    double P = 2.3;     //  tuned value 2.3
    double F = 7;    //  tuned value 7

    double highVelocity = -1200;   //  tuned for -1200 = low power mid triangle
    double lowVelocity = 900;
    double curTargetVelocity = highVelocity;



    @Override
    public void init() {

        rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");

        intakeServo = hardwareMap.crservo.get("intakeServo");
        intakeServo2 = hardwareMap.crservo.get("intakeServo2");
        intakeTransport = hardwareMap.crservo.get("intakeTransport");

        paddleServo1 = hardwareMap.servo.get("paddleServo1");
        paddleServo2 = hardwareMap.servo.get("paddleServo2");
        paddleServo2.setDirection(Servo.Direction.REVERSE);

        outMotor = hardwareMap.get(DcMotorEx.class, "outMotor");

        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);

        paddleServo1.setPosition(0);
        paddleServo2.setPosition(0);

        telemetry.addLine("TeleOp Initialized");



        outMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        PIDFCoefficients pidf = new PIDFCoefficients(P, 0, 0, F);
        outMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);


    }


    @Override
    public void loop() {

        double drive  = -gamepad1.left_stick_y;
        double strafe =  gamepad1.left_stick_x;
        double turn   =  gamepad1.right_stick_x;

        double frontLeftPower  = drive + strafe + turn;
        double backLeftPower   = drive - strafe + turn;
        double frontRightPower = drive - strafe - turn;
        double backRightPower  = drive + strafe - turn;

        // ===== INTAKE TOGGLE =====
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

        // ===== LAUNCHER =====
        if (launchRunning) {
            outMotor.setVelocity(curTargetVelocity);
            intakeTransport.setPower(-1);
        } else {
            outMotor.setVelocity(0);
            intakeTransport.setPower(0);
        }

        if (gamepad2.dpad_up) curTargetVelocity = highVelocity;
        else if (gamepad2.dpad_down) curTargetVelocity = lowVelocity;

        if (gamepad2.y && !yWasPressed) {
            launchRunning = !launchRunning;
            yWasPressed = true;
        } else if (!gamepad2.y) {
            yWasPressed = false;
        }

        // ===== OUTTAKE =====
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

        // ===== INTAKE SERVO POWER =====
        intakeServo.setPower(intakeRunning ? 1 : outtakeRunning ? -1 : 0);
        intakeServo2.setPower(intakeRunning2 ? -1 : outtakeRunning2 ? 1 : 0);

        // ===== PADDLES =====
        paddleServo1.setPosition(gamepad2.left_bumper ? 0.4 : 0);
        paddleServo2.setPosition(gamepad2.right_bumper ? 0.6 : 0);

        // ===== DRIVE SPEED =====
        driveCoefficient = (gamepad1.right_trigger > 0.25) ? 0.3 : 1;

        // ===== DRIVE =====
        rightAntDrive.setPower(Math.pow(frontRightPower, 3) * driveCoefficient);
        rightPostDrive.setPower(Math.pow(backRightPower, 3) * driveCoefficient);
        leftPostDrive.setPower(Math.pow(backLeftPower, 3) * driveCoefficient);
        leftAntDrive.setPower(Math.pow(frontLeftPower, 3) * driveCoefficient);


        telemetry.addData("Launcher Target", curTargetVelocity);
        telemetry.addData("Launcher Velocity", outMotor.getVelocity());
        telemetry.addData("P", P);
        telemetry.addData("F", F);

        telemetry.addData("Intake1", intakeRunning);
        telemetry.addData("Outtake1", outtakeRunning);
        telemetry.addData("Intake2", intakeRunning2);
        telemetry.addData("Outtake2", outtakeRunning2);
        //test
        telemetry.update();
    }
}
