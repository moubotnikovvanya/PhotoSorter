package com.example.photosorter.fragments

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.children
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.example.photosorter.FragmentCommunicator
import com.example.photosorter.R
import com.example.photosorter.dataStore
import com.example.photosorter.databinding.DialogAddButtonBinding
import com.example.photosorter.databinding.FragmentSetUpButtonsBinding
import com.example.photosorter.db_room.ButtonSettings
import com.example.photosorter.db_room.DbViewModel

import com.example.photosorter.prefNames
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditButtonsFragment:Fragment() {

    var _binding:FragmentSetUpButtonsBinding? = null
    val binding get() = _binding!!



    private lateinit var dbViewModel: DbViewModel



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentSetUpButtonsBinding.inflate(inflater,container,false)
        dbViewModel = ViewModelProvider(this).get(DbViewModel::class.java)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbarEditButtons.inflateMenu(R.menu.toolbar_edit_buttons_actions)

        val sharedTabsViewModel: SharedTabsViewModel by viewModels()
        binding.toolbarEditButtons.setOnMenuItemClickListener { menu ->
            when(menu.itemId){
                R.id.add -> {
                    sharedTabsViewModel.sendAction(
                        ToolbarToSectionInterface.action_add
                    )
                    true
                }
                R.id.delete -> {
                    sharedTabsViewModel.sendAction(
                        ToolbarToSectionInterface.action_remove
                    )
                    true
                }
                else -> false
            }
        }
        binding.toolbarEditButtons.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        val prefFlow: Flow<Int> = requireContext().dataStore.data.map { preferences ->
            val section = preferences[prefNames.section] ?: 1
            return@map section
        }
        viewLifecycleOwner.lifecycleScope.launch{
            binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    val selectedFragment = when ((tab?.position ?: 0) + 1) {
                        3 -> SectionFragment.newInstance(3)
                        2 -> SectionFragment.newInstance(2)
                        else -> SectionFragment.newInstance(1)
                    }
                    replaceFragment(selectedFragment)
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {
                    // Вызывается при уходе с вкладки (обычно оставляют пустым)
                }

                override fun onTabReselected(tab: TabLayout.Tab?) {
                    // Вызывается при повторном нажатии на уже активную вкладку
                }
            })
            binding.tabLayout.selectTab(binding.tabLayout.getTabAt(prefFlow.first() - 1))
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) { // true = перехватываем нажатие
                override fun handleOnBackPressed() {
                    viewLifecycleOwner.lifecycleScope.launch {
                        requireContext().dataStore.updateData {
                            it.toMutablePreferences().also { preferences ->
                                preferences[prefNames.section] = binding.tabLayout.selectedTabPosition + 1
                            }
                        }
                        isEnabled = false
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )


    }



    private fun replaceFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(binding.fragmentContainerView.id, fragment)
            .commit()
    }

    sealed interface ToolbarToSectionInterface{
        data object action_add : ToolbarToSectionInterface
        data object action_remove : ToolbarToSectionInterface
    }
    class SharedTabsViewModel: ViewModel(){
        private val _actions = MutableSharedFlow<ToolbarToSectionInterface>()
        val actions = _actions.asSharedFlow()
        fun sendAction(action: ToolbarToSectionInterface){
            viewModelScope.launch {
                _actions.emit(action)
            }
        }
    }

}