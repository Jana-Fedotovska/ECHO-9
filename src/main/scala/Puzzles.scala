object Puzzles {

  val energyCells: List[Int] = List(15, 25, 40, 10)

  def totalEnergy(cells: List[Int]): Int = {
    cells.foldLeft(0)(_ + _)
  }

  def isValidCombination(cells: List[Int]): Boolean = {
    totalEnergy(cells) == 50
  }

  def findCombinations(
      cells: List[Int],
      target: Int
  ): List[List[Int]] = {

    cells match {
      case Nil =>
        if (target == 0) List(Nil)
        else Nil

      case head :: tail =>
        val withoutHead =
          findCombinations(tail, target)

        val withHead =
          findCombinations(tail, target - head)
            .map(head :: _)

        withoutHead ++ withHead
    }
  }
}

@main def testReactorPuzzle(): Unit = {
  val solutions =
    Puzzles.findCombinations(Puzzles.energyCells, 50)

  println("=== ECHO-9 REACTOR PUZZLE ===")
  println("Valid energy combinations:")

  solutions.foreach(println)
}