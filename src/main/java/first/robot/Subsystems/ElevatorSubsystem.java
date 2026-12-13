// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot.Subsystems;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.math.controller.ElevatorFeedforward;
import org.wpilib.math.system.DCMotor;
import org.wpilib.units.measure.Distance;

import first.robot.Robot;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.hardware.TalonFX;
import com.revrobotics.spark.SparkMax;

import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.mechanisms.Elevator;
import yams.core.gearing.GearBox;
import yams.core.gearing.MechanismGearing;
import yams.core.mechanisms.config.ElevatorConfig;
import yams.core.motorcontrollers.SmartMotorController;
import yams.core.motorcontrollers.enums.ControlMode;
import yams.core.motorcontrollers.enums.MotorMode;
import yams.core.motorcontrollers.remote.TalonFXWrapper;
import yams.core.telemetry.enums.TelemetryVerbosity;

import static org.wpilib.units.Units.Inches;
import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.Pounds;
import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.MetersPerSecondPerSecond;
import static org.wpilib.units.Units.Amps;

/** Add your docs here. */
public class ElevatorSubsystem implements Mechanism {
    // What the motor controller should do: its control mode, gains, gearing and
    // limits.

    private final SmartMotorControllerConfig smcConfig = new SmartMotorControllerConfig(this)
            .withControlMode(ControlMode.CLOSED_LOOP)
            // How far the carriage moves for each turn of the output shaft:
            // #25 chain has a 0.25 inch pitch, and the sprocket has 22 teeth,
            // so one turn moves the chain pitch x teeth = 5.5 inches.
            .withDrumRadius(Inches.of(0.25), 22)
            .withDrumRadius(Inches.of(0.25), 22) // #25 chain (0.25 inch pitch), 22 tooth sprocket
            .withDrumRadius(Inches.of(0.375), 16) // #35 chain (0.375 inch pitch), 16 tooth sprocket
            .withDrumRadius(Inches.of(0.875)) // a spool or drum with a 0.875 inch radius
            // Feedback constants (PID), on the real robot and in simulation.
            .withClosedLoopController(4, 0, 0)
            .withSimClosedLoopController(4, 0, 0)

            // Feedforward constants, on the real robot and in simulation.
            .withFeedforward(new ElevatorFeedforward(0, 0, 0))
            .withSimFeedforward(new ElevatorFeedforward(0, 0, 0))
            // The fastest the closed loop is allowed to move and accelerate the carriage.
            .withTrapezoidalProfile(MetersPerSecond.of(0.5), MetersPerSecondPerSecond.of(0.5))
            // Gearing from the motor rotor to the sprocket: a 3:1 stage and a 4:1 stage,
            // 12:1 in total.
            .withGearing(new MechanismGearing(GearBox.fromReductionStages(3, 4)))
            .withGearing(new MechanismGearing(GearBox.fromReductionStages(3, 4)))
            // A two stage cascading elevator: divides the 12:1 gearing above by 2.
            .withCascadingElevatorStages(2)
            .withMotorInverted(false)
            .withZeroPower(MotorMode.BRAKE)
            .withStatorCurrentLimit(Amps.of(40))// Where the carriage is when the robot turns on.
            .withStartingPosition(Meters.of(0))
            // The closed loop will not take the carriage past these heights.
            .withSoftLimits(Meters.of(0), Meters.of(2))
            // Telemetry name and how much to publish.
            .withTelemetry("ElevatorMotor", TelemetryVerbosity.HIGH);

    // The vendor motor controller object: a TalonFX with CAN ID 1.
    private final TalonFX motor = new TalonFX(1, Robot.canBus);

    // The SmartMotorController applies the config to the TalonFX, which drives one
    // Kraken.
    private final SmartMotorController motorController = new TalonFXWrapper(motor, DCMotor.getKrakenX60(1), smcConfig);

    private final ElevatorConfig elevatorConfig = new ElevatorConfig()
            // The hard stops, used by the simulation.
            .withHardLimits(Meters.of(0), Meters.of(3))
            // The weight of the carriage and everything on it, used by the simulation.
            .withCarriageWeight(Pounds.of(16))
            // Telemetry name and how much to publish.
            .withTelemetry("Elevator", TelemetryVerbosity.HIGH);

    // The elevator mechanism.
    private final Elevator elevator = new Elevator(elevatorConfig, motorController);

    /** Call this from Robot.robotPeriodic(), before the scheduler runs. */
    public void periodic() {
        // Publishes the elevator's telemetry, and applies anything changed through live
        // tuning.
        elevator.updateTelemetry();
    }

    /** Robot.simulationInit() runs this in its own Notifier, every robot loop. */
    public void simulationPeriodic() {
        // Runs the elevator's physics simulation.
        elevator.simIterate();
    }

    /** Go to a height and hold it. This command does not end on its own. */
    public Command setHeight(Distance height) {
        return elevator.setHeight(height);
    }

    /** Go to a height, and end once the carriage is within the tolerance of it. */
    public Command moveTo(Distance height, Distance tolerance) {
        return elevator.runTo(height, tolerance);
    }

    /**
     * Drive the elevator with a duty cycle from -1 to 1. The closed loop is not
     * used.
     */
    public Command set(double dutycycle) {
        return elevator.set(dutycycle);
    }

    /**
     * Hold a height at the lowest priority, so that any other elevator command can
     * interrupt it.
     */
    public Command hold(Distance height) {
        return run(coroutine -> coroutine.await(elevator.setHeight(height)))
                .withPriority(Command.LOWEST_PRIORITY)
                .named("Elevator Hold");
    }
}
