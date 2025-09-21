package com.example.memestreamapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.memestreamapp.data.local.MemeDatabase
import com.example.memestreamapp.di.AppModule
import com.example.memestreamapp.ui.memelist.MemeListViewModel
import com.example.memestreamapp.ui.memelist.MemeListViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var memeListViewModel: MemeListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebaseAuth = FirebaseAuth.getInstance()

        if (firebaseAuth.currentUser == null) {
            // Not logged in, redirect to LoginActivity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            // User is logged in, initialize and observe ViewModel
            val database = AppModule.provideMemeDatabase(applicationContext)
            val memeDao = AppModule.provideMemeDao(database)
            val connectivityObserver = AppModule.provideConnectivityObserver(applicationContext)
            val memeRepository = AppModule.provideMemeRepository(memeDao, AppModule.memeApiService, connectivityObserver)
            val factory = MemeListViewModelFactory(memeRepository)
            memeListViewModel = ViewModelProvider(this, factory)[MemeListViewModel::class.java]

            lifecycleScope.launch {
                memeListViewModel.memes.collectLatest {
                    Log.d("MainActivity", "Fetched Memes: ${it.size}")
                    it.forEach { meme ->
                        Log.d("MainActivity", "Meme: ${meme.caption} by ${meme.userId}")
                    }
                }
            }

            lifecycleScope.launch {
                memeListViewModel.isLoading.collectLatest {
                    Log.d("MainActivity", "Is Loading: $it")
                }
            }

            lifecycleScope.launch {
                memeListViewModel.error.collectLatest {
                    if (it != null) {
                        Log.e("MainActivity", "Error: $it")
                    }
                }
            }
        }
    }
}