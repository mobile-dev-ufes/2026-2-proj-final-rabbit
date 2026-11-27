package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.data.repository.PartidaRepository
import com.mobile.rabbit.databinding.FragmentInicioBinding
import com.mobile.rabbit.view.ui.PartidaActivity
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.navegar

/**
 * Tela inicial: leva à criação de equipes e ao histórico, e abre o *drawer* pelo cabeçalho.
 */
class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: PartidaRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Configura o cabeçalho com o ícone de menu e os botões de navegação.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(binding.cabecalho, comMenu = true)
        repository = PartidaRepository(requireContext())

        setListener()
        setBiding()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun setListener() {
        binding.btnCreateTeams.setOnClickListener {
            startActivity(PartidaActivity.criarIntent(requireContext()))
        }
        binding.btnHistory.setOnClickListener {
            navegar(R.id.action_inicio_to_historico)
        }
    }

    fun setBiding() {
        val ultimaPartida = repository.getUltimaPartida()
        Log.d("Idpartida", ultimaPartida?.id.toString())
        var texto = ""

        if (ultimaPartida != null) {
            val rodadas = repository.getRodadas(ultimaPartida.id)
            val acertosLaranja = rodadas.sumOf { r ->
                val ehLaranja = if (r.equipe == 1 || r.equipe == 2) r.equipe == 1 else r.equipe == 0
                if (ehLaranja) r.acertos else r.acertosAdversario
            }
            val acertosVerde = rodadas.sumOf { r ->
                val ehLaranja = if (r.equipe == 1 || r.equipe == 2) r.equipe == 1 else r.equipe == 0
                if (!ehLaranja) r.acertos else r.acertosAdversario
            }

            texto = getString(R.string.home_last_game_value,
                getString(R.string.team_orange),
                acertosLaranja, acertosVerde,
                getString(R.string.team_green)
            )
        }
        else { texto = getString(R.string.history_empty) }
        binding.previewText.text = texto
    }
}
