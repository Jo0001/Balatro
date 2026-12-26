package de.htwg.se.balatro

import com.google.inject.AbstractModule
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import net.codingwell.scalaguice.ScalaModule

class BalatroModul(storage: GameStorageInterface = GameStorageInterface.jsonFile()) extends AbstractModule with ScalaModule {

  override def configure(): Unit = {
    install(new BalatroModulServer(storage))
    install(new BalatroModulViews)
  }
}