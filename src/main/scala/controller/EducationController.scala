package controller

final case class EducationController():
  val nutrientTips: Vector[(String, String)] = Vector(
    "Protein" -> "Builds and repairs tissue, include lean meats, beans, or tofu",
    "Carbohydrates" -> "Primary energy source, choose whole grains and complex carbs",
    "Fats" -> "Supports cell growth and hormone production, prefer unsaturated sources",
    "Vitamins" -> "Support immune and metabolic functions, eat colorful fruits and vegetables",
    "Minerals" -> "Support bones, nerves, and fluids, include leafy greens, nuts, dairy"
  )

  val sustainability: Vector[String] = Vector(
    "Buy only what you need, plan meals to avoid waste",
    "Support local producers when possible",
    "Compost organic scraps to return nutrients to soil",
    "Try seasonal produce to reduce environmental footprint",
    "Use leftovers creatively, soups and stir fries are great"
  )