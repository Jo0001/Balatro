package de.htwg.se.balatro.controller.controllerComponent.impl

trait Command {
  def doStep(): Unit
  def undoStep(): Unit
  def redoStep(): Unit
}
