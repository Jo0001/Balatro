package de.htwg.se.balatro.controller.controllerComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.impl.MemoryGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface
import de.htwg.se.balatro.util.Phase
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerInterfaceSpec extends AnyWordSpec with Matchers {

  "The ControllerInterface factory" should {
    "create a working controller" in {
      val controller = ControllerInterface(
        GameInterface(HandEvaluatorInterface()),
        new MemoryGameStorageStrategy(),
        GameStateInterface())
      controller.gameSnapshot().phase shouldBe Phase.Playing
    }
  }
}
