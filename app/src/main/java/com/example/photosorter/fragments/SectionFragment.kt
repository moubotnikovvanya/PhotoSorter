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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.core.view.children
import androidx.datastore.preferences.core.edit
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.photosorter.R
import com.example.photosorter.dataStore
import com.example.photosorter.databinding.DialogAddButtonBinding
import com.example.photosorter.databinding.FragmentSectionBinding
import com.example.photosorter.db_room.ButtonSettings
import com.example.photosorter.db_room.DbViewModel
import com.example.photosorter.prefNames
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SectionFragment:Fragment(){

    var _binding:FragmentSectionBinding? = null
    val binding get() = _binding!!

    companion object{
        private const val ARG_SECTION = "section"
        fun newInstance(section:Int): SectionFragment{
            return SectionFragment().apply {
                arguments = bundleOf(
                    ARG_SECTION to section
                )
            }
        }
    }

    lateinit var dbViewModel: DbViewModel
    private val sharedViewModel: EditButtonsFragment.SharedTabsViewModel by viewModels({requireParentFragment()})

    var list_buttons:MutableList<ButtonSettings> = mutableListOf<ButtonSettings>()
    var choosenUri:Uri? = null
    var selectedButton:Int = -1
    var section:Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSectionBinding.inflate(inflater,container,false)

        try {
            section = (arguments?.getInt(ARG_SECTION) ?: 1)
            dbViewModel = ViewModelProvider(this).get(DbViewModel::class.java)


            binding.buttonSaveButtonsSettings.setOnClickListener(){
                viewLifecycleOwner.lifecycleScope.launch {
                    requireContext().dataStore.updateData {
                        it.toMutablePreferences().also { preferences ->
                            preferences[prefNames.section] = section
                        }
                    }
                }
                dbViewModel.addSettings(section.toInt(),list_buttons)
                findNavController().navigateUp()
            }

            viewLifecycleOwner.lifecycleScope.launch {
                list_buttons = withContext(Dispatchers.IO){
                    dbViewModel.readSettings(section) as MutableList<ButtonSettings>
                }
                if (!isAdded || view == null) return@launch

                withContext(Dispatchers.Main){
                    renderButtons()
                }
            }
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED){
                    sharedViewModel.actions.collect{ action ->
                        when(action){
                            EditButtonsFragment.ToolbarToSectionInterface.action_add -> addDialog(requireContext())
                            EditButtonsFragment.ToolbarToSectionInterface.action_remove -> removeButton()
                        }
                    }
                }
            }
        }catch (e:Exception){
            saveErrorToFile(requireContext(),e)
        }


        return binding.root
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
                        position_right = dialog_binding.switchPosition.isChecked,
                        section_number = section.toInt()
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

        var containerView: LinearLayout
        var defaultButtonColor: ColorStateList
        list_buttons.forEachIndexed { index, param ->
            if(param.position_right){
                containerView = binding.linearLayoutButtonsRight
            }else{
                containerView = binding.linearLayoutButtonsLeft
            }
            val inflater = LayoutInflater.from(containerView.context)
            val button = inflater.inflate(R.layout.example_button,containerView,false) as MaterialButton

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

fun saveErrorToFile(context: Context, throwable: Throwable, message: String = "") {
    try {
        // Создаем (или открываем) файл во внутренней директории приложения
        val logFile = File(context.getExternalFilesDir(null), "error_log.txt")

        // Форматируем текущую дату и время
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        // Формируем текст записи
        val logEntry = buildString {
            appendLine("=== $timestamp ===")
            if (message.isNotEmpty()) appendLine("Сообщение: $message")
            appendLine(throwable.stackTraceToString())
            appendLine() // Пустая строка для разделения записей
        }

        // appendText дописывает текст в конец файла, не перезаписывая старые логи
        logFile.appendText(logEntry)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}