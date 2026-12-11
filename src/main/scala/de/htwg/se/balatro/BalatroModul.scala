package de.htwg.se.balatro

import com.google.inject.AbstractModule
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.fileStorageImpl.FileGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.handImpl.HandEvaluator
import net.codingwell.scalaguice.ScalaModule

class BalatroModul extends AbstractModule with ScalaModule {
  override def configure(): Unit = {
    bind(classOf[GameStorageStrategyInterface]).toInstance(new FileGameStorageStrategy())
    bind(classOf[GameInterface]).toInstance(model.gameComponent.gameImpl.Game.start(new HandEvaluator))
    bind(classOf[GameStateInterface]).to(classOf[controller.stateComponent.stateImpl.PlayingState])
  }
}