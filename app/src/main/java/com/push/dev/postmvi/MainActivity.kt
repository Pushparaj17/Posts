package com.push.dev.postmvi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.push.dev.postmvi.data.local.AppDatabase
import com.push.dev.postmvi.data.network.NetworkMonitor
import com.push.dev.postmvi.data.network.NetworkMonitorImpl
import com.push.dev.postmvi.data.remote.PostApi
import com.push.dev.postmvi.data.repository.PostRepositoryImpl
import com.push.dev.postmvi.domain.usecase.GetPostsUseCase
import com.push.dev.postmvi.ui.navigation.NavGraph
import com.push.dev.postmvi.ui.theme.PostsTheme
import com.push.dev.postmvi.ui.viewmodel.PostsViewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI for simplicity in this example
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()

        val api = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PostApi::class.java)

        val networkMonitor = NetworkMonitorImpl(applicationContext)
        val repository = PostRepositoryImpl(api, db.postDao, networkMonitor)
        val getPostsUseCase = GetPostsUseCase(repository)

        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PostsViewModel(getPostsUseCase, networkMonitor) as T
            }
        }
        val viewModel = ViewModelProvider(this, viewModelFactory)[PostsViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            PostsTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    NavGraph(viewModel = viewModel)
                }
            }
        }
    }
}
