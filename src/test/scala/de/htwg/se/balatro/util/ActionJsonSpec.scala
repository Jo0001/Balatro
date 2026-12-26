package de.htwg.se.balatro.util

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsError, Json}

class ActionJsonSpec extends AnyWordSpec with Matchers {

  private val all: List[Action] = List(Action.Select(List(0, 2)), Action.Select(Nil), Action.Play, Action.Discard,
    Action.Next, Action.Restart, Action.Undo, Action.Redo, Action.Exit, Action.ViewDeck, Action.Back,
    Action.SortRank, Action.SortSuit, Action.UnknownCommand)

  "The Action JSON" should {
    "survive a round trip for every action" in {
      all.foreach { action =>
        Json.toJson(action).as[Action] shouldBe action
      }
    }

    "reject an unknown action" in {
      Json.parse("""{"action": "fly"}""").validate[Action].isError shouldBe true
    }

    "name the unknown action in the error message" in {
      Json.parse("""{"action": "fly"}""").validate[Action] match {
        case JsError(errors) => errors.flatMap(_._2).map(_.message) should contain("Unknown action 'fly'")
        case other => fail(s"expected an error, got $other")
      }
    }

    "reject a select without indices" in {
      Json.parse("""{"action": "select"}""").validate[Action].isError shouldBe true
    }
  }
}