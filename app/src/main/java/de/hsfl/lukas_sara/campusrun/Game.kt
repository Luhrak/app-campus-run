package de.hsfl.lukas_sara.campusrun

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import de.hsfl.lukas_sara.campusrun.databinding.FragmentGameBinding


class Game : Fragment() {

    // Deklariere ViewModel und erzeugtes ViewBinding
    private val vm: ViewModel by activityViewModels()
    private var _vb: FragmentGameBinding? = null
    private val vb get() = _vb!!

    private val drawableDictionary = HashMap<ViewModel.Waypoint, ImageView>()


    @SuppressLint("DefaultLocale", "SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate das layout
        _vb = FragmentGameBinding.inflate(inflater, container, false)
        val view = vb.root

        vm.startGame()
        vm.setNameToList()

        // Buttons vom Binding und gebe ihnen ihre Funktion
        vb.btnResult.setOnClickListener {
            // Nutzer Hinweisen: Run abbrechen
            AlertDialog.Builder(activity).setTitle(R.string.abort_run_heading)
                .setMessage(R.string.abort_run).setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.yes) { _, _ ->
                    vm.endGame()
                    findNavController().navigate(R.id.action_game_to_result)
                }.setNegativeButton(R.string.no, null).show()
        }
        vb.btnLeave.setOnClickListener {
            // Nutzer Hinweisen: Run abbrechen
            AlertDialog.Builder(activity).setTitle(R.string.abort_run_heading)
                .setMessage(R.string.abort_run).setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.yes) { _, _ ->
                    vm.endGame()
                    findNavController().navigate(R.id.action_game_to_start)
                }.setNegativeButton(R.string.no, null).show()
        }


        vm.getWaypointList().value?.let { waypoints ->
            for (waypoint in waypoints) {

                val myImage = ImageView(this.activity)

                if (waypoint.wpDone) {
                    myImage.setImageResource(R.drawable.waypoint_todo)
                } else {
                    myImage.setImageResource(R.drawable.waypoint_completed)
                }
                myImage.layoutParams = ConstraintLayout.LayoutParams(vb.imgMap.layoutParams)
                val lp = myImage.layoutParams as ConstraintLayout.LayoutParams
                lp.verticalBias = ViewModel.toMapY(waypoint.wpLocation.latitude).toFloat()
                lp.horizontalBias = ViewModel.toMapX(waypoint.wpLocation.longitude).toFloat()
                lp.width = WRAP_CONTENT
                lp.height = WRAP_CONTENT
                lp.bottomToBottom = vb.imgMap.id
                lp.endToEnd = vb.imgMap.id
                lp.startToStart = vb.imgMap.id
                lp.topToTop = vb.imgMap.id
                val neededView = vb.mapConstraintLayout
                neededView.addView(myImage)
                drawableDictionary[waypoint] = myImage
            }
        }

        // Nehme die Spielzeit aus dem ViewModel und packe es in die Textbox in der UI
        vm.getElapsedTime().observe(viewLifecycleOwner) {
            vb.txtTimeFill.text = String.format(
                "%#.1f", it / 1000.0
            ) + " " + resources.getString(R.string.second_abbreviation)
        }

        vm.getFlagDoneCount().observe(viewLifecycleOwner) {
            vb.txtFlagsFill.text =
                it.toString() + " / " + vm.getWaypointList().value?.size.toString()
        }

        // Spielerposition
        vm.getLocation().observe(viewLifecycleOwner) {
            it?.let {
                val layoutParams = vb.imgLocationPin.layoutParams as ConstraintLayout.LayoutParams
                layoutParams.horizontalBias = vm.getMapX().toFloat()
                layoutParams.verticalBias = vm.getMapY().toFloat()
                vb.imgLocationPin.layoutParams = layoutParams

                // Markiere Flaggen in 5 meter Nähe als fertig
                vm.markWaypointsDone(it)

                vm.getWaypointList().value?.let { waypoints ->
                    for (waypoint in waypoints) {
                        // Hack: Durch die Mutation des Waypoint Objekts kann es sein dass sich der Hash ändert und die Image View nicht zuweisbar ist
                        val point: ImageView? = drawableDictionary[waypoint]
                        point?.setImageResource(if (waypoint.wpDone) R.drawable.waypoint_completed else R.drawable.waypoint_todo)
                    }
                }

                // Wenn alle Punkte abgelaufen sind wechsle zu Result
                if (vm.getWaypointList().value?.all { p -> p.wpDone } == true) {
                    vm.endGame()
                    findNavController().navigate(R.id.action_game_to_result)
                }
            }
        }
        return view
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
        vm.resetGame()

        // View Binding beenden  >  Falls View zerstört wird, aber das Fragment bestehen bleibt
        _vb = null
    }
}