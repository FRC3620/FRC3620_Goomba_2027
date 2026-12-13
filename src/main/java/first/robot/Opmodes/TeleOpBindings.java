// Copyright (c) 2026 Yet Another Software Suite
// SPDX-License-Identifier: LGPL-3.0-or-later
// Ported from the WCP 2026 Competitive Concept (MIT, see LICENSE-WCP).

package first.robot.Opmodes;

import first.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.button.CommandNiDsXboxController;

/**
 * Bindings shared by every teleop opmode, with the original WCP buttons. Call
 * from an opmode constructor so they are
 * opmode-scoped. Homing is bound in {@link Robot}.
 */
final class TeleopBindings {
    private TeleopBindings() {
        throw new UnsupportedOperationException("This is a utility class!");
    }

    /**
     * Bind the shooting, intake, hanger, and field centric reset controls.
     *
     * @param robot The robot.
     */
    /*static void bindMechanisms(Robot robot) {
        final CommandNiDsXboxController driver = robot.driver;

        // Hold a height while the bottom (A) or right (B) face button is held.
        robot.exampleController.faceDown().whileTrue(robot.elevator.setHeight(Meters.of(0.5)));
        robot.exampleController.faceRight().whileTrue(robot.elevator.setHeight(Meters.of(1)));
        // Drive the elevator up or down while the left (X) or top (Y) face button is
        // held.
        robot.exampleController.faceLeft().whileTrue(robot.elevator.set(0.3));
        robot.exampleController.faceUp().whileTrue(robot.elevator.set(-0.3));
        // The drive input stream aims at the hub while the right trigger is held.

    }
*/}
