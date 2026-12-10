package de.htwg.se.balatro.controller.controllerComponent

import de.htwg.se.balatro.util.{Action, GameSnapshot, Observer}

trait ControllerInterface {
  def handle(action: Action): Unit
  def gameSnapshot(): GameSnapshot
  def add(s: Observer): Unit
  def remove(s: Observer): Unit
  def notifyObservers(): Unit
}