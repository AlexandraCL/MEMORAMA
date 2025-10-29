package com.aleprojects.memorama

//import android.content.DialogInterface
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Timer
import java.util.TimerTask
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.aleprojects.memorama.room.AppDatabase
import com.aleprojects.memorama.room.PartidaDao
import com.aleprojects.memorama.room.Partida
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import android.view.View
import android.widget.Button
import android.content.Intent
import androidx.appcompat.widget.Toolbar
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import androidx.appcompat.app.ActionBarDrawerToggle







class JuegoActivity : AppCompatActivity() {
    //Referencia al Dao
    private lateinit var dao: PartidaDao
    //2. Declara y configura el botón en JuegoActivity.kt
    private lateinit var btnVolverMenu: Button



    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CartaAdapter
    private var cartas: MutableList<Carta> = mutableListOf()
    private var cartaSeleccionadaIndex: Int? = null

    private lateinit var textoTiempo: TextView
    private lateinit var textoMovimientos: TextView

    private var segundosTranscurridos = 0
    private var movimientos = 0
    private var temporizador: Timer? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        //En el título del Toolbar
        val nombre = intent.getStringExtra("NOMBRE") ?: "Jugador"
        supportActionBar?.title = "Memorama - $nombre"


        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        val navigationView = findViewById<NavigationView>(R.id.navigation_view)

        val toggle = ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_drawer, R.string.close_drawer)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_inicio -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.nav_terminar -> {
                    terminarJuego(false)
                    finish()
                    true
                }
                R.id.nav_solucion -> {
                    cartas.forEach { it.estaVolteada = true }
                    adapter.notifyDataSetChanged()
                    true
                }
                R.id.nav_historial -> {
                    startActivity(Intent(this, HistorialActivity::class.java))
                    true
                }
                R.id.nav_respaldo -> {
                    // Aquí puedes implementar respaldo en Google Drive
                    true
                }
                R.id.nav_salir -> {
                    finish()
                    true
                }
                else -> false
            }
        }



// Recupera el nombre del jugador desde el intent
        val nombreJugador = intent.getStringExtra("NOMBRE_JUGADOR") ?: "Jugador"

// Muestra el nombre en el título
        supportActionBar?.title = "Juego de $nombreJugador"


        recyclerView = findViewById(R.id.recyclerViewCartas)
        textoTiempo = findViewById(R.id.textoTiempo)
        textoMovimientos = findViewById(R.id.textoMovimientos)
        //inicializarDao
        dao = AppDatabase.obtenerInstancia(this).partidaDao()

        btnVolverMenu = findViewById(R.id.btnVolverMenu)


        //2. Declara y configura el botón en JuegoActivity.kt
        btnVolverMenu.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }



        iniciarTemporizador()

        val tema = intent.getStringExtra("TEMA") ?: "Animales"
        val tamano = intent.getStringExtra("TAMANO") ?: "4x4"

        val columnas = 4
        val filas = if (tamano == "4x4") 4 else 5
        recyclerView.layoutManager = GridLayoutManager(this, columnas)

        inicializarCartas(filas * columnas, tema)

        adapter = CartaAdapter(cartas, ::alHacerClickEnCarta)
        recyclerView.adapter = adapter

        movimientos = 0
        actualizarTextoMovimientos()
    }

    private fun iniciarTemporizador() {
        val TIEMPO_LIMITE = 1200  // 20 minutos
        temporizador = Timer()
        temporizador?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    segundosTranscurridos++
                    val minutos = segundosTranscurridos / 60
                    val segundos = segundosTranscurridos % 60
                    textoTiempo.text = String.format("%02d:%02d", minutos, segundos)

                    if (segundosTranscurridos >= TIEMPO_LIMITE) {
                        temporizador?.cancel()
                        mostrarDialogoDerrota()
                    }
                }
            }
        }, 1000, 1000)
    }


    private fun mostrarDialogoDerrota() {
        terminarJuego(false)
        AlertDialog.Builder(this)
            .setTitle("¡Tiempo agotado!")
            .setMessage("No lograste completar el memorama a tiempo.")
            .setCancelable(false)
            .setPositiveButton("Volver al menú") { _, _ ->
                finish()
            }
            .show()
    }



    private fun actualizarTextoMovimientos() {
        textoMovimientos.text = "Movimientos: $movimientos"
    }

    private fun inicializarCartas(numCartas: Int, tema: String) {
        val imagenes = when (tema.lowercase()) {
            "frutas" -> listOf(
                R.drawable.fruta1, R.drawable.fruta2, R.drawable.fruta3, R.drawable.fruta4,
                R.drawable.fruta5, R.drawable.fruta6, R.drawable.fruta7, R.drawable.fruta8,
                R.drawable.fruta9, R.drawable.fruta10
            )
            "transportes" -> listOf(
                R.drawable.auto1, R.drawable.auto2, R.drawable.auto3, R.drawable.auto4,
                R.drawable.auto5, R.drawable.auto6, R.drawable.auto7, R.drawable.auto8,
                R.drawable.auto9, R.drawable.auto10
            )
            else -> listOf( // Animales por defecto
                R.drawable.animal1, R.drawable.animal2, R.drawable.animal3, R.drawable.animal4,
                R.drawable.animal5, R.drawable.animal6, R.drawable.animal7, R.drawable.animal8,
                R.drawable.animal9, R.drawable.animal10
            )
        }.shuffled()

        val pares = imagenes.take(numCartas / 2)
        cartas = (pares + pares).shuffled().mapIndexed { index, resId ->
            Carta(id = index, imagenResId = resId)
        }.toMutableList()
    }

    private fun alHacerClickEnCarta(posicion: Int) {
        val carta = cartas[posicion]

        if (carta.estaVolteada || carta.estaEmparejada) return

        carta.estaVolteada = true
        adapter.notifyItemChanged(posicion)

        if (cartaSeleccionadaIndex == null) {
            cartaSeleccionadaIndex = posicion
        } else {
            val segundaCarta = cartas[posicion]
            val primeraCarta = cartas[cartaSeleccionadaIndex!!]

            movimientos++
            actualizarTextoMovimientos()

            if (primeraCarta.imagenResId == segundaCarta.imagenResId) {
                primeraCarta.estaEmparejada = true
                segundaCarta.estaEmparejada = true
                cartaSeleccionadaIndex = null
            } else {
                recyclerView.postDelayed({
                    primeraCarta.estaVolteada = false
                    segundaCarta.estaVolteada = false
                    adapter.notifyItemChanged(cartaSeleccionadaIndex!!)
                    adapter.notifyItemChanged(posicion)
                    cartaSeleccionadaIndex = null
                }, 1000)
            }

            if (cartas.all { it.estaEmparejada }) {
                temporizador?.cancel()
                mostrarDialogoFinal()
            }
        }
    }


    private fun terminarJuego(exito: Boolean) {
        //3. Mostrar el botón cuando termine el juego
        btnVolverMenu.visibility = View.VISIBLE

        val db = AppDatabase.obtenerInstancia(this)
        val dao = db.partidaDao()

        val partida = Partida(
            nombreJugador = intent.getStringExtra("NOMBRE_JUGADOR") ?: "Jugador",
            movimientos = movimientos,
            tiempo = textoTiempo.text.toString(),
            fueGanada = exito


        )

        lifecycleScope.launch {
            dao.insertar(partida)
        }

    }

    private fun mostrarDialogoFinal() {
        val minutos = segundosTranscurridos / 60
        val segundos = segundosTranscurridos % 60
        val tiempoFinal = String.format("%02d:%02d", minutos, segundos)

        // Guardar en Room antes de mostrar el diálogo
        terminarJuego(true)

        AlertDialog.Builder(this)
            .setTitle("¡Felicidades!")
            .setMessage("Has completado el juego.\n\nTiempo: $tiempoFinal\nMovimientos: $movimientos")
            .setCancelable(false)
            .setPositiveButton("Volver al menú") { dialog, _ ->
                //veré como funciona si se ve raro quitalo  2. Guardar la partida cuando se termine el juego
                //terminarJuego(exito = true) // o false según el caso
                dialog.dismiss()
                finish() // Regresa a la pantalla anterior
            }
            .show()
    }

}
