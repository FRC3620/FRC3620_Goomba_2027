// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import static org.wpilib.units.Units.Degrees;

import java.util.ArrayList;
import java.util.List;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandGamepad;
import org.wpilib.epilogue.Epilogue;
import org.wpilib.epilogue.Logged;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.hardware.bus.CAN;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.system.Notifier;
import org.wpilib.telemetry.Telemetry;

import com.ctre.phoenix6.CANBus;

import first.joysticks.OdoJoystick;
import first.robot.Subsystems.ArmSubsystem;
import first.robot.Subsystems.ElevatorSubsystem;
import static org.wpilib.units.Units.Meters;

import org.wpilib.driverstation.Joystick;


@Logged
public class Robot extends OpModeRobot {

  public final ArmSubsystem arm = new ArmSubsystem();
  public OdoJoystick driverJoystick;
// A field of Robot.
  public final ElevatorSubsystem elevator = new ElevatorSubsystem();

       public static CANBus canBus = new CANBus(CANPort.CAN_D0);




// In robotPeriodic(), before scheduler.run():

// In simulationInit():

  // The scheduler that runs every command.
  private final Scheduler scheduler = Scheduler.getDefault();
  // Each mechanism's simulation Notifier, kept so that it is not garbage collected.
  private final List<Notifier> simulationNotifiers = new ArrayList<>();

  public Robot() {
    arm.setDefaultCommand(arm.hold(Degrees.of(0)));
    makeJoystick();
    elevator.setDefaultCommand(elevator.hold(Meters.of(0)));
  }

 @Override
  public void robotPeriodic() {
    // Runs every loop, on the robot and in simulation.
    // Update the mechanism before the scheduler runs its commands.
    arm.periodic();

    elevator.periodic();

    scheduler.run();
    // Publish the scheduler, so that a dashboard shows which commands are running.
    Telemetry.log("Scheduler", scheduler, Scheduler.proto);
  }

  @Override
  public void simulationInit() {
    // Runs once, when the simulation starts.
    // Run each mechanism's simulation in its own Notifier, every robot loop.
    startSimulation("Arm", arm::simulationPeriodic);
    startSimulation("Elevator", elevator::simulationPeriodic);
  }

  /** Runs a mechanism's simulation in its own Notifier, every robot loop period. */
  private void startSimulation(String name, Runnable simulationPeriodic) {
    Notifier notifier = new Notifier(simulationPeriodic);
    notifier.setName(name + " Simulation");
    notifier.startPeriodic(getPeriod());
    simulationNotifiers.add(notifier);
  }

  private void makeJoystick(){
    driverJoystick = new OdoJoystick(new Joystick(0));
  }

}
