package de.htwg.se.balatro.util

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsString, Json}

class JsonSpec extends AnyWordSpec with Matchers {

  "CardSymbol" should {
    "survive a json round trip" in {
      Json.toJson(CardSymbol.HEARTS) shouldBe JsString("HEARTS")
      JsString("HEARTS").as[CardSymbol] shouldBe CardSymbol.HEARTS
    }
  }

  "CardColor" should {
    "survive a json round trip" in {
      Json.toJson(CardColor.RED) shouldBe JsString("RED")
      JsString("RED").as[CardColor] shouldBe CardColor.RED
    }
  }

  "Phase" should {
    "survive a json round trip" in {
      Json.toJson(Phase.Playing) shouldBe JsString("Playing")
      JsString("Playing").as[Phase] shouldBe Phase.Playing
    }
  }

  "RoundError" should {
    "survive a json round trip" in {
      val error: RoundError = RoundError.NoCardsSelected
      Json.toJson(error) shouldBe JsString("NoCardsSelected")
      JsString("NoCardsSelected").as[RoundError] shouldBe RoundError.NoCardsSelected
    }
  }
}