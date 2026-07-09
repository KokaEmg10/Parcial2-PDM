package com.pdmcourse2026.basictemplate

sealed class Screen(val route: String) {
  object Vote : Screen("vote_screen")
  object Results : Screen("results_screen")
  object MassVote : Screen("mass_vote_screen")
  object MassResults : Screen("mass_results_screen")
}