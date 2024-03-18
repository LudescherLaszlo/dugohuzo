package com.example.dugohuzo



import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
//import com.example.dugohuzo.ui.theme.Chat.LoginScreen.LogInScreen
//import com.example.dugohuzo.ui.theme.Chat.SignUpScreen.SignUpScreen
import com.example.dugohuzo.data.DugohuzoViewModel
import com.example.dugohuzo.data.RidesViewModel
import com.example.dugohuzo.screens.*
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import com.example.dugohuzo.Chat.data.UsersViewModel
import com.example.dugohuzo.Chat.ui.auth.LoginScreen
import com.example.dugohuzo.Chat.ui.auth.SignupScreen
import com.example.dugohuzo.Chat.ui.home.HomeScreen
import com.example.dugohuzo.Groups.GroupsViewModel
import com.example.dugohuzo.Groups.SearchViewModel
import com.example.dugohuzo.data.SearchedRideViewModel


val viewModel = DugohuzoViewModel()
val ridesViewModel = RidesViewModel()
val searchViewModel = SearchViewModel()
val usersViewModel = UsersViewModel()
val groupsViewModel = GroupsViewModel()
val searchedRideViewModel = SearchedRideViewModel()

enum class DugohuzoScreen ( @StringRes val title: Int) {
    Start(title = R.string.app_name),
    Rides(title = R.string.rides),
    Groups(title = R.string.groups),
    ChatRoom(title = R.string.chatRoom),
    CreateGroup(title = R.string.creategroup),
    Add(title = R.string.add),
    UserProfile(title = R.string.user_profile),
    SignUp(title = R.string.signup),
    LogIn(title = R.string.login),
    Home(title = R.string.home)
}
@Composable
fun DugohuzoApp(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val darkMode = viewModel.darkMode.collectAsState()
    val modifier = Modifier.paint(

            painterResource(id = getBackgroundImageRes(darkMode.value)),
            contentScale = ContentScale.FillHeight
    )
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = DugohuzoScreen.valueOf(
        backStackEntry?.destination?.route ?: DugohuzoScreen.Start.name
    )
    Scaffold(
        bottomBar = {
            DugohuzoBottomNav(
               // currentScreen = currentScreen,
               // canNavigateBack = false
                authViewModel,
                navController = navController
            )
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = DugohuzoScreen.Start.name,
            modifier = Modifier.padding(innerPadding)

        ) {
            composable(route = DugohuzoScreen.Start.name) {
                StartScreen(
                    authViewModel = authViewModel,
                    ridesViewModel = ridesViewModel,
                    viewModel = viewModel,
                    navToUserProfile =  { navController.navigate(DugohuzoScreen.UserProfile.name) },
                    searchedRideViewModel = searchedRideViewModel,
                    modifier = modifier

                )
            }
            composable(route = DugohuzoScreen.Rides.name) {
                RidesScreen(
                    authViewModel = authViewModel,
                    ridesViewModel = ridesViewModel,
                    modifier = modifier
                )
            }
            composable(route = DugohuzoScreen.Groups.name) {
                GroupsScreen (
                    navToUserProfile={ navController.navigate(DugohuzoScreen.UserProfile.name) },
                    authViewModel = authViewModel,
                    viewModel = searchViewModel,
                    navToChatRoomScreen = {navController.navigate(DugohuzoScreen.ChatRoom.name)},
                    darkModeViewModel = viewModel,
                    modifier
                        )
            }
            composable(route = DugohuzoScreen.ChatRoom.name) {
                ChatRoomScreen(
                    navToCreateGroupScreen = {navController.navigate(DugohuzoScreen.CreateGroup.name)},
                    userViewModel = usersViewModel,
                    viewModel =searchViewModel,
                    modifier = modifier,

                )
            }
            composable(route = DugohuzoScreen.CreateGroup.name) {
                CreateGroupScreen(
                    authViewModel = authViewModel,
                    viewModel = searchViewModel,
                    navToGroupsScreen = {
                        navController.navigate(DugohuzoScreen.Groups.name){
                            popUpTo(DugohuzoScreen.Groups.name) {inclusive = true}
                        }

                    },
                    modifier
                )
            }
            composable(route = DugohuzoScreen.Add.name) {
                AddScreen(
                    authViewModel = authViewModel,
                    groupsViewModel = groupsViewModel,
                     viewModel = viewModel,
                    navToUserProfile =  { navController.navigate(DugohuzoScreen.UserProfile.name) },
                    modifier = modifier
                )
            }
            composable(route = DugohuzoScreen.UserProfile.name) {
                UserProfileScreen(

                    navToStartScreen = {
                        navController.navigate(DugohuzoScreen.Start.name) {
                            popUpTo(DugohuzoScreen.Start.name)
                        }
                                       },
                    navToLogInScreen = { navController.navigate(DugohuzoScreen.LogIn.name) },
                    viewModel = authViewModel,
                    modifier = modifier

                )
            }

            composable(DugohuzoScreen.LogIn.name) {
                LoginScreen(
                    viewModel = authViewModel,
                    navController = navController,
                    modifier
                )
            }
            composable(DugohuzoScreen.SignUp.name) {
                SignupScreen(
                    viewModel = authViewModel,
                    navController = navController,
                    modifier
                )
            }
            composable(DugohuzoScreen.Home.name) {
                HomeScreen(
                    viewModel = authViewModel,
                    navController = navController,
                    modifier
                )
            }




        }
    }
}

fun getBackgroundImageRes(darkMode:Boolean): Int {
    if(darkMode)
    {
        return R.drawable.darkbackground
    }
    return R.drawable.lightbackground
}


@Composable
fun DugohuzoBottomNav(
       /* currentScreen: DugohuzoScreen,
        canNavigateBack: Boolean,
        navigateUp: () -> Unit,*/
    authViewModel: AuthViewModel,
    navController: NavHostController,
        modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    var selectedItem by remember { mutableStateOf(1) }
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = DugohuzoScreen.valueOf(
        backStackEntry?.destination?.route ?:DugohuzoScreen.Start.name
    )

    if(currentScreen==DugohuzoScreen.Start||
        currentScreen==DugohuzoScreen.Groups||
        currentScreen==DugohuzoScreen.Rides||
        currentScreen==DugohuzoScreen.Add
            ) {
        BottomNavigation(
            modifier = Modifier
        ) {
            for (index in 0..3)
                BottomNavigationItem(
                    icon = {
                        when (index) {
                            0 -> Icon(
                                painter = painterResource(id = R.drawable.car),
                                contentDescription = null
                            )
                            1 -> Icon(Icons.Filled.Search, contentDescription = null)
                            2 -> Icon(
                                painter = painterResource(id = R.drawable.group),
                                contentDescription = null
                            )
                            3 -> Icon(Icons.Filled.Add, contentDescription = null)
                            else -> {}
                        }
                    },
                    //label = { Text(item) },
                    selected = selectedItem == index,
                    onClick = {
                        selectedItem = index
                        when (index) {
                            0 -> navController.navigate(DugohuzoScreen.Rides.name)
                            1 -> navController.navigate(DugohuzoScreen.Start.name)
                            2 -> if(authViewModel.currentUser!=null){
                                navController.navigate(DugohuzoScreen.Groups.name)
                            }
                            else
                            {
                                Toast.makeText(
                                    context,
                                    "You are not logged in",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            3 -> navController.navigate(DugohuzoScreen.Add.name)
                            else -> {}
                        }
                    }
                )
        }
    }
}





