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
@Config
public class Decode_test extends OpMode {

    // ===== DRIVE =====
    double driveCoefficient = 1;

    DcMotor rightAntDrive, rightPostDrive, leftPostDrive, leftAntDrive;

    // ===== INTAKE / OUTTAKE =====
    boolean intakeRunning = false;
    boolean intakeRunning2 = false;
    boolean outtakeRunning = false;
    boolean outtakeRunning2 = false;

    boolean launchRunning = false;

    CRServo intakeServo, intakeServo2, intakeTransport;

    // ===== PADDLES =====
    Servo paddleServo1, paddleServo2;

    // ===== LAUNCHER (PIDF) =====
    DcMotorEx B;

    public static double highVelocity = 1400;
    double lowVelocity = 1300;
    double curTargetVelocity = highVelocity;

    double P = -2;
    double F = -16;

    @Override
    public void init() {

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        // ===== DRIVE MOTORS =====
        rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");

        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);

        // ===== INTAKE SERVOS =====
        intakeServo = hardwareMap.crservo.get("intakeServo");
        intakeServo2 = hardwareMap.crservo.get("intakeServo2");
        intakeTransport = hardwareMap.crservo.get("intakeTransport");

        // ===== PADDLES =====
        paddleServo1 = hardwareMap.servo.get("paddleServo1");
        paddleServo2 = hardwareMap.servo.get("paddleServo2");
        paddleServo2.setDirection(Servo.Direction.REVERSE);

        paddleServo1.setPosition(0);
        paddleServo2.setPosition(0);

        // ===== LAUNCHER MOTOR (PIDF) =====
        B = hardwareMap.get(DcMotorEx.class, "B");
        B.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        PIDFCoefficients pidf = new PIDFCoefficients(P, 0, 0, F);
        B.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
        B.setDirection(DcMotorSimple.Direction.REVERSE);


        telemetry.addLine("TeleOp Initialized");
    }

    @Override
    public void loop() {

        // ============================================================
        // ====================== DRIVING ==============================
        // ============================================================

        double drive  = -gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double turn   = gamepad1.right_stick_x;

        double frontLeftPower  = drive + strafe + turn;
        double backLeftPower   = drive - strafe + turn;
        double frontRightPower = drive - strafe - turn;
        double backRightPower  = drive + strafe - turn;

        driveCoefficient = (gamepad1.right_trigger > 0.25) ? 0.3 : 0.75;

        rightAntDrive.setPower(Math.pow(frontRightPower, 3) * driveCoefficient);
        rightPostDrive.setPower(Math.pow(backRightPower, 3) * driveCoefficient);
        leftPostDrive.setPower(Math.pow(backLeftPower, 3) * driveCoefficient);
        leftAntDrive.setPower(Math.pow(frontLeftPower, 3) * driveCoefficient);


        // ============================================================
        // ====================== INTAKE ===============================
        // ============================================================

        if (gamepad1.bWasPressed()) {
            intakeRunning = !intakeRunning;
            if (intakeRunning) outtakeRunning = false;
        }

        if (gamepad2.bWasPressed()) {
            intakeRunning2 = !intakeRunning2;
            if (intakeRunning2) outtakeRunning2 = false;
        }


        // ============================================================
        // ====================== OUTTAKE ==============================
        // ============================================================

        if (gamepad1.xWasPressed()) {
            outtakeRunning = !outtakeRunning;
            if (outtakeRunning) intakeRunning = false;
        }

        if (gamepad2.xWasPressed()) {
            outtakeRunning2 = !outtakeRunning2;
            if (outtakeRunning2) intakeRunning2 = false;
        }


        // ============================================================
        // ====================== LAUNCHER =============================
        // ============================================================

        // Toggle launcher on/off
        if (gamepad2.yWasPressed()) {
            launchRunning = !launchRunning;
        }

        // Switch between high/low velocity
        if (gamepad2.dpad_up) curTargetVelocity = highVelocity;
        if (gamepad2.dpad_down) curTargetVelocity = lowVelocity;




        // Run launcher
        if (launchRunning) {
            B.setVelocity(curTargetVelocity);
            intakeTransport.setPower(-1);
        } else {
            B.setVelocity(0);
            intakeTransport.setPower(0);
        }




        // ============================================================
        // ====================== SERVO POWER ==========================
        // ============================================================

        intakeServo.setPower(
                intakeRunning ? 1 :
                        outtakeRunning ? -1 : 0
        );

        intakeServo2.setPower(
                intakeRunning2 ? -1 :
                        outtakeRunning2 ? 1 : 0
        );


        // ============================================================
        // ====================== PADDLES ==============================
        // ============================================================

        paddleServo1.setPosition(gamepad2.left_bumper ? 0.4 : 0);
        paddleServo2.setPosition(gamepad2.right_bumper ? 0.6 : 0);


        // ============================================================
        // ====================== TELEMETRY ============================
        // ============================================================

        telemetry.addData("Launcher Target", curTargetVelocity);
        telemetry.addData("Launcher Velocity", B.getVelocity());
        telemetry.addData("P", P);
        telemetry.addData("F", F);

        telemetry.addData("Intake1", intakeRunning);
        telemetry.addData("Outtake1", outtakeRunning);
        telemetry.addData("Intake2", intakeRunning2);
        telemetry.addData("Outtake2", outtakeRunning2);

        telemetry.update();
    }
}
