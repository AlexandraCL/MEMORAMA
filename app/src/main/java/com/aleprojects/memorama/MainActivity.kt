package com.aleprojects.memorama

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)


        // 1. Referencias a los spinners y botón
        val spinnerTema = findViewById<android.widget.Spinner>(R.id.spinnerTema)
        val spinnerTamano = findViewById<android.widget.Spinner>(R.id.spinnerTamano)
        val btnAceptar = findViewById<android.widget.Button>(R.id.btnAceptar)

// 2. Acción del botón Aceptar
        btnAceptar.setOnClickListener {
            val temaSeleccionado = spinnerTema.selectedItem.toString()
            val tamanoSeleccionado = spinnerTamano.selectedItem.toString()
            val nombreJugador = "Jugador" // si luego usas EditText para nombre, cámbialo aquí

            val intent = Intent(this, JuegoActivity::class.java)
            intent.putExtra("TEMA", temaSeleccionado)
            intent.putExtra("TAMANO", tamanoSeleccionado)
            intent.putExtra("NOMBRE_JUGADOR", nombreJugador)
            startActivity(intent)
        }




        // Ajustar los insets de sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Configurar el NavigationView
        val navigationView = findViewById<NavigationView>(R.id.navigation_view)
        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_historial -> {
                    val intent = Intent(this, HistorialActivity::class.java)
                    startActivity(intent)
                    true
                }
                // Puedes agregar más opciones aquí si quieres
                else -> false
            }
        }
    }
}
