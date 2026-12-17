package de.htwg.se.balatro.view.guiComponent

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface

trait GUIInterface {
  def main(args: Array[String]): Unit
}

object GUIInterface {
  def apply(controller: ControllerInterface): GUIInterface = new impl.GUI(controller)
}
