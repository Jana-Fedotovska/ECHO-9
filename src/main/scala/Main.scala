import scala.io.StdIn.readLine

@main def runEcho9(): Unit =


  val initialState = GameState(
    room = Room.Laboratory,
    oxygen = 85,
    inventory = Set.empty[String]
  )

  println("================================")
  println("           ECHO-9")
  println("      THE AWAKENING")
  println("================================")
  println("A.R.I.A.: Welcome back, Commander.")

  gameLoop(initialState)


def parseEnergyCells(input: String): Option[List[Int]] =

  val cellValues = Map(
    "A" -> 15,
    "B" -> 25,
    "C" -> 40,
    "D" -> 10
  )

  val selected = input.trim.toUpperCase
    .split("\\s+")
    .toList

  val values = selected.map(cellValues.get)

  if selected.distinct.size != selected.size then
    None
  else if values.forall(_.isDefined) then
    Some(values.flatten)
  else
    None

def gameLoop(state: GameState): Unit =

  println("\n========== STATUS ==========")
  println(s"Location: ${state.room}")
  println(s"Oxygen: ${state.oxygen}%")

  println("\nAvailable actions:")
  println("1. Inspect room")
  println("2. Collect Keycard")
  println("3. Enter Reactor")
  println("4. Check inventory")
  println("5. Activate Reactor")
  println("6. Exit game")

  print("\nChoose action: ")

  val input = readLine()

  input match
    case "1" =>
      println("You are in a research laboratory.")
      gameLoop(state)

    case "2" =>
      val nextState =
        GameLogic.update(state, Action.CollectKeycard)

      if nextState == state then
        println("No Keycard collected.")
      else
        println("Keycard collected!")

      gameLoop(nextState)

    case "3" =>
      val nextState =
        GameLogic.update(state, Action.EnterReactor)

      if nextState.room == state.room then
        println("A.R.I.A.: Access denied!")
      else
        println("A.R.I.A.: Access granted!")

      gameLoop(nextState)

    case "4" =>
      println(s"Inventory: ${state.inventory}")
      gameLoop(state)

    case "5" =>
      if state.room != Room.Reactor then
        println("A.R.I.A.: You must enter the Reactor first.")
        gameLoop(state)

      else if state.reactorOnline then
        println("A.R.I.A.: Reactor is already online.")
        gameLoop(state)

      else
        println("\nA.R.I.A.: Exactly 50 energy units required.")
        println("Available cells:")
        println("A = 15, B = 25, C = 40, D = 10")
        print("Select cells (example: C D): ")

        val selection = readLine()

        val nextState =
          Option(selection).flatMap(parseEnergyCells) match
            case Some(cells) =>
              GameLogic.activateReactor(state, cells)

            case None =>
              println("Invalid selection!")
              state

        if nextState.reactorOnline then
          println("\nREACTOR ACTIVATED!")
          println("A.R.I.A.: Power systems restored.")
        else
          println("Reactor activation failed.")

        gameLoop(nextState)

    case "6" =>
      println("A.R.I.A.: Goodbye, Commander.")

    case _ =>
      println("Unknown command.")
      gameLoop(state)