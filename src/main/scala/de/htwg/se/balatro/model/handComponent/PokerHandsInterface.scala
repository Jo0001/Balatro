package de.htwg.se.balatro.model.handComponent

trait PokerHandsInterface {
  def hand(): PokerHandTypes
  def chips(): Int
  def mult(): Int
  def chipsTotal(): Int
  def scoreTotal(): Int
}
