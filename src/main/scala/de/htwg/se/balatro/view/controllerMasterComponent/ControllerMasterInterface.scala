package de.htwg.se.balatro.view.controllerMasterComponent

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface

trait ControllerMasterInterface {
  def start(): Unit
}

object ControllerMasterInterface {
  def apply(controller: ControllerInterface, port: Int = 8081): ControllerMasterInterface =
    new impl.ControllerMaster(controller, port)
}
