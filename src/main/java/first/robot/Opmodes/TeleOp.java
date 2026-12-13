package first.robot.Opmodes;

import static org.wpilib.units.Units.Meters;

import org.wpilib.opmode.OpMode;

import first.Joysticks.XBox;
import first.robot.Robot;

public class TeleOp implements OpMode {

  public TeleOp(Robot robot) {
    // Hold a height while the bottom (A) or right (B) face button is held.
    robot.driverJoystick.button(XBox.ButtonId.A).whileTrue(robot.elevator.setHeight(Meters.of(0.5)));
    robot.driverJoystick.button(XBox.ButtonId.B).whileTrue(robot.elevator.setHeight(Meters.of(1)));
    // Drive the elevator up or down while the left (X) or top (Y) face button is held.
    robot.driverJoystick.button(XBox.ButtonId.X).whileTrue(robot.elevator.set(0.3));
    robot.driverJoystick.button(XBox.ButtonId.Y).whileTrue(robot.elevator.set(-0.3));
  }
}