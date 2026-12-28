
import scala.io.StdIn.readLine
import scala.annotation.tailrec

// Convert player input into energy cell values
def parseEnergyCells(input: String): Option[List[Int]] = {

  val cellValues = Map(
    "A" -> 15,
    "B" -> 25,
    "C" -> 40,
    "D" -> 10
  )

  val selected =
    input.trim.toUpperCase.split("\\s+").toList

  val values = selected.map(cellValues.get)

  if (selected.distinct.size != selected.size) {
    None
  } else if (values.forall(_.isDefined)) {
    Some(values.flatten)
  } else {
    None
  }
}

// Display game information
def showStatus(state: GameState): Unit = {

  println("\n========== ECHO-9 STATUS ==========")
  println(s"Location: ${state.room}")
  println(s"Oxygen: ${state.oxygen}%")

  val reactorStatus =
    if (state.reactorOnline) "ONLINE"
    else "OFFLINE"

  println(s"Reactor: $reactorStatus")
  println("===================================")
}

// Display player choices
def showMenu(): Unit = {

  println("\nAvailable actions:")
  println("1. Inspect room")
  println("2. Collect Keycard")
  println("3. Enter Reactor")
  println("4. Check inventory")
  println("5. Activate Reactor")
  println("6. Enter Escape Pod")
  println("7. Return to Laboratory")
  println("8. Collect Oxygen Tank")
  println("9. Exit game")

  print("\nChoose action: ")
}

// Recursive game loop
@tailrec
def gameLoop(state: GameState): Unit = {

  if (state.oxygen <= 0) {

    println("\n================================")
    println("           GAME OVER")
    println("================================")
    println("A.R.I.A.: Oxygen depleted.")
    println("Life support systems have failed.")

  } else if (state.room == Room.EscapePod) {

    println("\n================================")
    println("        MISSION COMPLETE!")
    println("================================")
    println("You escaped from ECHO-9!")
    println(s"Remaining oxygen: ${state.oxygen}%")
    println()
    println("A.R.I.A.: Escape sequence completed.")
    println("A.R.I.A.: Goodbye, Commander.")

  } else {

    showStatus(state)
    showMenu()

    val input = Option(readLine()).map(_.trim)

    input match {

      case Some("1") =>
        println("\n" + GameLogic.describeRoom(state.room))
        gameLoop(state)

      case Some("2") =>
        val nextState =
          GameLogic.update(state, Action.CollectKeycard)

        if (nextState == state) {
          println("A.R.I.A.: No new Keycard available.")
        } else {
          println("A.R.I.A.: Security Keycard collected!")
        }

        gameLoop(nextState)

      case Some("3") =>
        val nextState =
          GameLogic.update(state, Action.EnterReactor)

        if (state.room == Room.Reactor) {
          println("A.R.I.A.: You are already in the Reactor.")
        } else if (nextState.room != Room.Reactor) {
          println("A.R.I.A.: ACCESS DENIED!")
          println("Keycard and at least 20% oxygen required.")
        } else {
          println("A.R.I.A.: ACCESS GRANTED!")
          println("Welcome to the Reactor Room.")
        }

        gameLoop(nextState)

      case Some("4") =>
        println("\n========== INVENTORY ==========")

        if (state.inventory.isEmpty) {
          println("Inventory is empty.")
        } else {
          state.inventory.toList.sorted.foreach(println)
        }

        gameLoop(state)

      case Some("5") =>
        if (state.room != Room.Reactor) {

          println("A.R.I.A.: Enter the Reactor first.")
          gameLoop(state)

        } else if (state.reactorOnline) {

          println("A.R.I.A.: Reactor is already ONLINE.")
          gameLoop(state)

        } else {

          println("\n================================")
          println("       REACTOR CONTROL")
          println("================================")

          println("A.R.I.A.: Critical power failure!")
          println("Exactly 50 energy units required.")

          println("\nAvailable energy cells:")
          println("A = 15")
          println("B = 25")
          println("C = 40")
          println("D = 10")

          print("\nSelect cells (example: C D): ")

          val selection =
            Option(readLine()).flatMap(parseEnergyCells)

          val nextState = selection match {
            case Some(cells) =>
              GameLogic.update(
                state,
                Action.ActivateReactor(cells)
              )

            case None =>
              println("A.R.I.A.: Invalid cell selection!")
              state
          }

          if (nextState.reactorOnline) {
            println("\n================================")
            println("        REACTOR ONLINE!")
            println("================================")
            println("A.R.I.A.: Power systems restored.")
            println("Escape Pod access is now available.")
          } else {
            println("A.R.I.A.: Activation failed.")
          }

          gameLoop(nextState)
        }

      case Some("6") =>
        val nextState =
          GameLogic.update(state, Action.EnterEscapePod)

        if (nextState.room == Room.EscapePod) {
          println("A.R.I.A.: Escape Pod unlocked.")
          println("Initiating launch sequence...")
        } else {
          println("A.R.I.A.: ACCESS DENIED!")
          println("Reactor must be online.")
          println("Reach the Reactor with enough oxygen.")
        }

        gameLoop(nextState)

      case Some("7") =>
        val nextState =
          GameLogic.update(state, Action.EnterLaboratory)

        if (state.room == Room.Laboratory) {
          println("A.R.I.A.: Already in Laboratory.")
        } else {
          println("A.R.I.A.: Returning to Laboratory.")
        }

        gameLoop(nextState)

      case Some("8") =>
        val nextState =
          GameLogic.update(state, Action.CollectOxygenTank)

        if (nextState == state) {
          println("A.R.I.A.: Oxygen Tank unavailable.")
        } else {
          println("A.R.I.A.: Oxygen Tank collected!")
          println("Oxygen restored by up to 20%.")
        }

        gameLoop(nextState)

      case Some("9") | None =>
        println("\nA.R.I.A.: Ending session.")
        println("Goodbye, Commander.")

      case _ =>
        println("A.R.I.A.: Unknown command!")
        gameLoop(state)
    }
  }
}

// Game starting point
@main def runEcho9(): Unit = {

  println("================================")
  println("             ECHO-9")
  println("   SPACE STATION ESCAPE ROOM")
  println("================================")

  println()
  println("YEAR 2187")
  println("LOCATION: UNKNOWN SPACE STATION")
  println()
  println("You wake up in an abandoned space station.")
  println("Emergency lights are flashing.")
  println("The main reactor is offline.")
  println()
  println("A.R.I.A.: Welcome back, Commander.")
  println("A.R.I.A.: Life support systems are unstable.")
  println("A.R.I.A.: Find a way to escape.")
  println()

  val initialState = GameState(
    room = Room.Laboratory,
    oxygen = 85,
    inventory = Set.empty[String],
    reactorOnline = false
  )

  gameLoop(initialState)
}
