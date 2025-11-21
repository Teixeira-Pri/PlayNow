package com.priscilateixeira.playnow

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.priscilateixeira.playnow.adapter.FilmeAdapter
import com.priscilateixeira.playnow.api.RetrofitService
import com.priscilateixeira.playnow.databinding.ActivityMainBinding
import com.priscilateixeira.playnow.model.FilmeRecente
import com.priscilateixeira.playnow.model.FilmeResposta
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private val TAG = "info_filme"
    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val filmeAPI by lazy {
        RetrofitService.filmeAPI
    }

    var jobFilmeRecente: Job? = null
    var jobFilmePopular: Job? = null
    var linearLayoutManager: LinearLayoutManager? = null
    private lateinit var filmeAdapter: FilmeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        inicializarViews()
    }

    private fun inicializarViews() {

        filmeAdapter = FilmeAdapter()
        binding.rvPopulares.adapter = filmeAdapter

        linearLayoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )

        binding.rvPopulares.layoutManager = linearLayoutManager

        binding.rvPopulares.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {

                val ultimoItemVisivel = linearLayoutManager?.findLastVisibleItemPosition()
                val totalItens = recyclerView.adapter?.itemCount
                Log.i("recycler_teste", "ultimo: $ultimoItemVisivel total: $totalItens")

                if( ultimoItemVisivel != null && totalItens != null) {
                    if ( totalItens-1 == ultimoItemVisivel ){//chegou no ultimo item
                        binding.fabAdicionar.hide()
                    } else{
                        binding.fabAdicionar.show()
                    }
                }


                /*                Log.i("recycle_teste", "onScrolled: dx: $dx, dy: $dy")
                                if( dy > 0) { //descendo
                                    binding.fabAdicionar.hide()
                                } else { //subindo
                                    binding.fabAdicionar.show()
                                }*/
            }
        })
    }

    override fun onStart() {
        super.onStart()
        recuperarFilmeRecente()
        recuperarFilmesPopulares()
    }

    private fun recuperarFilmesPopulares() {
        jobFilmePopular = CoroutineScope(Dispatchers.IO).launch {

            var resposta: Response<FilmeResposta>? = null
            try {
                resposta = filmeAPI.recuperarFilmesPopulares()
            } catch (e: Exception) {
                exibirMensagem("Erro ao fazer a requisição")
            }
            if (resposta != null) {
                if (resposta.isSuccessful) {

                    val filmeResposta = resposta.body()
                    val listaFilmes = filmeResposta?.filmes

                    if (listaFilmes != null && listaFilmes.isNotEmpty()) {
                        /*Log.i("info_filme", "lista filmes: ")
                        listaFilmes.forEach { filme ->
                            Log.i("info_filme", "Nome: ${filme.title}")

                        }*/
                        withContext(Dispatchers.Main) {
                            filmeAdapter.adicionarLista(listaFilmes)
                        }
                    }


                } else {
                    exibirMensagem("Não foi possível recuperar o filme. Código: ${resposta.code()}")
                }
            } else {
                exibirMensagem("Filme não encontrado")
            }
        }
    }

    private fun recuperarFilmeRecente() {
        jobFilmeRecente = CoroutineScope(Dispatchers.IO).launch {

            var resposta: Response<FilmeRecente>? = null
            try {
                resposta = filmeAPI.recuperarFilmeRecente()
            } catch (e: Exception) {
                exibirMensagem("Erro ao fazer a requisição")
            }
            if (resposta != null) {
                if (resposta.isSuccessful) {

                    val filmeRecente = resposta.body()
                    val nomeImagem = filmeRecente?.poster_path
                    val url = RetrofitService.BASE_URL_IMAGEM + "w780" + nomeImagem

                    withContext(Dispatchers.Main) {
                        Picasso.get()
                            .load(url)
                            .error(R.drawable.capa)
                            .into(binding.imgCapa)

                    }

                } else {
                    exibirMensagem("Não foi possível recuperar o filme. Código: ${resposta.code()}")
                }
            } else {
                exibirMensagem("Filme não encontrado")
            }
        }
    }

    private fun exibirMensagem(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
    }

    override fun onStop() {
        super.onStop()
        jobFilmeRecente?.cancel()
        jobFilmePopular?.cancel()
    }
}