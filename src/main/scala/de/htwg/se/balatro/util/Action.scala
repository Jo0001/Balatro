package de.htwg.se.balatro.util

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