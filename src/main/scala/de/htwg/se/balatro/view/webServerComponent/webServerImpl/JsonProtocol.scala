package de.htwg.se.balatro.view.webServerComponent.webServerImpl

import de.htwg.se.balatro.util.{Action, CardSnapshot, GameSnapshot}

import scala.util.{Failure, Success, Try}

/** Translates between the JSON messages of the websocket and the game.
  *
  * Client -> server: {"type": "play"}, {"type": "select", "cards": [1, 3]} (card numbers 1 to 8)
  * Server -> client: {"type": "state", ...} after every change, {"type": "error", "message": ...}
  */
object JsonProtocol {

  // Exit is missing on purpose: a client must not be able to stop the whole program
  private val simpleActions: Map[String, Action] = Map(
    "play" -> Action.Play,
    "discard" -> Action.Discard,
    "next" -> Action.Next,
    "restart" -> Action.Restart,
    "undo" -> Action.Undo,
    "redo" -> Action.Redo,
    "viewDeck" -> Action.ViewDeck,
    "back" -> Action.Back,
    "sortRank" -> Action.SortRank,
    "sortSuit" -> Action.SortSuit
  )

  def parseAction(message: String): Either[String, Action] =
    Try {
      val json = ujson.read(message)
      (json("type").str, json.obj.get("cards").map(_.arr.map(_.num).toList))
    } match {
      case Success(("select", Some(cards))) => parseSelect(cards)
      case Success(("select", None)) => Left("select needs a list of cards")
      case Success((name, _)) => simpleActions.get(name).toRight(s"Unknown action '$name'")
      case Failure(_) => Left("Invalid message")
    }

  private def parseSelect(cards: List[Double]): Either[String, Action] =
    if (cards.nonEmpty && cards.forall(c => c.isWhole && c >= 1 && c <= 8)) {
      Right(Action.Select(cards.map(_.toInt - 1)))
    } else {
      Left("Card numbers must be between 1 and 8")
    }

  def stateMessage(snap: GameSnapshot): String =
    ujson.Obj(
      "type" -> "state",
      "phase" -> snap.phase.toString,
      "blind" -> snap.blindName,
      "score" -> snap.score,
      "goal" -> snap.goal,
      "reward" -> snap.reward,
      "money" -> snap.money,
      "ante" -> snap.ante,
      "maxAnte" -> snap.maxAnte,
      "round" -> snap.roundCounter,
      "hands" -> snap.hands,
      "discards" -> snap.discards,
      "handName" -> snap.handName,
      "chips" -> snap.chips,
      "multiplier" -> snap.multiplier,
      "chipsTotal" -> snap.chipsTotal,
      "lastError" -> snap.lastError.map(e => ujson.Str(e.getMessage)).getOrElse(ujson.Null),
      "handCards" -> ujson.Arr.from(snap.handcards.map(cardJson)),
      "deck" -> ujson.Arr.from(snap.deckView.map { (card, available) =>
        val json = cardJson(card)
        json("available") = available == 1
        json
      })
    ).render()

  def errorMessage(message: String): String =
    ujson.Obj("type" -> "error", "message" -> message).render()

  private def cardJson(card: CardSnapshot): ujson.Obj =
    ujson.Obj(
      "rank" -> card.rank,
      "suit" -> card.symbol.toString,
      "color" -> card.color.toString,
      "selected" -> card.selected
    )
}
