package de.htwg.se.balatro

import com.google.inject.AbstractModule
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
    install(new BalatroModulServer)
    bind(classOf[TUIInterface]).to(classOf[TUI])
    bind(classOf[GUIInterface]).to(classOf[GUI])
    bind(classOf[DiscordPresenceInterface]).to(classOf[DiscordPresence])
    bind(classOf[WebServerInterface]).to(classOf[WebServer])
  }
}