package inyo.pam.satuoktober

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.gms.location.LocationServices
import inyo.pam.satuoktober.data.location.DefaultLocationRepository
import inyo.pam.satuoktober.data.local.DatabaseProvider
import inyo.pam.satuoktober.data.preferences.UserPreferencesRepository
import inyo.pam.satuoktober.data.remote.RetrofitClient
import inyo.pam.satuoktober.data.remote.StudentRemoteDataSource
import inyo.pam.satuoktober.data.repository.DefaultStudentRepository
import inyo.pam.satuoktober.data.repository.FavoriteRepository
import inyo.pam.satuoktober.ui.screens.DetailScreen
import inyo.pam.satuoktober.ui.screens.FavoritesScreen
import inyo.pam.satuoktober.ui.screens.HomeScreen
import inyo.pam.satuoktober.ui.screens.ProfileScreen
import inyo.pam.satuoktober.ui.screens.AboutScreen
import inyo.pam.satuoktober.ui.detail.DetailViewModel
import inyo.pam.satuoktober.ui.favorites.FavoritesViewModel
import inyo.pam.satuoktober.ui.home.HomeViewModel
import inyo.pam.satuoktober.ui.location.LocationViewModel
import inyo.pam.satuoktober.ui.screens.LocationScreen

@Composable
fun NavigationLabApp() {
    val remoteDataSource = remember {
        StudentRemoteDataSource(RetrofitClient.apiService)
    }
    val repository = remember {
        DefaultStudentRepository(remoteDataSource)
    }
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val context = LocalContext.current
            val preferencesRepository = remember { UserPreferencesRepository(context) }
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(repository, preferencesRepository)
            )
            val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            val searchQuery by homeViewModel.searchQuery.collectAsStateWithLifecycle()
            HomeScreen(
                uiState = homeUiState,
                searchQuery = searchQuery,
                onOpenDetail = { id ->
                    navController.navigate(Routes.detail(id))
                },
                onOpenProfile = {
                    navController.navigate(Routes.PROFILE)
                },
                onOpenAbout = {
                    navController.navigate(Routes.ABOUT)
                },
                onOpenFavorites = {
                    navController.navigate(Routes.FAVORITES)
                },
                onOpenLocation = {
                    navController.navigate(Routes.LOCATION)
                },
                onRefresh = { homeViewModel.refresh() },
                onSearchQueryChange = homeViewModel::onSearchQueryChange,
                onSearch = {}
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = {
                    navController.navigate(Routes.HOME)
                }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("studentId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getInt("studentId") ?: -1
            val context = LocalContext.current
            val favoriteRepository = remember {
                FavoriteRepository(
                    DatabaseProvider.getDatabase(context)
                        .favoriteStudentDao()
                )
            }
            val viewModel: DetailViewModel = viewModel(
                factory = DetailViewModel.factory(repository, favoriteRepository)
            )
            val detailUiState by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(studentId) {
                viewModel.loadStudent(studentId)
            }
            DetailScreen(
                uiState = detailUiState,
                onToggleFavorite = viewModel::toggleFavorite,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Routes.FAVORITES) {
            val context = LocalContext.current
            val favoriteRepository = remember {
                FavoriteRepository(
                    DatabaseProvider.getDatabase(context)
                        .favoriteStudentDao()
                )
            }
            val favoritesViewModel: FavoritesViewModel = viewModel(
                factory = FavoritesViewModel.factory(favoriteRepository)
            )
            val favoritesUiState by favoritesViewModel.uiState.collectAsStateWithLifecycle()
            FavoritesScreen(
                uiState = favoritesUiState,
                onOpenDetail = { id ->
                    navController.navigate(Routes.detail(id))
                },
                onRemoveFavorite = favoritesViewModel::removeFavorite,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.LOCATION) {
            val context = LocalContext.current
            val applicationContext = context.applicationContext
            val locationClient = remember {
                LocationServices.getFusedLocationProviderClient(applicationContext)
            }
            val locationRepository = remember {
                DefaultLocationRepository(
                    context = applicationContext,
                    client = locationClient
                )
            }
            val locationViewModel: LocationViewModel = viewModel(
                factory = LocationViewModel.factory(locationRepository)
            )
            LocationScreen(
                viewModel = locationViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
