package com.depositpact.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.depositpact.domain.model.PhotoPhase
import com.depositpact.presentation.screen.camera.CameraScreen
import com.depositpact.presentation.screen.detail.RentalDetailScreen
import com.depositpact.presentation.screen.edit.EditRentalScreen
import com.depositpact.presentation.screen.home.HomeScreen
import com.depositpact.presentation.screen.photo.PhotoScreen

object Routes {
    const val RENTAL_ID = "rentalId"
    const val PHASE = "phase"
    const val PHOTO_ID = "photoId"
    const val HOME = "home"
    const val ADD = "add"
    const val EDIT = "edit/{$RENTAL_ID}"
    const val DETAIL = "rental/{$RENTAL_ID}"

    const val CAMERA = "camera/{$RENTAL_ID}/{$PHASE}"
    const val PHOTO = "photo/{$PHOTO_ID}"

    fun edit(id: String) = "edit/$id"
    fun detail(id: String) = "rental/$id"
    fun camera(id: String, phase: PhotoPhase) = "camera/$id/${phase.name}"
    fun photo(id: String) = "photo/$id"
}

@Composable
fun AppNavGraph(rentalToOpen: String?, onRentalOpened: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(onAdd = { nav.navigate(Routes.ADD) }, onOpen = { nav.navigate(Routes.detail(it)) })
        }
        // popBackStack with a route does nothing on a second tap, so the home screen is never closed by mistake.
        composable(Routes.ADD) { EditRentalScreen(onDone = { nav.popBackStack(Routes.ADD, inclusive = true) }) }
        composable(Routes.EDIT) { EditRentalScreen(onDone = { nav.popBackStack(Routes.EDIT, inclusive = true) }) }
        composable(Routes.DETAIL) { entry ->
            val id = checkNotNull(entry.arguments?.getString(Routes.RENTAL_ID))
            RentalDetailScreen(
                onTakePhotos = { nav.navigate(Routes.camera(id, it)) },
                onOpenPhoto = { nav.navigate(Routes.photo(it)) },
                onEdit = { nav.navigate(Routes.edit(id)) },
                onBack = { nav.popBackStack(Routes.DETAIL, inclusive = true) },
            )
        }
        composable(Routes.CAMERA) { CameraScreen(onDone = { nav.popBackStack(Routes.CAMERA, inclusive = true) }) }
        composable(Routes.PHOTO) { PhotoScreen(onDone = { nav.popBackStack(Routes.PHOTO, inclusive = true) }) }
    }
    // After NavHost, because navigation works only once the screens are known.
    LaunchedEffect(rentalToOpen) {
        if (rentalToOpen != null) {
            nav.navigate(Routes.detail(rentalToOpen)) { popUpTo(Routes.HOME) }
            onRentalOpened()
        }
    }
}
