package de.htwg.se.balatro.view.tuiComponent

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface

trait TUIInterface {
  def run(): Unit
}

object TUIInterface {
  def apply(controller: ControllerInterface): TUIInterface = new impl.TUI(controller)
}
