package com.example.designsystem

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment

class ButtonFragment : Fragment(R.layout.fragment_button) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        for (id in listOf(R.id.demo_primary, R.id.demo_secondary)) {
            view.findViewById<View>(id).setOnClickListener {
                Toast.makeText(requireContext(), "Botão acionado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}