package de.htwg.se.balatro.view.discordPresenceComponent.discordPresenceImpl

import com.google.inject.Inject
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.util.Observer
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import dev.firstdark.rpc.DiscordRpc
import dev.firstdark.rpc.enums.{ActivityType, ErrorCode}
import dev.firstdark.rpc.handlers.RPCEventHandler
import dev.firstdark.rpc.models.{DiscordRichPresence, User}


class DiscordPresence @Inject()(controller: ControllerInterface) extends DiscordPresenceInterface with Observer {
  private val applicationId = "1578079413956902922"
  private val startTimestamp = System.currentTimeMillis() / 1000
  private lazy val rpc = new DiscordRpc()
  private var rpcReady = false
  private var pending: Option[DiscordRichPresence] = None

  private val handler = new RPCEventHandler {
    override def ready(user: User): Unit = {
      rpcReady = true
      pending.foreach(rpc.updatePresence)
    }

    override def disconnected(errorCode: ErrorCode, message: String): Unit = {
      rpcReady = false
      println(s"[Discord] Disconnected: $errorCode - $message")
    }

    override def errored(errorCode: ErrorCode, message: String): Unit =
      println(s"[Discord] Error: $errorCode - $message")
  }

  def start(): Unit =
    try {
      rpc.setDebugMode(false)
      rpc.init(applicationId, handler, false)
      controller.add(this)
    } catch {
      case e: Exception => println(s"[Discord] Could not start: ${e.getMessage}")
    }

  def update(): Unit = {
    val snap = controller.gameSnapshot()
    val presence = DiscordRichPresence.builder()
      .details(s"Round ${snap.roundCounter}")
      .state(s"Ante ${snap.ante}/${snap.maxAnte}")
      .largeImageKey("logo")
      .smallImageKey(snap.blindName.toLowerCase)
      .smallImageText(s"${snap.blindName} Blind")
      .activityType(ActivityType.PLAYING)
      .startTimestamp(startTimestamp)
      .build()

    pending = Some(presence)
    if (rpcReady) rpc.updatePresence(presence)
  }
}