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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditButtonsFragment:Fragment() {

    var _binding:FragmentSetUpButtonsBinding? = null
    val binding get() = _binding!!

    var choosenUri:Uri? = null
    var list_buttons:MutableList<ButtonSettings> = mutableListOf<ButtonSettings>()
    var selectedButton:Int = -1

    private lateinit var dbViewModel: DbViewModel



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentSetUpButtonsBinding.inflate(inflater,container,false)
        dbViewModel = ViewModelProvider(this).get(DbViewModel::class.java)

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            list_buttons = dbViewModel.readSettings() as MutableList<ButtonSettings>
            withContext(Dispatchers.Main){
                renderButtons()
            }
        }
        binding.buttonSaveButtonsSettings.setOnClickListener(){
            dbViewModel.addSettings(list_buttons)
            findNavController().navigateUp()
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbarEditButtons.inflateMenu(R.menu.toolbar_edit_buttons_actions)

        binding.toolbarEditButtons.setOnMenuItemClickListener { menu ->
            when(menu.itemId){
                R.id.add -> {
                    addDialog(requireContext())
                    true
                }
                R.id.delete -> {
                    removeButton()
                    true
                }
                else -> false
            }
        }
        binding.toolbarEditButtons.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

    }

    private fun removeButton() {
        if(selectedButton == -1 || list_buttons.any{selectedButton == it.id}){
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Подтверждение")
            .setMessage("Вы уверены, что хотите удалить кнопку ${list_buttons[selectedButton].title}?")
            .setPositiveButton("Да") { dialog, _ ->
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    dbViewModel.deleteSetting(list_buttons[selectedButton])
                    list_buttons.removeAt(selectedButton)
                    withContext(Dispatchers.Main){
                        renderButtons()
                        dialog.dismiss()
                    }
                }
            }
            .setNegativeButton("Нет") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    fun addDialog(context: Context) {
        val main_dialog = Dialog(context)
        val dialog_binding = DialogAddButtonBinding.inflate(LayoutInflater.from(context))

        main_dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        main_dialog.setContentView(dialog_binding.root)
        main_dialog.setCancelable(true)
        main_dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog_binding.buttonChooseDirectory.setOnClickListener(){
            openDirectoryLauncher.launch(null)
        }
        dialog_binding.switchPosition.setOnCheckedChangeListener { switch, checked ->
            if(checked){
                switch.setText("Справа")
            }else{
                switch.setText("Слева")
            }
        }
        val title = dialog_binding.editTextButtonName.text
        dialog_binding.buttonSaveSettings.setOnClickListener(){
            if (choosenUri != null){
                list_buttons.add(
                    ButtonSettings(
                        id = null,
                        title = title.toString(),
                        uri =  choosenUri!!,
                        position_right = dialog_binding.switchPosition.isChecked
                    )
                )
                main_dialog.dismiss()
                renderButtons()
            }else{
                Toast.makeText(requireContext(),"Директория не выбрана", Toast.LENGTH_LONG).show()
            }
        }

        main_dialog.show()
        choosenUri = null
    }

    private fun renderButtons() {
        binding.linearLayoutButtonsLeft.removeAllViews()
        binding.linearLayoutButtonsRight.removeAllViews()

        var containerView:LinearLayout
        var defaultButtonColor:ColorStateList
        list_buttons.forEachIndexed { index, param ->
            if(param.position_right){
                containerView = binding.linearLayoutButtonsLeft
            }else{
                containerView = binding.linearLayoutButtonsRight
            }
            val button = layoutInflater.inflate(R.layout.example_button,containerView,false) as MaterialButton

            button.text = param.title
            defaultButtonColor = button.backgroundTintList!!
            button.setOnClickListener { but ->
                Toast.makeText(
                    requireContext(),
                    DocumentFile.fromTreeUri(requireContext(), param.uri)!!.name,
                    Toast.LENGTH_LONG
                ).show()
                selectedButton = index
                // Изменение цвета
                binding.linearLayoutButtonsLeft.children.forEach { view ->
                    view.backgroundTintList = defaultButtonColor
                }
                binding.linearLayoutButtonsRight.children.forEach { view ->
                    view.backgroundTintList = defaultButtonColor
                }
                button.backgroundTintList = ColorStateList.valueOf(Color.CYAN)
            }
            if(param.position_right){
                binding.linearLayoutButtonsRight.addView(button)
            }else{
                binding.linearLayoutButtonsLeft.addView(button)
            }
        }
    }

    private val openDirectoryLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {

            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            requireContext().contentResolver.takePersistableUriPermission(uri, takeFlags)

            Log.i("PATH",uri.toString())
            try {
                choosenUri = uri
            }catch (e:Exception){
                Log.i("FOLDER_ERROR",e.toString())
            }


        }
    }


}