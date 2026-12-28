package com.example.designsystem

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import dev.designsystem.topbar.DsTopBar

class TopBarFragment : Fragment(R.layout.fragment_top_bar) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<DsTopBar>(R.id.demo_top_bar).setOnActionClickListener {
            Toast.makeText(requireContext(), "Mais opções", Toast.LENGTH_SHORT).show()
        }
    }
}