package de.hsfl.lukas_sara.campusrun

import android.annotation.SuppressLint
import android.location.Location
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.RecyclerView

class WaypointItemAdapter(playerlocation: LiveData<Location>) : RecyclerView.Adapter<WaypointItemAdapter.TaskItemViewHolder>() {

    private var location = playerlocation
    var data = listOf<ViewModel.Waypoint>()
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
        holder.bind(item, data, location)
    }

    override fun getItemCount() = data.size

    class TaskItemViewHolder(rootView: CardView) : RecyclerView.ViewHolder(rootView) {

        private val flagname = rootView.findViewById<EditText>(R.id.txt_name_field)
        private val longitude = rootView.findViewById<TextView>(R.id.txt_longitude)
        private val latitude = rootView.findViewById<TextView>(R.id.txt_latitude)
        private val btnedit = rootView.findViewById<Button>(R.id.btn_editflag)
        private val view = rootView.rootView

        companion object {
            fun inflateFrom(parent: ViewGroup): TaskItemViewHolder {

                val layoutInflater = LayoutInflater.from(parent.context)
                val view =
                    layoutInflater.inflate(R.layout.cycler_row_waypoint, parent, false) as CardView

                return TaskItemViewHolder(view)
            }
        }

        @SuppressLint("DefaultLocale")
        // Wir passen hier Waypoint, wpList und location damit wir prüfen können ob man den EditFlag Button drücken darf
        fun bind(item: ViewModel.Waypoint, wpList: List<ViewModel.Waypoint>,location: LiveData<Location>
        ) {
            flagname.setText(item.wpName)
            flagname.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }
                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                    item.wpName = s.toString()
                }
                override fun afterTextChanged(s: Editable) {
                }
            })

            longitude.text = String.format("%#.2f", ViewModel.toMapX(item.wpLocation.longitude))
            latitude.text = String.format("%#.2f", ViewModel.toMapY(item.wpLocation.latitude))
            btnedit.setOnClickListener {
                if (!(wpList.any { p -> (p.wpLocation.distanceTo(location.value!!) <= 10) })) {
                    item.wpLocation = location.value!!
                    // Nochmal damit es auch sich onClick updated
                    longitude.text = String.format("%#.2f", ViewModel.toMapX(item.wpLocation.longitude))
                    latitude.text = String.format("%#.2f", ViewModel.toMapY(item.wpLocation.latitude))
                } else Toast.makeText(
                    view.context, R.string.tst_flag_proximity, Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}

