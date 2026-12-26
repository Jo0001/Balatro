package de.htwg.se.balatro.view.controllerMasterComponent.impl

import cask.endpoints.WsChannelActor
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.view.controllerMasterComponent.ControllerMasterInterface
import play.api.libs.json.Json

import java.util.concurrent.ConcurrentHashMap
import scala.util.{Failure, Success, Try}

/** Master side. Sends the GameSnapshot as JSON to every client after each change
 * and executes the Actions the clients send as JSON. Same pattern as the web server, but with the snapshot format.
 */
class ControllerMaster(controller: ControllerInterface, serverPort: Int) extends cask.MainRoutes with ControllerMasterInterface with Observer {

  override def host: String = "0.0.0.0"

  override def port: Int = serverPort

  override def debugMode: Boolean = false

  private val clients = ConcurrentHashMap.newKeySet[WsChannelActor]()

  def start(): Unit =
    try {
      main(Array())
      controller.add(this)
      println(s"[Controller] Waiting for remote clients on ws://localhost:$port/ws")
    } catch {
      case e: Exception => println(s"[Controller] Could not start: ${e.getMessage}")
    }

  override def update(): Unit = {
    val json = Json.toJson(controller.gameSnapshot()).toString
    clients.forEach(_.send(cask.Ws.Text(json)))
  }

  @cask.websocket("/ws")
  def websocket(): cask.WebsocketResult =
    cask.WsHandler { client =>
      // one action at a time, the clients run in different threads
      controller.synchronized {
        clients.add(client)
        client.send(cask.Ws.Text(Json.toJson(controller.gameSnapshot()).toString))
      }
      cask.WsActor {
        case cask.Ws.Text(message) =>
          Try(Json.parse(message).as[Action]) match {
            case Success(Action.Exit | Action.UnknownCommand) => // a client must not be able to stop the master
            case Success(action) => controller.synchronized(controller.handle(action))
            case Failure(_) => println("[Controller] Ignored a message that is not an action")
          }
        case cask.Ws.Close(_, _) | cask.Ws.ChannelClosed() => clients.remove(client)
      }
    }

  initialize()
}