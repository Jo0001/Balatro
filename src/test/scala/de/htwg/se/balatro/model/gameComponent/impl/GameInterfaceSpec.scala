package de.htwg.se.balatro.model.gameComponent.impl

import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameInterfaceSpec extends AnyWordSpec with Matchers {

  "The GameInterface factory" should {
    "create a working game" in {
      val game = GameInterface(HandEvaluatorInterface())
      game.score() shouldBe 0
    }
  }
}
