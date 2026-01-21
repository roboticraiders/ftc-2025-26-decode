// Testing autonomous - robot only moves forwards
// Date: Nov. 14th, 2025
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.CRServo;

@Autonomous
public class Decode_autonomous_short_right extends LinearOpMode {
    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Drive motors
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


        ElapsedTime timer = new ElapsedTime();

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {





            // ############# REV LAUNCH MOTORS ###################

            if (timer.seconds() < 10) { // change for how much you want to move -
                outMotor.setPower(0.55);
            } else {
                // Stop motors
                outMotor.setPower(0);
            }

            // ########### MOVE BACKWARDS ##############

            if (timer.seconds() < 2) { // change for how much you want to move -
                double power = -0.3; // negative = backwards
                leftAntDrive.setPower(power);
                leftPostDrive.setPower(power);
                rightAntDrive.setPower(power);
                rightPostDrive.setPower(power);
            } else {
                // Stop motors
                leftAntDrive.setPower(0);
                leftPostDrive.setPower(0);
                rightAntDrive.setPower(0);
                rightPostDrive.setPower(0);
            }


            // ############# TURN ON INTAKE 2 ################


            if (timer.seconds() > 5 && timer.seconds() < 10) { // change for how much you want to move -
                intakeServo2.setPower(-1.0);   // intake
            } else {
                // Stop motors
                intakeServo2.setPower(0);   // stop
            }

            // ################### BRING UP PADDLE LEFT ##################

            if (timer.seconds() > 6 && timer.seconds() < 10) { // change for how much you want to move -
                paddleServo1.setPosition(0.4);   // adjust to your "up" position
            } else {
                // Stop motors
                paddleServo1.setPosition(0);
            }


            telemetry.addData("Time", timer.seconds());
            telemetry.update();
        }
    }

}
