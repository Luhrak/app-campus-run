package de.hsfl.lukas_sara.campusrun

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class UsernameItemAdapter : RecyclerView.Adapter<UsernameItemAdapter.TaskItemViewHolder>() {

    var onItemClick: ((String) -> Unit)? = null

    var data = listOf<String>()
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
        holder.bind(item, onItemClick)
    }

    override fun getItemCount() = data.size

    class TaskItemViewHolder(rootView: CardView) : RecyclerView.ViewHolder(rootView) {

        private val usersname: TextView = rootView.findViewById(R.id.txt_username)
        private val itemcard: CardView = rootView.findViewById(R.id.cardusername)

        companion object {
            fun inflateFrom(parent: ViewGroup): TaskItemViewHolder {

                val layoutInflater = LayoutInflater.from(parent.context)
                val view =
                    layoutInflater.inflate(R.layout.cycler_row_username, parent, false) as CardView

                return TaskItemViewHolder(view)
            }

        }

        fun bind(item: String, onItemClick: ((String) -> Unit)?) {
            usersname.text = item
            itemcard.setOnClickListener {
                onItemClick?.invoke(item)
            }
        }
    }
}