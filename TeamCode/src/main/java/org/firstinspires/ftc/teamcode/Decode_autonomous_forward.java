// Testing autonomous - robot only moves forwards
// Date: Nov. 14th, 2025
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous
public class Decode_autonomous_forward extends LinearOpMode {
    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Drive motors
        DcMotor rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        DcMotor rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        DcMotor leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        DcMotor leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");

        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);

        ElapsedTime timer = new ElapsedTime();

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {
            if (timer.seconds() < 1.0) { // change for how much you want to move -
                double power = -0.3; // negative = forwards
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

            telemetry.addData("Time", timer.seconds());
            telemetry.update();
        }
    }
}
