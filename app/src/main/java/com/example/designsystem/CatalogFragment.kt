package com.example.designsystem

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.designsystem.databinding.FragmentCatalogBinding

class CatalogFragment : Fragment(R.layout.fragment_catalog) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentCatalogBinding.bind(view)
        binding.openBottomNavigation.setOnClickListener { open(BottomNavigationFragment()) }
        binding.openButton.setOnClickListener { open(ButtonFragment()) }
        binding.openTopBar.setOnClickListener { open(TopBarFragment()) }
        binding.openTextField.setOnClickListener { open(TextFieldFragment()) }
        binding.openTextArea.setOnClickListener { open(TextAreaFragment()) }
    }

    private fun open(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.content, fragment)
            .addToBackStack(null)
            .commit()
    }
}
