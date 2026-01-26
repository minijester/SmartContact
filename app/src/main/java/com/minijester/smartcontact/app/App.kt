package com.minijester.smartcontact.app

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.minijester.smartcontact.contact.presenter.contactDetail.ContactDetailScreenRoot
import com.minijester.smartcontact.contact.presenter.contacts.ContactsScreenRoot

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = Route.Contacts
        ) {
            composable<Route.Contacts>(
                exitTransition = { slideOutHorizontally() },
                popEnterTransition = { slideInHorizontally() }
            ) {
                ContactsScreenRoot(
                    onContactClick = { contact ->
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "contact",
                            contact
                        )
                        navController.navigate(Route.ContactDetail)
                    }
                )
            }
            composable<Route.ContactDetail>(
                enterTransition = {
                    slideInHorizontally { initialOffset ->
                        initialOffset
                    }
                },
                exitTransition = {
                    slideOutHorizontally { initialOffset ->
                        initialOffset
                    }
                }
            ) {
                ContactDetailScreenRoot(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}