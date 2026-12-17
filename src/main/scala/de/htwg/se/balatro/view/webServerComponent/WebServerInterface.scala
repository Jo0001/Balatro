package de.htwg.se.balatro.view.webServerComponent

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.webServerComponent.impl.WebServer

trait WebServerInterface {
  def start(): Unit
}

object WebServerInterface {
  def apply(controller: ControllerInterface): WebServerInterface = new WebServer(controller)
}
