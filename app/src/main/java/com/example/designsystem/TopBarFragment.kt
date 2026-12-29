package com.example.designsystem

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.designsystem.databinding.FragmentTopBarBinding

class TopBarFragment : Fragment(R.layout.fragment_top_bar) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentTopBarBinding.bind(view)
        binding.demoTopBar.setOnActionClickListener {
            Toast.makeText(requireContext(), "Mais opções", Toast.LENGTH_SHORT).show()
        }
    }
}
