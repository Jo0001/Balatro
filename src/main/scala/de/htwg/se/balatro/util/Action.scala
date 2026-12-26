package de.htwg.se.balatro.util

import play.api.libs.json.*

enum Action:
  case Select(indices: List[Int])
  case Play
  case Discard
  case Next
  case Restart
  case Undo
  case Redo
  case Exit
  case ViewDeck
  case Back
  case SortRank
  case SortSuit
  case UnknownCommand

object Action:
  private lazy val names: Map[String, Action] = Map(
    "play" -> Play,
    "discard" -> Discard,
    "next" -> Next,
    "restart" -> Restart,
    "undo" -> Undo,
    "redo" -> Redo,
    "exit" -> Exit,
    "viewDeck" -> ViewDeck,
    "back" -> Back,
    "sortRank" -> SortRank,
    "sortSuit" -> SortSuit,
    "unknownCommand" -> UnknownCommand
  )

  given Writes[Action] = Writes {
    case Select(indices) =>
      JsObject(Seq("action" -> JsString("select"), "indices" -> JsArray(indices.map(i => JsNumber(i)))))
    case other =>
      JsObject(Seq("action" -> JsString(names.collectFirst { case (name, a) if a == other => name }.get)))
  }

  given Reads[Action] = Reads { json =>
    (json \ "action").validate[String].flatMap[Action] {
      case "select" => (json \ "indices").validate[List[Int]].map(Select(_))
      case name => names.get(name).map(a => JsSuccess(a)).getOrElse(JsError(s"Unknown action '$name'"))
    }
  }