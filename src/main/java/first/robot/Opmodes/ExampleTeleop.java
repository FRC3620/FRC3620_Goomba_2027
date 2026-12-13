package first.robot.Opmodes;

import first.joysticks.OdoIdsXBox;
import first.robot.Robot;	
	import static org.wpilib.units.Units.Meters;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.opmode.OpMode;
	import org.wpilib.opmode.Teleop;

	import first.robot.Subsystems.ElevatorSubsystem;


	
	@Teleop
	public class ExampleTeleop implements OpMode {


	  public ExampleTeleop(Robot robot) {

		robot.driverJoystick.button(OdoIdsXBox.ButtonId.A).whileTrue(robot.elevator.setHeight(Meters.of(2)));
		robot.driverJoystick.button(OdoIdsXBox.ButtonId.B).onTrue(robot.elevator.set(0.3));
		robot.driverJoystick.button(OdoIdsXBox.ButtonId.X).whileTrue(robot.elevator.setHeight(Meters.of(0.2)));

	  }
	}