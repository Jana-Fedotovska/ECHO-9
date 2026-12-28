
object Puzzles {

  val energyCells: List[Int] = List(15, 25, 40, 10)

  val targetEnergy: Int = 50

  def totalEnergy(cells: List[Int]): Int = {
    cells.foldLeft(0)(_ + _)
  }

  def isValidCombination(cells: List[Int]): Boolean = {
    cells.nonEmpty &&
    cells.distinct.size == cells.size &&
    cells.forall(energyCells.contains) &&
    totalEnergy(cells) == targetEnergy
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

