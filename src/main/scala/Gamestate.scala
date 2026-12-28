enum Room:
    case CryoChamber
    case Laboratory
    case Reactor
    case EscapePod

case class GameState(
    room: Room,
    oxygen: Int,
    inventory: Set[String],
    reactorOnline: Boolean = false
)

enum Action:
  case InspectRoom
  case CollectKeycard
  case EnterReactor
  case CheckInventory
  case ActivateReactor
  case ExitGame