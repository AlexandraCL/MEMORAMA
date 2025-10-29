package com.aleprojects.memorama

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class CartaAdapter(
    private val cartas: List<Carta>,
    private val alHacerClick: (Int) -> Unit
) : RecyclerView.Adapter<CartaAdapter.CartaViewHolder>() {

    inner class CartaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgCarta: ImageView = itemView.findViewById(R.id.imgCarta)

        init {
            itemView.setOnClickListener {
                val posicion = bindingAdapterPosition
                if (posicion != RecyclerView.NO_POSITION) {
                    alHacerClick(posicion)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartaViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_carta, parent, false)
        return CartaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: CartaViewHolder, position: Int) {
        val carta = cartas[position]

        if (carta.estaEmparejada || carta.estaVolteada) {
            holder.imgCarta.setImageResource(carta.imagenResId)
        } else {
            holder.imgCarta.setImageResource(R.drawable.back_card)
        }
    }

    override fun getItemCount(): Int = cartas.size
}
