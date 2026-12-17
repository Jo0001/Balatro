package de.htwg.se.balatro.view.discordPresenceComponent

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.discordPresenceComponent.impl.DiscordPresence

trait DiscordPresenceInterface {
  def start(): Unit
}

object DiscordPresenceInterface {
  def apply(controller: ControllerInterface): DiscordPresenceInterface = new DiscordPresence(controller)
}
