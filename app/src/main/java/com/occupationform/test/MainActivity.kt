package com.occupationform.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.hilt.navigation.compose.hiltViewModel
import com.occupationform.test.presentation.ui.OccupationPage
import com.occupationform.test.presentation.viewmodel.OccupationFormViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: OccupationFormViewModel = hiltViewModel()
            OccupationPage(viewModel = viewModel)
        }
    }
}