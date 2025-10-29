package com.aleprojects.memorama

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ConfiguracionActivity : AppCompatActivity() {
    private lateinit var tvBienvenida: TextView
    private lateinit var spinnerTema: Spinner
    private lateinit var spinnerTamano: Spinner
    private lateinit var btnAceptar: Button
    private var nombreJugador: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_configuracion)

        tvBienvenida = findViewById(R.id.tvBienvenida)
        spinnerTema = findViewById(R.id.spinnerTema)
        spinnerTamano = findViewById(R.id.spinnerTamano)
        btnAceptar = findViewById(R.id.btnAceptar)

        // Recibir nombre del jugador
        nombreJugador = intent.getStringExtra("NOMBRE_JUGADOR") ?: "Jugador"
        tvBienvenida.text = "Bienvenido, $nombreJugador"

        btnAceptar.setOnClickListener {
            val tema = spinnerTema.selectedItem.toString()
            val tamano = spinnerTamano.selectedItem.toString()

            val intent = Intent(this, JuegoActivity::class.java)
            intent.putExtra("NOMBRE_JUGADOR", nombreJugador)
            intent.putExtra("TEMA", tema)
            intent.putExtra("TAMANO", tamano)
            startActivity(intent)

            //Para que se haga horizontal
            val btnHistorial: Button = findViewById(R.id.btnHistorial)
            btnHistorial.setOnClickListener {
                val intent = Intent(this, HistorialActivity::class.java)
                startActivity(intent)
            }

        }
    }

}