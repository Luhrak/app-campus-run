package de.hsfl.lukas_sara.campusrun

import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import de.hsfl.lukas_sara.campusrun.databinding.FragmentCreateBinding
import java.util.Collections


class Create : Fragment() {

    // Deklariere ViewModel und erzeugtes ViewBinding
    private val vm: ViewModel by activityViewModels()
    private var _vb: FragmentCreateBinding? = null
    private val vb get() = _vb!!

    // Jeder ImageView ein Waypoint Objekt zuweisen
    private val drawableDictionary = HashMap<ViewModel.Waypoint, ImageView>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate das layout
        _vb = FragmentCreateBinding.inflate(inflater, container, false)
        val view = vb.root


        updateStartButtonState()
        // Buttons vom Binding und gebe ihnen ihre Funktion
        vb.btnCancel.setOnClickListener { findNavController().navigate(R.id.action_create_to_start) }
        vb.btnStart.setOnClickListener {
            if (vm.validPlayerName()) {
                if (vm.validRunLength()) {
                    vm.clearHighscores()
                    findNavController().navigate(R.id.action_create_to_game)
                } else Toast.makeText(this.activity, R.string.tst_flag_minimum, Toast.LENGTH_SHORT)
                    .show()
            } else Toast.makeText(
                this.activity, R.string.tst_name_req, Toast.LENGTH_SHORT
            ).show()
        }
        vb.btnFlag.setOnClickListener {
            // Sichergehen dass wir auf der Karte sind und dann neue Flagge erstellen
            if (vm.isOnCampus()) {

                // Neue Flagge und dessen Image View erstellen
                val newPoint = vm.addWaypoint(
                    vm.getLocation().value?.longitude ?: 0.0,
                    vm.getLocation().value?.latitude ?: 0.0,
                    (resources.getString(R.string.crt_flag_default_name)) + " " + (vm.getWaypointList().value?.size?.plus(
                        1
                    )).toString()
                )
                if (newPoint == null) {
                    Toast.makeText(
                        this.activity, R.string.tst_flag_proximity, Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val myImage = createImageView(newPoint)
                    val neededView = vb.mapConstraintLayout
                    neededView.addView(myImage)
                    drawableDictionary[newPoint] = myImage
                    updateStartButtonState()
                }
            } else Toast.makeText(
                this.activity, R.string.tst_flag_bounds, Toast.LENGTH_SHORT
            ).show()
        }
        vb.imgMap.setOnLongClickListener {
            // Sichergehen dass wir auf der Karte sind und dann neue Flagge erstellen
            if (vm.isOnCampus()) {

                // Neue Flagge und dessen Image View erstellen
                val newPoint = vm.addWaypoint(
                    vm.getLocation().value?.longitude ?: 0.0,
                    vm.getLocation().value?.latitude ?: 0.0,
                    (resources.getString(R.string.crt_flag_default_name)) + " " + (vm.getWaypointList().value?.size?.plus(
                        1
                    )).toString()
                )
                if (newPoint == null) {
                    Toast.makeText(
                        this.activity, R.string.tst_flag_proximity, Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val myImage = createImageView(newPoint)
                    val neededView = vb.mapConstraintLayout
                    neededView.addView(myImage)
                    drawableDictionary[newPoint] = myImage
                    updateStartButtonState()
                }
            } else Toast.makeText(
                this.activity, R.string.tst_flag_bounds, Toast.LENGTH_SHORT
            ).show()
            true
        }

        // Updates für die Wegpunkte ohne Button
        vm.getWaypointList().value?.let {
            for (waypoint in it) {
                val myImage = createImageView(waypoint)
                val neededView = vb.mapConstraintLayout
                neededView.addView(myImage)
                drawableDictionary[waypoint] = myImage
            }
        }
        vb.imgMap.onDrawForeground(Canvas())


        vb.txtNameField.addTextChangedListener {
            vm.setPlayerName(vb.txtNameField.text.toString())
            updateStartButtonState()
        }


        // CYCLER VIEW
        // Damit Cycler funktioniert müssen wir ein Layout Manger hinzufügen
        vb.waypointCycler.layoutManager = LinearLayoutManager(this.activity)
        val adapter = WaypointItemAdapter(vm.getLocation())
        vb.waypointCycler.adapter = adapter
        vm.getWaypointList().observe(viewLifecycleOwner) {
            it?.let {
                adapter.data = it
            }
        }
        // Der Helper ist für die Swipe und Drag Funktionen nötig
        var dragItemIndex: Int
        val helper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, ItemTouchHelper.START
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                dragItemIndex = viewHolder.adapterPosition
                val dragTargetIndex: Int = target.adapterPosition

                vm.getWaypointList().value?.let {
                    // Element in Reihenfolge verschieben, Wegpunkte visuell sind dabei egal
                    Collections.swap(it, dragItemIndex, dragTargetIndex)
                    adapter.notifyItemMoved(dragItemIndex, dragTargetIndex)
                }

                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val delPosition = viewHolder.adapterPosition
                if (vm.getWaypointList().value?.get(delPosition) != null) {
                    vm.getWaypointList().value?.let {
                        val delItem = it[delPosition]
                        val deletedItemName = delItem.wpName

                        // Hier müssen wir auch die Visuellen Elemente entfernen
                        val neededView = vb.mapConstraintLayout
                        neededView.removeView(drawableDictionary[delItem])
                        drawableDictionary.remove(delItem)

                        // Danach die Daten entfernern
                        it.removeAt(delPosition)
                        adapter.notifyItemRemoved(delPosition)

                        // User Möglichkeit geben versehenlich gelöschtes wiederherzustellen
                        Snackbar.make(
                            vb.waypointCycler,
                            (resources.getString(R.string.deleted)) + " $deletedItemName",
                            Snackbar.LENGTH_LONG
                        ).setAction(R.string.undo) {
                            val myImage = createImageView(delItem)
                            neededView.addView(myImage)
                            drawableDictionary[delItem] = myImage

                            vm.getWaypointList().value?.add(delPosition, delItem)
                            adapter.notifyItemInserted(delPosition)
                        }.show()
                    }
                }
            }
        })
        helper.attachToRecyclerView(vb.waypointCycler)


        // Spielerposition (nichts gebraucht außer Pin-Position anzupassen)
        vm.getLocation().observe(viewLifecycleOwner) {
            it?.let {
                val layoutParams = vb.imgLocationPin.layoutParams as ConstraintLayout.LayoutParams

                layoutParams.horizontalBias = vm.getMapX().toFloat()
                layoutParams.verticalBias = vm.getMapY().toFloat()
                vb.imgLocationPin.layoutParams = layoutParams
            }
        }
        return view
    }


    private fun updateStartButtonState() {
        if (vm.validRunLength() && vm.validPlayerName()) {
            vb.btnStart.isEnabled = true
        } else {
            vb.btnStart.isEnabled = false
        }
    }

    private fun createImageView(waypoint: ViewModel.Waypoint): ImageView {
        val waypointImg = ImageView(this.activity)
        waypointImg.setImageResource(R.drawable.waypoint_todo)
        // Klone die Layout Parameter der Karte
        waypointImg.layoutParams = ConstraintLayout.LayoutParams(vb.imgMap.layoutParams)
        val lp = waypointImg.layoutParams as ConstraintLayout.LayoutParams
        // Lege Constraints fest
        lp.verticalBias = ViewModel.toMapY(waypoint.wpLocation.latitude).toFloat()
        lp.horizontalBias = ViewModel.toMapX(waypoint.wpLocation.longitude).toFloat()
        lp.width = WRAP_CONTENT
        lp.height = WRAP_CONTENT
        lp.bottomToBottom = vb.imgMap.id
        lp.endToEnd = vb.imgMap.id
        lp.startToStart = vb.imgMap.id
        lp.topToTop = vb.imgMap.id
        return waypointImg
    }

    // onPause/onResuem starten/stoppen wir locationUpdates damit die App im hintergrund nicht unnötig Batterie verbraucht
    override fun onPause() {
        super.onPause()
        (activity as MainActivity).stopLocationUpdates()
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).startLocation()
    }

    override fun onDestroyView() {
        super.onDestroyView()

        // View Binding beenden  >  Falls View zerstört wird, aber das Fragment bestehen bleibt
        _vb = null
    }
}