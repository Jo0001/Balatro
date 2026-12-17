package de.htwg.se.balatro.model.handComponent.impl

import de.htwg.se.balatro.model.handComponent.{HandEvaluatorInterface, PokerHandTypes}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class HandEvaluatorInterfaceSpec extends AnyWordSpec with Matchers {

  "The HandEvaluatorInterface factory" should {
    "create a working evaluator" in {
      val evaluator = HandEvaluatorInterface()
      evaluator.evaluate(List()).hand() shouldBe PokerHandTypes.EMPTY
    }
  }

}
