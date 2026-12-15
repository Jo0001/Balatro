package de.htwg.se.balatro.view.webServerComponent.webServerImpl

import de.htwg.se.balatro.util.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class JsonProtocolSpec extends AnyWordSpec with Matchers {

  "JsonProtocol.parseAction" should {
    "parse simple actions" in {
      JsonProtocol.parseAction("""{"type":"play"}""") shouldBe Right(Action.Play)
      JsonProtocol.parseAction("""{"type":"sortSuit"}""") shouldBe Right(Action.SortSuit)
    }

    "turn card numbers into indices" in {
      JsonProtocol.parseAction("""{"type":"select","cards":[1,8]}""") shouldBe Right(Action.Select(List(0, 7)))
    }

    "reject card numbers that are not between 1 and 8" in {
      List("[0]", "[9]", "[1.5]", "[]").foreach { cards =>
        JsonProtocol.parseAction(s"""{"type":"select","cards":$cards}""") shouldBe
          Left("Card numbers must be between 1 and 8")
      }
    }

    "reject select without cards" in {
      JsonProtocol.parseAction("""{"type":"select"}""") shouldBe Left("select needs a list of cards")
    }

    "not allow clients to exit the program" in {
      JsonProtocol.parseAction("""{"type":"exit"}""") shouldBe Left("Unknown action 'exit'")
    }

    "reject messages that are not valid" in {
      List("hello", "[]", "{}", """{"type":1}""", """{"type":"select","cards":["a"]}""").foreach { message =>
        JsonProtocol.parseAction(message) shouldBe Left("Invalid message")
      }
    }
  }

  "JsonProtocol" should {
    "write the snapshot as a state message" in {
      val ace = CardSnapshot(selected = true, rank = "ACE", color = CardColor.BLACK, symbol = CardSymbol.SPADES)
      val snap = GameSnapshot(blindName = "Small", score = 40, goal = 100, reward = 3, ante = 1, maxAnte = 8,
        roundCounter = 2, hands = 3, discards = 4, chips = 5, multiplier = 1, chipsTotal = 16, handName = "High Card",
        handcards = List(ace), phase = Phase.Playing, lastError = Some(RoundError.NoCardsSelected), money = 7,
        deckView = List((ace.copy(selected = false), 0)))

      val json = ujson.read(JsonProtocol.stateMessage(snap))

      json("type").str shouldBe "state"
      json("phase").str shouldBe "Playing"
      json("score").num shouldBe 40
      json("round").num shouldBe 2
      json("money").num shouldBe 7
      json("lastError").str shouldBe "No cards selected"
      json("handCards")(0) shouldBe ujson.Obj("rank" -> "ACE", "suit" -> "SPADES", "color" -> "BLACK", "selected" -> true)
      json("deck")(0)("available").bool shouldBe false
    }

    "write null if there is no error" in {
      val snap = GameSnapshot("Small", 0, 100, 3, 1, 8, 1, 4, 4, 0, 0, 0, "", Nil, Phase.Playing, deckView = Nil)
      ujson.read(JsonProtocol.stateMessage(snap))("lastError").isNull shouldBe true
    }

    "write error messages" in {
      ujson.read(JsonProtocol.errorMessage("nope")) shouldBe ujson.Obj("type" -> "error", "message" -> "nope")
    }
  }
}
