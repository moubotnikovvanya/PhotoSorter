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
import com.example.photosorter.databinding.DialogAddButtonBinding
import com.example.photosorter.databinding.FragmentSetUpButtonsBinding
import com.example.photosorter.db_room.ButtonSettings
import com.example.photosorter.db_room.DbViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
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

        // Загружаем первую вкладку только при первом запуске экрана
//        if (savedInstanceState == null) {
//            replaceFragment(SectionFragment.newInstance(1))
//        }

        // Обработка нажатий на вкладки
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val selectedFragment = when (tab?.position) {
                    2 -> SectionFragment.newInstance(3)
                    1 -> SectionFragment.newInstance(2)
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