package com.example.photosorter.fragments

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.photosorter.adapters.AdapterViewPage
import com.example.photosorter.FragmentCommunicator
import com.example.photosorter.R
import com.example.photosorter.dataStore
import com.example.photosorter.databinding.FragmentImageShowcaseBinding
import com.example.photosorter.db_room.ButtonSettings
import com.example.photosorter.db_room.DbViewModel
import com.example.photosorter.prefNames
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImageShowcaseFragment: Fragment() {

    var _binding:FragmentImageShowcaseBinding? = null
    val binding get() = _binding!!
    val viewModel: FragmentCommunicator by activityViewModels()
    var moved_images =  mutableListOf<Pair<Uri,Uri>>()

    lateinit var list_buttons:List<ButtonSettings>
    lateinit var dbViewModel: DbViewModel
    lateinit var adapter:AdapterViewPage

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentImageShowcaseBinding.inflate(inflater,container,false)


        val prefFlow: Flow<Int> = requireContext().dataStore.data.map { preferences ->
            preferences[prefNames.section] ?: 1
        }

        dbViewModel = ViewModelProvider(this).get(DbViewModel::class.java)
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {

            prefFlow.collect{ section ->
                list_buttons = dbViewModel.readSettings(section)                                  ////////////////////////////////////////
                withContext(Dispatchers.Main){
                    renderButtons(list_buttons)
                }
            }
        }



        return binding.root
    }

    fun renderButtons(list:List<ButtonSettings>){
        adapter = AdapterViewPage(viewModel.images!!.toMutableList<DocumentFile>())

        binding.viewPager.adapter = adapter
        binding.viewPager.setCurrentItem(viewModel.position!!,false)



        var containerView: LinearLayout
        list.forEach { param ->
            if(param.position_right){
                containerView = binding.linLayButLeftShowcase
            }else{
                containerView = binding.linLayButRightShowcase
            }
            val button = layoutInflater.inflate(R.layout.example_button,containerView,false) as MaterialButton

            button.text = param.title
            button.setOnClickListener {
                it.isClickable = false

                val position = binding.viewPager.currentItem
                val currentFile = adapter.getFileAt(position) ?: return@setOnClickListener

                viewLifecycleOwner.lifecycleScope.launch {
                    val isMoved = withContext(Dispatchers.IO) {
                        moveDocumentFile(
                            requireContext(),
                            currentFile,
                            DocumentFile.fromTreeUri(requireContext(), viewModel.uri!!)!!,
                            DocumentFile.fromTreeUri(requireContext(),param.uri)!!
                        )
                    }
                    if (isMoved) {
                        adapter.removeAt(position)
                    }
                }
                it.isClickable = true
            }

            if(param.position_right){
                binding.linLayButRightShowcase.addView(button)
            }else{
                binding.linLayButLeftShowcase.addView(button)
            }

        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.inflateMenu(R.menu.toolbar_image_actions)

        binding.toolbar.setOnMenuItemClickListener { menu ->
            when(menu.itemId){
                R.id.undo -> {
                    if (moved_images.isNotEmpty()){
                        undo_moveDocFile(
                            requireContext(),
                            DocumentFile.fromTreeUri(requireContext(),moved_images.last().first)!!,
                            DocumentFile.fromTreeUri(requireContext(),moved_images.last().second)!!,
                            DocumentFile.fromTreeUri(requireContext(), viewModel.uri!!)!!
                        )
                    }
                    true
                }
                R.id.copy -> {
                    true
                }
                R.id.delete -> {
                    true
                }
                else -> false
            }
        }
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

    }



    fun moveDocumentFile(
        context: Context,
        sourceFile: DocumentFile,
        sourceParent: DocumentFile,
        targetParent: DocumentFile
    ): Boolean {
        if(sourceParent.uri == targetParent.uri) return false
        return try {
            val movedUri = DocumentsContract.moveDocument(
                context.contentResolver,
                sourceFile.uri,
                sourceParent.uri,
                targetParent.uri
            )
            if (movedUri != null) moved_images.add(Pair(movedUri,targetParent.uri))
            movedUri != null
        } catch (e: Exception) {
            false
        }
    }
    fun undo_moveDocFile(
        context: Context,
        sourceFile: DocumentFile,
        sourceParent: DocumentFile,
        targetParent: DocumentFile
    ): Boolean {
        if(sourceParent.uri == targetParent.uri) return false
        return try {
            val movedUri = DocumentsContract.moveDocument(
                context.contentResolver,
                sourceFile.uri,
                sourceParent.uri,
                targetParent.uri
            )
            moved_images.removeAt(moved_images.size - 1)
            if(movedUri != null){
                (binding.viewPager.adapter as AdapterViewPage).addAt(binding.viewPager.currentItem, DocumentFile.fromTreeUri(requireContext(),movedUri)!!)
            }
            movedUri != null
        } catch (e: Exception) {
            false
        }
    }



}