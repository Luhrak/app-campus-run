package de.hsfl.lukas_sara.campusrun

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class HighscoreItemAdapter : RecyclerView.Adapter<HighscoreItemAdapter.TaskItemViewHolder>() {


    var data = listOf<ViewModel.Highscore>()
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskItemViewHolder {
        return TaskItemViewHolder.inflateFrom(parent)
    }

    override fun onBindViewHolder(holder: TaskItemViewHolder, position: Int) {
        val item = data[position]
        holder.bind(item)
    }

    override fun getItemCount() = data.size

    class TaskItemViewHolder(rootView: CardView) : RecyclerView.ViewHolder(rootView) {

        private val playerName: TextView = rootView.findViewById(R.id.txt_player_name)
        private val playerScore: TextView = rootView.findViewById(R.id.txt_player_score)

        companion object {
            fun inflateFrom(parent: ViewGroup): TaskItemViewHolder {

                val layoutInflater = LayoutInflater.from(parent.context)
                val view =
                    layoutInflater.inflate(R.layout.cycler_row_highscore, parent, false) as CardView

                return TaskItemViewHolder(view)
            }

        }

        @SuppressLint("DefaultLocale", "SetTextI18n")
        fun bind(item: ViewModel.Highscore) {
            playerName.text = item.playerName
            playerScore.text = String.format("%#.1f", item.playerScore / 1000.0) + " sec"

        }
    }
}