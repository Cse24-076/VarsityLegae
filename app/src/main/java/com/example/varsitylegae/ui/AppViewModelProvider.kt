package com.example.varsitylegae.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.varsitylegae.VarsityLegaeApplication
import com.example.varsitylegae.data.AuthRepository
import com.example.varsitylegae.data.UserDao
import com.example.varsitylegae.network.NetworkModule
import com.example.varsitylegae.ui.screens.AuthViewModel
import com.example.varsitylegae.ui.screens.HomeViewModel
import com.example.varsitylegae.ui.screens.MyListingsViewModel
import com.example.varsitylegae.ui.screens.ProfileViewModel
import com.example.varsitylegae.ui.screens.PropertyDetailViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                varsityLegaeApplication().repository,
                varsityLegaeApplication().userPreferencesRepository
            )
        }
        initializer {
            MyListingsViewModel(
                varsityLegaeApplication().repository,
                varsityLegaeApplication().userPreferencesRepository
            )
        }
        initializer {
            PropertyDetailViewModel(
                this.createSavedStateHandle(),
                varsityLegaeApplication().repository,
                varsityLegaeApplication().userPreferencesRepository
            )
        }
        initializer {
            ProfileViewModel(
                varsityLegaeApplication().userPreferencesRepository,
                varsityLegaeApplication().repository
            )
        }
        initializer {
            AuthViewModel(
                AuthRepository(
                    NetworkModule.authApiService,
                    varsityLegaeApplication().userPreferencesRepository,
                    varsityLegaeApplication().database.userDao()
                ),
                varsityLegaeApplication().userPreferencesRepository
            )
        }
    }
}

fun CreationExtras.varsityLegaeApplication(): VarsityLegaeApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as VarsityLegaeApplication)
