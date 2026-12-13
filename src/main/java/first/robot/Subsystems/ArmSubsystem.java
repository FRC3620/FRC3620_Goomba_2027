// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot.Subsystems;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.DegreesPerSecond;
import static org.wpilib.units.Units.DegreesPerSecondPerSecond;
import static org.wpilib.units.Units.Feet;

import com.ctre.phoenix6.hardware.TalonFX;

import first.robot.Robot;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.math.controller.ArmFeedforward;
import org.wpilib.math.system.DCMotor;
import org.wpilib.units.measure.Angle;

import yams.commands3.config.SmartMotorControllerConfig;
import yams.core.gearing.GearBox;
import yams.core.gearing.MechanismGearing;
import yams.core.mechanisms.config.ArmConfig;
import yams.commands3.mechanisms.Arm;
import yams.core.motorcontrollers.SmartMotorController;
import yams.core.motorcontrollers.enums.ControlMode;
import yams.core.motorcontrollers.enums.MotorMode;
import yams.core.motorcontrollers.remote.TalonFXWrapper;
import yams.core.telemetry.enums.TelemetryVerbosity;

public class ArmSubsystem implements Mechanism {

  private final SmartMotorControllerConfig smcConfig = new SmartMotorControllerConfig(this)
      .withControlMode(ControlMode.CLOSED_LOOP)
      // Feedback constants (PID), on the real robot and in simulation.
      .withClosedLoopController(50, 0, 0)
      .withSimClosedLoopController(50, 0, 0)

      // Feedforward constants, on the real robot and in simulation.
      .withFeedforward(new ArmFeedforward(0, 0, 0))
      .withSimFeedforward(new ArmFeedforward(0, 0, 0))
      // The fastest the closed loop is allowed to move and accelerate the arm.
      .withTrapezoidalProfile(DegreesPerSecond.of(90), DegreesPerSecondPerSecond.of(45))
      // Gearing from the motor rotor to the arm: a 3:1 stage and a 4:1 stage, 12:1 in
      // total.
      .withGearing(new MechanismGearing(GearBox.fromReductionStages(3, 4)))
      .withMotorInverted(false)
      .withZeroPower(MotorMode.BRAKE)
      .withStatorCurrentLimit(Amps.of(40))
      // Where the arm is when the robot turns on.
      .withStartingPosition(Degrees.of(-5))
      // The closed loop will not take the arm past these angles.
      .withSoftLimits(Degrees.of(-20), Degrees.of(30))
      // Telemetry name and how much to publish.
      .withTelemetry("ArmMotor", TelemetryVerbosity.HIGH);

  // The vendor motor controller object: a TalonFX with CAN ID 1.
  private final TalonFX motor = new TalonFX(1, Robot.canBus);

  // The SmartMotorController applies the config to the TalonFX, which drives one
  // Kraken.
  private final SmartMotorController motorController = new TalonFXWrapper(motor, DCMotor.getKrakenX60(1), smcConfig);

  private final ArmConfig armConfig = new ArmConfig()
      // The hard stops, used by the simulation.
      .withHardLimits(Degrees.of(-30), Degrees.of(40))
      // The length of the arm, used by the simulation.
      .withLength(Feet.of(3))
      // Telemetry name and how much to publish.
      .withTelemetry("Arm", TelemetryVerbosity.HIGH);

  private final Arm arm = new Arm(armConfig, motorController);

  public void periodic() {
    // This method will be called once per scheduler run
    // Publishes the arm's telemetry, and applies anything changed through live
    // tuning.
    arm.updateTelemetry();
  }

  /** Robot.simulationInit() runs this in its own Notifier, every robot loop. */
  public void simulationPeriodic() {
    // Runs the arm's physics simulation.
    arm.simIterate();
  }

  /** Go to an angle and hold it. This command does not end on its own. */
  public Command setAngle(Angle angle) {
    return arm.setAngle(angle);
  }

  /** Go to an angle, and end once the arm is within the tolerance of it. */
  public Command moveTo(Angle angle, Angle tolerance) {
    return arm.runTo(angle, tolerance);
  }

  /**
   * Drive the arm with a duty cycle from -1 to 1. The closed loop is not used.
   */
  public Command set(double dutycycle) {
    return arm.set(dutycycle);
  }

  /**
   * Hold an angle at the lowest priority, so that any other arm command can
   * interrupt it.
   */
  public Command hold(Angle angle) {
    return run(coroutine -> coroutine.await(arm.setAngle(angle)))
        .withPriority(Command.LOWEST_PRIORITY)
        .named("Arm Hold");
  }
}
