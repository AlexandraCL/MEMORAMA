package com.aleprojects.memorama

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aleprojects.memorama.room.Partida


class HistorialAdapter(private val partidas: List<Partida>) :
    RecyclerView.Adapter<HistorialAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val jugador: TextView = itemView.findViewById(R.id.tvJugador)
        val resultado: TextView = itemView.findViewById(R.id.tvResultado)
        val movimientos: TextView = itemView.findViewById(R.id.tvMovimientos)
        val tiempo: TextView = itemView.findViewById(R.id.tvTiempo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_partida, parent, false)
        return ViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val partida = partidas[position]

        holder.jugador.text = "Jugador: ${partida.nombreJugador}"
        holder.resultado.text = if (partida.fueGanada) "Ganó" else "Perdió"
        holder.movimientos.text = "Movs: ${partida.movimientos}"
        holder.tiempo.text = "Tiempo: ${partida.tiempo}"

    }

    override fun getItemCount(): Int = partidas.size
}
