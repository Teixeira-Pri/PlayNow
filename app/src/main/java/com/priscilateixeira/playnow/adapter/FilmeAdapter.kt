package com.priscilateixeira.playnow.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.priscilateixeira.playnow.api.RetrofitService
import com.priscilateixeira.playnow.databinding.ItemFilmeBinding
import com.priscilateixeira.playnow.model.Filme
import com.squareup.picasso.Picasso

class FilmeAdapter (

) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>(){


    private var listaFilmes : List<Filme> = emptyList()

    fun adicionarLista( lista : List <Filme> ){
        this.listaFilmes = lista
        notifyDataSetChanged()
    }

    inner class FilmeViewHolder(val binding: ItemFilmeBinding)
        : RecyclerView.ViewHolder(binding.root){

        fun bind (filme: Filme){
            val nomeFilme = filme.backdrop_path
            val tamanhoFilme = "w780"
            val urlBase = RetrofitService.BASE_URL_IMAGEM

            val urlFilme = urlBase + tamanhoFilme + nomeFilme

            Picasso.get()
                .load(urlFilme)
                .into(binding.imgItemFilme)

            binding.textTitulo.text = filme.title


        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemFilmeBinding.inflate( layoutInflater, parent, false )
        return FilmeViewHolder( binding )

    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        val filme = listaFilmes[position]
        holder.bind(filme)
    }

    override fun getItemCount(): Int {
        return listaFilmes.size
    }

}