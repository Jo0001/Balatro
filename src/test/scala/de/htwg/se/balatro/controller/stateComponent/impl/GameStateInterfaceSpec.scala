package de.htwg.se.balatro.controller.stateComponent.impl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.util.Phase
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameStateInterfaceSpec extends AnyWordSpec with Matchers {

  "The GameStateInterface factory" should {
    "create a working gameState" in {
      val state = GameStateInterface()
      state.phase() shouldBe Phase.Playing
    }

    "create the matching state for every phase" in {
      Phase.values.foreach { phase =>
        GameStateInterface.fromPhase(phase).phase() shouldBe phase
      }
    }
  }

}