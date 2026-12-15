package de.htwg.se.balatro

import com.google.inject.AbstractModule
import com.google.inject.Singleton
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.fileStorageImpl.FileGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.handImpl.HandEvaluator
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import de.htwg.se.balatro.view.discordPresenceComponent.discordPresenceImpl.DiscordPresence
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import de.htwg.se.balatro.view.guiComponent.guiImpl.GUI
import de.htwg.se.balatro.view.tuiComponent.TUIInterface
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.TUI
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface
import de.htwg.se.balatro.view.webServerComponent.webServerImpl.WebServer
import net.codingwell.scalaguice.ScalaModule

class BalatroModul extends AbstractModule with ScalaModule {
  override def configure(): Unit = {
    bind(classOf[ControllerInterface]).to(classOf[Controller]).in(classOf[Singleton])
    bind(classOf[GameStorageStrategyInterface]).toInstance(new FileGameStorageStrategy())
    bind(classOf[GameInterface]).toInstance(model.gameComponent.gameImpl.Game.start(new HandEvaluator))
    bind(classOf[GameStateInterface]).to(classOf[controller.stateComponent.stateImpl.PlayingState])
    bind(classOf[TUIInterface]).to(classOf[TUI])
    bind(classOf[GUIInterface]).to(classOf[GUI])
    bind(classOf[DiscordPresenceInterface]).to(classOf[DiscordPresence])
    bind(classOf[WebServerInterface]).to(classOf[WebServer])
  }
}