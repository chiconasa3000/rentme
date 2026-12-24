package com.ejemplo.miapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.miapp.ui.ServicesScreen
import com.ejemplo.miapp.ui.ServicesViewModel

class MainActivity:ComponentActivity(){
	override fun onCreate(savedInstanceState: Bundle?){
		super.onCreate(savedInstanceState)
		setContent{
			MaterialTheme{
				Surface(
					modifier = Modifier.fillMaxSize(),
					color = MaterialTheme.colorScheme.background
				){
					val servicesViewModel: ServicesViewModel = viewModel()
					ServicesScreen(viewModel = servicesViewModel)
				}
			}
		}
	}
}
