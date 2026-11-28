package com.mobile.rabbit.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.ItemPartidaBinding
import com.mobile.rabbit.view.viewmodel.HistoryItem

/** Adapter da lista de partidas finalizadas do Histórico. */
class HistoricoAdapter(
    private val onClick: (HistoryItem) -> Unit = {}
) : ListAdapter<HistoryItem, HistoricoAdapter.ViewHolder>(Diff) {

    /** Guarda as views de um card e as preenche. */
    inner class ViewHolder(private val binding: ItemPartidaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        /** Preenche o card com os dados da partida. */
        fun bind(item: HistoryItem) {
            val context = binding.root.context
            val orange = context.getString(R.string.team_orange)
            val green = context.getString(R.string.team_green)

            val ehVerde = item.partida.equipeVencedora == 2
            binding.statusChip.setBackgroundResource(
                if (ehVerde) R.drawable.bg_chip_green else R.drawable.bg_chip_orange
            )
            binding.statusChip.setTextColor(
                ContextCompat.getColor(context, if (ehVerde) R.color.on_primary else R.color.on_orange)
            )

            val rodadas = context.resources.getQuantityString(
                R.plurals.history_rounds, item.rodadas, item.rodadas
            )
            binding.metaText.text = context.getString(
                R.string.history_item_meta, item.partida.id, rodadas
            )
            binding.scoreText.text = context.getString(
                R.string.history_item_score, orange, item.acertosLaranja, item.acertosVerde, green
            )
            binding.orangeTeamText.text = item.nomeLaranja
            binding.greenTeamText.text = item.nomeVerde

            // equipeVencedora: 1 = laranja, 2 = verde
            val vencedor = if (item.partida.equipeVencedora == 1) orange else green
            binding.outcomeText.text = context.getString(
                if (item.assassinoRevelado) R.string.history_outcome_assassin
                else R.string.history_outcome_all_found,
                vencedor.lowercase()
            )

            binding.itemRoot.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemPartidaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<HistoryItem>() {
        override fun areItemsTheSame(old: HistoryItem, new: HistoryItem) =
            old.partida.id == new.partida.id

        override fun areContentsTheSame(old: HistoryItem, new: HistoryItem) = old == new
    }
}