package com.example.dogbreedsgallery.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgallery.ui.details.BreedDetailsScreen
import com.example.dogbreedsgallery.ui.favorites.FavoritesScreen
import com.example.dogbreedsgallery.ui.list.BreedListScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(BreedListKey)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<BreedListKey> {
                BreedListScreen(
                    onBreedClick = { breedId -> backStack.add(BreedDetailsKey(breedId)) },
                    onFavoritesClick = { backStack.add(FavoritesKey) }
                )
            }
            entry<BreedDetailsKey> { key ->
                BreedDetailsScreen(
                    breedId = key.breedId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<FavoritesKey> {
                FavoritesScreen(
                    onBreedClick = { breedId -> backStack.add(BreedDetailsKey(breedId)) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}