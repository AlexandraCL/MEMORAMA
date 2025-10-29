package com.aleprojects.memorama

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.aleprojects.memorama.room.AppDatabase




class HistorialActivity : AppCompatActivity() {

    private lateinit var recyclerHistorial: RecyclerView
    private lateinit var historialAdapter: HistorialAdapter
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        recyclerHistorial = findViewById(R.id.recyclerHistorial)
        recyclerHistorial.layoutManager = LinearLayoutManager(this)

        db = AppDatabase.obtenerInstancia(this)

        CoroutineScope(Dispatchers.IO).launch {
            val partidas = db.partidaDao().obtenerTodas()
            runOnUiThread {
                historialAdapter = HistorialAdapter(partidas)
                recyclerHistorial.adapter = historialAdapter
            }
        }
    }
}
