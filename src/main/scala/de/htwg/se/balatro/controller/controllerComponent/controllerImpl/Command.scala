package de.htwg.se.balatro.controller.controllerComponent.controllerImpl

trait Command {
  def doStep(): Unit
  def undoStep(): Unit
  def redoStep(): Unit
}
