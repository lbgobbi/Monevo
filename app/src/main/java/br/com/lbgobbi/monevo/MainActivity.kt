package br.com.lbgobbi.monevo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.lbgobbi.monevo.ui.MonevoApp
import br.com.lbgobbi.monevo.ui.MonevoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MonevoTheme {
                MonevoApp()
            }
        }
    }
}
