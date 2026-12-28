package com.example.designsystem

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

class CatalogFragment : Fragment(R.layout.fragment_catalog) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.open_bottom_navigation).setOnClickListener { open(BottomNavigationFragment()) }
        view.findViewById<View>(R.id.open_button).setOnClickListener { open(ButtonFragment()) }
        view.findViewById<View>(R.id.open_top_bar).setOnClickListener { open(TopBarFragment()) }
        view.findViewById<View>(R.id.open_text_field).setOnClickListener { open(TextFieldFragment()) }
        view.findViewById<View>(R.id.open_text_area).setOnClickListener { open(TextAreaFragment()) }
    }

    private fun open(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.content, fragment)
            .addToBackStack(null)
            .commit()
    }
}
