object GameLogic {

  // Check whether the player has an item
  def hasItem(
      state: GameState,
      item: String
  ): Boolean = {
    state.inventory.contains(item)
  }

  // Add an item without modifying the original state
  def addItem(
      state: GameState,
      item: String
  ): GameState = {
    state.copy(
      inventory = state.inventory + item
    )
  }

  // Restore oxygen, maximum 100%
  def restoreOxygen(state: GameState): GameState = {
    state.copy(
      oxygen = math.min(100, state.oxygen + 20)
    )
  }

  // Oxygen tank can be collected only once
  def collectOxygenTank(state: GameState): GameState = {
    if (
      state.room != Room.Laboratory ||
      hasItem(state, "Oxygen Tank")
    ) {
      state
    } else {
      restoreOxygen(addItem(state, "Oxygen Tank"))
    }
  }

  // Check access permissions
  def canEnter(
      state: GameState,
      destination: Room
  ): Boolean = {

    destination match {
      case Room.CryoChamber =>
        true

      case Room.Laboratory =>
        true

      case Room.Reactor =>
        hasItem(state, "Keycard") &&
        state.oxygen >= 20

      case Room.EscapePod =>
        state.room == Room.Reactor &&
        state.reactorOnline &&
        state.oxygen > 5
    }
  }

  // Move to a room and consume oxygen
  def moveToRoom(
      state: GameState,
      destination: Room
  ): GameState = {

    if (
      state.room == destination ||
      state.oxygen <= 0 ||
      !canEnter(state, destination)
    ) {
      state
    } else {
      state.copy(
        room = destination,
        oxygen = math.max(0, state.oxygen - 5)
      )
    }
  }

  // Activate reactor using a valid energy combination
  def activateReactor(
      state: GameState,
      selectedCells: List[Int]
  ): GameState = {

    if (
      state.room == Room.Reactor &&
      !state.reactorOnline &&
      Puzzles.isValidCombination(selectedCells)
    ) {
      state.copy(reactorOnline = true)
    } else {
      state
    }
  }

  // Description depends on the current room
  def describeRoom(room: Room): String = {

    room match {
      case Room.CryoChamber =>
        "You wake up in a damaged cryogenic chamber."

      case Room.Laboratory =>
        "Strange biological samples surround you. " +
          "A security terminal is flashing."

      case Room.Reactor =>
        "The reactor is surrounded by damaged " +
          "energy cells and warning lights."

      case Room.EscapePod =>
        "You have reached the emergency escape pod."
    }
  }

  // Main functional state transition
  def update(
      state: GameState,
      action: Action
  ): GameState = {

    action match {

      case Action.CollectKeycard =>
        if (state.room == Room.Laboratory) {
          addItem(state, "Keycard")
        } else {
          state
        }

      case Action.CollectOxygenTank =>
        collectOxygenTank(state)

      case Action.EnterLaboratory =>
        moveToRoom(state, Room.Laboratory)

      case Action.EnterReactor =>
        moveToRoom(state, Room.Reactor)

      case Action.EnterEscapePod =>
        moveToRoom(state, Room.EscapePod)

      case Action.ActivateReactor(cells) =>
        activateReactor(state, cells)

      case _ =>
        state
    }
  }
}
