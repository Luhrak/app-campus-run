package de.hsfl.lukas_sara.campusrun

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import de.hsfl.lukas_sara.campusrun.databinding.FragmentStartBinding


class Start : Fragment() {

    // Deklariere ViewModel und erzeugtes ViewBinding
    private val vm: ViewModel by activityViewModels()
    private var _vb: FragmentStartBinding? = null
    private val vb get() = _vb!!


    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate das layout
        _vb = FragmentStartBinding.inflate(inflater, container, false)
        val view = vb.root


        // Button States
        if (vm.validRunLength() or vm.validCachedWaypointList()) {
            vb.btnCreate.background = resources.getDrawable(R.drawable.button_grey)
            vb.btnRetry.background = resources.getDrawable(R.drawable.button)
        } else {
            vb.btnCreate.background = resources.getDrawable(R.drawable.button)
            vb.btnRetry.isEnabled = false
        }
        // Buttons vom Binding und gebe ihnen ihre Funktion
        vb.btnCreate.setOnClickListener {
            if (vm.validRunLength()) {
                // Nutzer Hinweisen: Run Überschreiben
                AlertDialog.Builder(activity).setTitle(R.string.alrt_overwrite_run_heading)
                    .setMessage(R.string.alrt_overwrite_run)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton(R.string.yes) { _, _ ->
                        vm.clearWaypoints()
                        findNavController().navigate(R.id.action_start_to_create)
                    }.setNegativeButton(R.string.no, null).show()
            } else {
                vm.clearWaypoints()
                findNavController().navigate(R.id.action_start_to_create)
            }
        }
        vb.btnRetry.setOnClickListener {
            if (vm.validRunLength()) {
                findNavController().navigate(R.id.action_start_to_rename)
            } else if (vm.validCachedWaypointList()) {
                vm.useCachedWaypointList()
                findNavController().navigate(R.id.action_start_to_game)
            }
        }


        // Highscore
        // Damit Cycler funktioniert müssen wir ein Layout Manger hinzufügen
        vb.highscoreCycler.layoutManager = LinearLayoutManager(this.activity)

        val adapter = HighscoreItemAdapter()
        vb.highscoreCycler.adapter = adapter

        vm.getScoreList().observe(viewLifecycleOwner) {
            it?.let {
                // Sortiert (nach kleinster Zeit)
                it.sortBy { it.playerScore }
                adapter.data = it
            }
        }
        return view
    }


    override fun onDestroyView() {
        super.onDestroyView()
        // View Binding beenden  >  Falls View zerstört wird, aber das Fragment bestehen bleibt
        _vb = null
    }
}