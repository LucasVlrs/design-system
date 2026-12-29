package com.example.designsystem

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.designsystem.databinding.FragmentButtonBinding

class ButtonFragment : Fragment(R.layout.fragment_button) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentButtonBinding.bind(view)
        for (button in listOf(binding.demoPrimary, binding.demoSecondary)) {
            button.setOnClickListener {
                Toast.makeText(requireContext(), "Botão acionado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
