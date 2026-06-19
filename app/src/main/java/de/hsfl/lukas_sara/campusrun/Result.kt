package de.hsfl.lukas_sara.campusrun

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import de.hsfl.lukas_sara.campusrun.databinding.FragmentResultBinding


class Result : Fragment() {

    // Deklariere ViewModel und erzeugtes ViewBinding
    private val vm: ViewModel by activityViewModels()
    private var _vb: FragmentResultBinding? = null
    private val vb get() = _vb!!


    @SuppressLint("DefaultLocale", "SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate das layout
        _vb = FragmentResultBinding.inflate(inflater, container, false)
        val view = vb.root

        // Buttons vom Binding und gebe ihnen ihre Funktion
        vb.btnDone.setOnClickListener { findNavController().navigate(R.id.action_result_to_start) }
        vb.rsltBtnRetry.setOnClickListener { findNavController().navigate(R.id.action_result_to_game) }

        vm.getPlayerName().observe(viewLifecycleOwner) {
            if (vm.getGameWon()) {
                vb.txtHeadingResult.text = resources.getString(R.string.rslt_txt_won)
                vb.txtWellDone.text =
                    (resources.getString(R.string.rslt_txt_won_desc)) + " " + it + "!"
            } else {
                vb.txtHeadingResult.text = resources.getString(R.string.rslt_txt_abort)
                vb.txtStatistics.text =
                    (resources.getString(R.string.rslt_txt_abort_desc)) + " " + it + "?"
            }

        }

        // Spielzeit live beobachten
        vm.getElapsedTime().observe(viewLifecycleOwner) {
            vb.txtTimeFill.text = String.format(
                "%#.1f", it / 1000.0
            ) + " " + (resources.getString(R.string.second_abbreviation))
        }

        // Rundistance & Flagcount (live data hier nicht nötig weil es sich außerhalb des spiels nicht verändert)
        vb.txtDistanceFill.text = String.format(
            "%.0f", vm.getRunDistance()
        ) + (resources.getString(R.string.meter_abbreviation))
        vb.txtFlagsFill.text =
            vm.getFlagDoneCount().value.toString() + " / " + vm.getWaypointList().value?.size.toString()


        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // View Binding beenden  >  Falls View zerstört wird, aber das Fragment bestehen bleibt
        _vb = null
    }
}