package com.example.qpiqueapp.ui.start

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.R

class StartFragment : Fragment(R.layout.fragment_start) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Por ahora siempre arranca en Productos
        NavHostFragment.findNavController(this)
            .navigate(R.id.nav_transform)
    }
}
