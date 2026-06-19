package de.hsfl.lukas_sara.campusrun

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import de.hsfl.lukas_sara.campusrun.databinding.FragmentRenameBinding
import java.util.Collections


class Rename : Fragment() {

    // Deklariere ViewModel und erzeugtes ViewBinding
    private val vm: ViewModel by activityViewModels()
    private var _vb: FragmentRenameBinding? = null
    private val vb get() = _vb!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _vb = FragmentRenameBinding.inflate(inflater, container, false)
        val view = vb.root

        updateGoButtonState()
        vb.btnGo.setOnClickListener {
            if (vm.validPlayerName()) {
                findNavController().navigate(R.id.action_rename_to_game)
            } else Toast.makeText(
                this.activity, R.string.tst_name_req, Toast.LENGTH_SHORT
            ).show()

        }
        vb.fragmentContainerView.setOnClickListener { findNavController().navigate(R.id.action_rename_to_start) }

        vb.txtNameField.setText(vm.getPlayerName().value)
        vb.txtNameField.addTextChangedListener {
            vm.setPlayerName(vb.txtNameField.text.toString())
            updateGoButtonState()
        }


        // CYCLER VIEW
        // Damit Cycler funktioniert müssen wir ein Layout Manger hinzufügen
        vb.usernameCycler.layoutManager = LinearLayoutManager(this.activity)
        val adapter = UsernameItemAdapter()
        vb.usernameCycler.adapter = adapter
        (vb.usernameCycler.adapter as UsernameItemAdapter).onItemClick = { value ->
            vb.txtNameField.setText(value)
        }
        vm.getNameList().observe(viewLifecycleOwner) {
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

                vm.getNameList().value?.let {
                    Collections.swap(it, dragItemIndex, dragTargetIndex)
                    adapter.notifyItemMoved(dragItemIndex, dragTargetIndex)
                }

                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val delPosition = viewHolder.adapterPosition
                if (vm.getNameList().value?.get(delPosition) != null) {
                    vm.getNameList().value?.let {
                        val delItem = it[delPosition]

                        it.removeAt(delPosition)
                        adapter.notifyItemRemoved(delPosition)

                        // User Möglichkeit geben versehenlich gelöschtes wiederherzustellen
                        Snackbar.make(
                            vb.usernameCycler,
                            (resources.getString(R.string.deleted)) + " $delItem",
                            Snackbar.LENGTH_LONG
                        ).setAction(R.string.undo) {
                            vm.getNameList().value?.add(delPosition, delItem)
                            adapter.notifyItemInserted(delPosition)
                        }.show()
                    }
                }
            }
        })
        helper.attachToRecyclerView(vb.usernameCycler)

        return view
    }


    private fun updateGoButtonState() {
        if (vm.validPlayerName()) {
            vb.btnGo.isEnabled = true
        } else {
            vb.btnGo.isEnabled = false
        }
    }

}