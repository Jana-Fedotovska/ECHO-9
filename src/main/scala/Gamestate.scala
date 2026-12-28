
enum Room {
  case CryoChamber, Laboratory, Reactor, EscapePod
}

enum Action {
  case InspectRoom
  case CollectKeycard
  case CollectOxygenTank
  case EnterLaboratory
  case EnterReactor
  case EnterEscapePod
  case CheckInventory
  case ExitGame
  case ActivateReactor(cells: List[Int])
}

case class GameState(
    room: Room,
    oxygen: Int,
    inventory: Set[String],
    reactorOnline: Boolean = false
)
