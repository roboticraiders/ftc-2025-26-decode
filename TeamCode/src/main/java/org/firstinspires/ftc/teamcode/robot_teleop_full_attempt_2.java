
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;



@TeleOp
public class robot_teleop_full_attempt_2 extends LinearOpMode{

    //this determines how fast the shoulder moves
    double shoulderIncrement = 0.4;
    double handIncrement = 0.6;
    //coefficient for total drive base speed
    double driveCoefficient = 0.75;

    //initialize
    public void runOpMode(){

        //get servos and motors from configuration

        Servo wrist = hardwareMap.get(Servo.class, "wrist");
        CRServo hand  = hardwareMap.get(CRServo.class, "hand");

        DcMotor shoulder1 = hardwareMap.dcMotor.get("shoulder1");
        DcMotor shoulder2 = hardwareMap.dcMotor.get("shoulder2");
        //Commented out for sake of testing safety; uncomment for function
        DcMotor rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        DcMotor rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        DcMotor leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        DcMotor leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");

        shoulder1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shoulder1.setDirection(DcMotor.Direction.REVERSE);
        shoulder2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shoulder2.setDirection(DcMotor.Direction.REVERSE);
        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);



        //scale and increments
        double shoulderScale = 0;
        double wrist_scale = 0;
        double handScale = 35;




//        hand.setPosition(0.35);

        //hit run
        waitForStart();
        while (opModeIsActive()){

            //drive train
            double drive  =  gamepad1.left_stick_y;
            double strafe = -gamepad1.left_stick_x;
            double turn   =  gamepad1.right_stick_x;
            double frontLeftPower  = (drive + strafe - turn);
            double backLeftPower   = (drive - strafe - turn);
            double frontRightPower = (drive - strafe + turn);
            double backRightPower  = (drive + strafe + turn);

            //Armjoystick
            double armjoystick = -gamepad2.left_stick_y;
            double wristjoystick = gamepad2.right_stick_y;

            //arm go up
            if (armjoystick > 0.2 && shoulderScale < 100 ){
                shoulderScale += shoulderIncrement;
            }
//            if(armjoystick > 0.2 && armjoystick < 0.5) {
//                shoulderScale += shoulderIncrement * 1.5;
//            }
//            if(armjoystick > 0.5){
//                shoulderScale += shoulderIncrement*2;
//            }

            //arm go down
            if (armjoystick < -0.2 && shoulderScale > 0){
                shoulderScale -= shoulderIncrement;
            }

//            if (armjoystick < 0 && armjoystick < 0.2){
//                shoulderScale -= shoulderIncrement;
//            }
//            if (armjoystick<0.2 && armjoystick < 0.5){
//                shoulderScale -= shoulderIncrement*1.5;
//            }
//            if(armjoystick < 0.5){
//                shoulderScale -= shoulderIncrement*2;
//            }'
            if (wristjoystick > 0.2 && wrist.getPosition() < 1){
                wrist.setPosition(wrist_scale + 0.1);
            }
            if(wristjoystick < -0.2 && wrist.getPosition() < 0){
                wrist.setPosition(wrist_scale - 0.1);
            }

            if (gamepad2.right_bumper) {hand.setPower(1);}
            if (gamepad2.left_bumper) {hand.setPower(-1);}
            if (gamepad2.left_bumper & gamepad2.right_bumper){hand.setPower(0);}


            if (gamepad2.y) {
                if (shoulderScale < 55) {shoulderScale += shoulderIncrement;}
                if (shoulderScale > 55) {shoulderScale -= shoulderIncrement;}
                wrist.setPosition(0.2);
            }


            //hand movement
            //this is so that the intake direction of the wheel is reversed appropriately
            //this code is also only to be used until we set the continuous servo
//            if (shoulderScale<70) {
//                //if (gamepad2.right_bumper) {hand.setPosition(0.0);}
//                //else {hand.setPosition(0.9);}
//                if (gamepad2.right_bumper) {handScale-=handIncrement;}
//                if (gamepad2.left_bumper) {handScale+=handIncrement;}
//            }
//            if (shoulderScale>70) {
//                //if (gamepad2.right_bumper) {hand.setPosition(0.9);}
//                //else {hand.setPosition(0.0);}
//                if (gamepad2.right_bumper) {handScale+=handIncrement;}
//                if (gamepad2.left_bumper) {handScale-=handIncrement;}
//            }
//
//            //arm movement
//            //down/default position
//            if (gamepad2.b) {
//                //shoulder
//                if (shoulderScale < 0.0) {shoulderScale = 0.0;}
//                if (shoulderScale > 0.0) {shoulderScale -= shoulderIncrement;}
//                //wrist
//                wrist.setPosition(0.1);
//            }
//            //within submersible position
//            if (gamepad2.x) {
//                if (shoulderScale < 95) {shoulderScale += shoulderIncrement;}
//                if (shoulderScale > 95) {shoulderScale -= shoulderIncrement;}
//                wrist.setPosition(0.1);
//            }
//            //reach to chambers HASNT BEEN TESTED
//            if (gamepad2.y) {
//                if (shoulderScale < 55) {shoulderScale += shoulderIncrement;}
//                if (shoulderScale > 55) {shoulderScale -= shoulderIncrement;}
//                wrist.setPosition(0.2);
//            }
            //picking up from ground
//            if (gamepad2.a){
//                if (shoulderScale < 0) {shoulderScale+=shoulderIncrement;}
//                if (shoulderScale > 0) {shoulderScale -= shoulderIncrement;}
//                wrist.setPosition(0.05);
//            }

            // shoulder with joy stick movement


            // for moving wrist when in submerisble
            if (gamepad2.left_trigger < 0){
               wrist.setPosition(0.85);
            }

            //hanging help
            double fudge = -gamepad2.right_trigger*10;

            //speed modulation
            if (gamepad1.right_bumper) {
                driveCoefficient = 0.3;
            }
            else {driveCoefficient = 0.9;}

            //failsafe
            if (gamepad2.dpad_down){
                shoulder1.setPower(-1);
                shoulder2.setPower(-1);
                sleep(2000);
                shoulder1.setPower(0);
                shoulder2.setPower(0);
                shoulder1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                shoulder2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            }


            //send power
            rightAntDrive.setPower(Math.pow(frontRightPower, 1)*driveCoefficient);
            rightPostDrive.setPower(Math.pow(backRightPower, 1)*driveCoefficient);
            leftPostDrive.setPower(Math.pow(backLeftPower, 1)*driveCoefficient);
            leftAntDrive.setPower(Math.pow(frontLeftPower, 1)*driveCoefficient);

            //arm power
            shoulder1.setPower(0.8);
            shoulder1.setTargetPosition((int)(1230 * (shoulderScale)/100));
            shoulder1.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            shoulder2.setPower(0.8);
            shoulder2.setTargetPosition((int)(1230 * (shoulderScale-fudge)/100));
            shoulder2.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            //hand position
            if (handScale>100) {handScale=100;} if (handScale<0){handScale=0;}


            //telemetry
            telemetry.addData("hand scale: ", handScale);
            telemetry.addData("right trigger: ", gamepad2.right_bumper);
            telemetry.addData("left trigger: ", gamepad2.left_bumper);
//            telemetry.addData("ShoulderScale:", shoulderScale);
            telemetry.update();
        }
    }
}



