package de.htwg.se.balatro.view.discordPresenceComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class DiscordPresenceInterfaceSpec extends AnyWordSpec with Matchers with MockFactory {

  "The DiscordPresenceInterface factory" should {
    "create a DiscordPresence" in {
      DiscordPresenceInterface(stub[ControllerInterface]) shouldBe a[DiscordPresence]
    }
  }
}
