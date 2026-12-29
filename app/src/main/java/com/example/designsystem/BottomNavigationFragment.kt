package com.example.designsystem

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import dev.designsystem.bottomnavigation.BottomNavigationItem
import dev.designsystem.bottomnavigation.BottomNavigationShape
import dev.designsystem.bottomnavigation.DsBottomNavigation

class BottomNavigationFragment : Fragment(R.layout.fragment_bottom_navigation) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val navigation = view.findViewById<DsBottomNavigation>(R.id.demo_navigation)
        val page = view.findViewById<TextView>(R.id.navigation_page)
        val items = listOf(
            BottomNavigationItem("Início", R.drawable.ic_navigation_home),
            BottomNavigationItem("Busca", R.drawable.ic_navigation_search, "Busca"),
            BottomNavigationItem("Favoritos", R.drawable.ic_navigation_star),
            BottomNavigationItem("Perfil", R.drawable.ic_navigation_person, "Perfil"),
            BottomNavigationItem("Ajustes", R.drawable.ic_navigation_settings, "Ajustes")
        )
        navigation.setItems(items)
        page.text = navigation.selectedItem?.id
        navigation.setOnItemSelectedListener { page.text = it.id }
        view.findViewById<View>(R.id.navigation_shape).setOnClickListener {
            navigation.shape = if (navigation.shape == BottomNavigationShape.CURVED)
                BottomNavigationShape.STRAIGHT else BottomNavigationShape.CURVED
        }
    }
}

