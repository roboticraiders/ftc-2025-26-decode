// Decode Cam Test
// Season 2025-2026
// Purpose: Testing camera, coordinating movements depending on April Tag ID.
// NT
//

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@Autonomous(name="AprilTag Auto Drive", group="Vision")
public class DecodeCamTest extends LinearOpMode {

    // SETTING UP THE CAMERA

    private VisionPortal visionPortal;
    private AprilTagProcessor aprilTag;

    // Motors
    private DcMotor rightAntDrive, rightPostDrive, leftPostDrive, leftAntDrive;

    @Override
    public void runOpMode() {

        // Map motors
        rightAntDrive  = hardwareMap.dcMotor.get("rightAntDrive");
        rightPostDrive = hardwareMap.dcMotor.get("rightPostDrive");
        leftPostDrive  = hardwareMap.dcMotor.get("leftPostDrive");
        leftAntDrive   = hardwareMap.dcMotor.get("leftAntDrive");

        // Reverse left side so forward power makes robot go forward
        leftAntDrive.setDirection(DcMotor.Direction.REVERSE);
        leftPostDrive.setDirection(DcMotor.Direction.REVERSE);

        // AprilTag setup
        aprilTag = new AprilTagProcessor.Builder()
                .setDrawAxes(true)
                .setDrawTagOutline(true)
                .setDrawTagID(true)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "decodeCam"))
                .addProcessor(aprilTag)
                .build();

        telemetry.addLine("AprilTag init complete");
        telemetry.update();

        waitForStart();

        // Decide which tag we see at init
        int tagIdSeen = -1;
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (detections.size() > 0) {
            tagIdSeen = detections.get(0).id;
        }

        telemetry.addData("Detected Tag", tagIdSeen);
        telemetry.update();

        // Timer for movement
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        // Branch movement based on tag ID
        if (tagIdSeen == 21) {
            aprilTag21GPP(timer);
        } else if (tagIdSeen == 22) {
            aprilTag22PGP(timer);
        } else if (tagIdSeen == 23) {
            aprilTag23PPG(timer);
        }

        // Stop motors at end
        stopMotors();
        visionPortal.close();
    }

    // ######## PGP, PPG, GPP refers to the color of the artifacts (G = green, P = purple) ########
    private void aprilTag21GPP(ElapsedTime timer) {
        while (opModeIsActive() && timer.seconds() < 2.0) {
            setAllPower(0.3);
            telemetry.addData("Driving", "21");
            telemetry.update();
        }
    }


    private void aprilTag22PGP(ElapsedTime timer) {
        while (opModeIsActive() && timer.seconds() < 2.0) {
            // left strafe example (adjust for your drivetrain type)
            leftAntDrive.setPower(-0.3);
            leftPostDrive.setPower(0.3);
            rightAntDrive.setPower(0.3);
            rightPostDrive.setPower(-0.3);
            telemetry.addData("Driving", "22");
            telemetry.update();
        }
    }

    private void aprilTag23PPG(ElapsedTime timer) {
        while (opModeIsActive() && timer.seconds() < 2.0) {
            // right strafe example (adjust for your drivetrain type)
            leftAntDrive.setPower(0.3);
            leftPostDrive.setPower(-0.3);
            rightAntDrive.setPower(-0.3);
            rightPostDrive.setPower(0.3);
            telemetry.addData("Driving", "23");
            telemetry.update();
        }
    }


    // code to control all motors at once to avoid repetition
    private void setAllPower(double power) {
        leftAntDrive.setPower(power);
        leftPostDrive.setPower(power);
        rightAntDrive.setPower(power);
        rightPostDrive.setPower(power);
    }


    // stop motors at end code
    private void stopMotors() {
        setAllPower(0);
    }
}
