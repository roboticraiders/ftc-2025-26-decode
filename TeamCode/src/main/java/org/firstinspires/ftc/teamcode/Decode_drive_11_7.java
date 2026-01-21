
// Code Purpose: Driving the robot, intaking, and launch
// Date: November 14th, 2025
// NT

// To initialize controller, press START on the controller and then A

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp
public class Decode_drive_11_7 extends LinearOpMode{

    //coefficient for total drive base speed
    double driveCoefficient = 1;

    // TOGGLE VARIABLES (intake, launch, outtake)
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


    double launchPower = 0.80;









    //initialize
    public void  runOpMode(){

        //Commented out for sake of testing safety; uncomment for function
        DcMotor rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        DcMotor rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        DcMotor leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        DcMotor leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");
        CRServo intakeServo = hardwareMap.crservo.get("intakeServo");
        CRServo intakeServo2 = hardwareMap.crservo.get("intakeServo2");
        CRServo intakeTransport = hardwareMap.crservo.get("intakeTransport");


        Servo paddleServo1 = hardwareMap.servo.get("paddleServo1");
        Servo paddleServo2 = hardwareMap.servo.get("paddleServo2");



        DcMotor outMotor   = hardwareMap.dcMotor.get("outMotor");




        // Mirror other servo to work properly
        paddleServo2.setDirection(Servo.Direction.REVERSE);





        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);

        paddleServo1.setPosition(0.0);
        paddleServo2.setPosition(0);










        //hit run on the phone
        waitForStart();
        while (opModeIsActive()){

            //driving the robot
            double drive  =  -gamepad1.left_stick_y;
            double strafe =  gamepad1.left_stick_x;
            double turn   =  gamepad1.right_stick_x;
            double frontLeftPower  = (drive + strafe + turn);
            double backLeftPower   = (drive - strafe + turn);
            double frontRightPower = (drive - strafe - turn);
            double backRightPower  = (drive + strafe - turn);



            // ===== INTAKE MECHANISM================

            // Toggle on and off intake with B button
            if (gamepad1.b && !bWasPressed) {
                intakeRunning = !intakeRunning;
                if (intakeRunning) outtakeRunning = false; // cancel outtake
                bWasPressed = true;
            } else if (!gamepad1.b) {
                bWasPressed = false;
            }


            // game pad 2 2nd intake
            if (gamepad2.b && !b2WasPressed) {
                intakeRunning2 = !intakeRunning2;
                if (intakeRunning2) outtakeRunning2 = false; // cancel outtake
                b2WasPressed = true;
            } else if (!gamepad2.b) {
                b2WasPressed = false;
            }


            // ===== LAUNCH MECHANISM================

            if (launchRunning) {
                outMotor.setPower(launchPower);
                intakeTransport.setPower(-1);  // shoot
            } else {
                outMotor.setPower(0.0);    // stop
                intakeTransport.setPower(0);

            }

            // ===== LAUNCH POWER MECHANISM================

            if (gamepad2.dpad_up) {
                launchPower = 0.80; // press up button for high power
            } else if (gamepad2.dpad_down){
                launchPower = 0.55; // down button for low power
            }



            // Launch rotor execute with gamepad1.y
            // Toggle on and off intake with y button
            if (gamepad2.y && !yWasPressed) {
                launchRunning = !launchRunning;
                yWasPressed = true;
            } else if (!gamepad2.y) {
                yWasPressed = false;
            }

            // OR to have more control  over the launch rotor about speed
            //

            // ===== OUTTAKE MECHANISM================
            if (gamepad1.x && !xWasPressed) {
                outtakeRunning = !outtakeRunning;
                if (outtakeRunning) intakeRunning = false; // cancel intake
                xWasPressed = true;
            } else if (!gamepad1.x) {
                xWasPressed = false;
            }

            if (gamepad2.x && !x2WasPressed) {
                outtakeRunning2 = !outtakeRunning2;
                if (outtakeRunning2) intakeRunning2 = false; // cancel intake
                x2WasPressed = true;
            } else if (!gamepad2.x) {
                x2WasPressed = false;
            }


            // ===== INTAKE / OUTTAKE SERVO CONTROL MECHANISM================

            // Decide servo power
            if (intakeRunning) {
                intakeServo.setPower(1.0);   // intake
            } else if (outtakeRunning) {
                intakeServo.setPower(-1); // outtake
            } else {
                intakeServo.setPower(0.0);    // stop
            }

            // Decide servo power for 2nd
            if (intakeRunning2) {
                intakeServo2.setPower(-1.0);   // intake
            } else if (outtakeRunning2) {
                intakeServo2.setPower(1); // outtake
            } else {
                intakeServo2.setPower(0.0);    // stop
            }



            // ===== PADDLE MECHANISM================


            // intake paddle to lift artifacts up to the launcher - left side
            if (gamepad2.left_bumper) {
                // Move paddle up
                paddleServo1.setPosition(0.4);   // adjust to your "up" position

            } else {

                paddleServo1.setPosition(0);
            }

            if (gamepad2.right_bumper) {
                // Move paddle up
                paddleServo2.setPosition(0.6);   // adjust to your "up" position

            } else {

                paddleServo2.setPosition(0);
            }










            //speed modulation
            // Checks if the driver is pressing the right trigger on the gamepad more than 25% of the way down.
                if (gamepad1.right_trigger>0.25) {
                    driveCoefficient = 0.3; // lowers speed
                }
                else {driveCoefficient = 0.75;}




                //send power
                rightAntDrive.setPower(Math.pow(frontRightPower, 3)*driveCoefficient);
                rightPostDrive.setPower(Math.pow(backRightPower, 3)*driveCoefficient);
                leftPostDrive.setPower(Math.pow(backLeftPower, 3)*driveCoefficient);
                leftAntDrive.setPower(Math.pow(frontLeftPower, 3)*driveCoefficient);


            //


                telemetry.update();
            }
        }
    }



