package model

object Nutrition:
  def categorize(np: NutritionalProfile): String =
    if np.protein >= 25 then "High-Protein"
    else if np.carbs >= 60 then "High-Carb"
    else if np.fat >= 20 then "High-Fat"
    else "Balanced"

  private val keywordDb: Vector[(String, String, Int)] = Vector(
    ("salad", "Balanced", 300),
    ("chicken", "High-Protein", 450),
    ("beef", "High-Protein", 550),
    ("rice", "High-Carb", 400),
    ("pasta", "High-Carb", 500),
    ("bread", "High-Carb", 220),
    ("tofu", "High-Protein", 320),
    ("fried", "High-Fat", 600),
    ("bento", "Balanced", 700)
  )

  def estimateFromTitle(title: String): (String, Option[Int]) =
    val lower = title.toLowerCase
    keywordDb.find{ case (k, _, _) => lower.contains(k) } match
      case Some((_, cat, kcal)) => (cat, Some(kcal))
      case None => ("Balanced", None)