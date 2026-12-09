package com.example.factugest.ui.navigation

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.example.factugest.R

enum class FactuGestDestination(@param:StringRes val titleRes: Int) : NavKey {
    Home(R.string.screen_home),
    Invoices(R.string.screen_invoices),
    Clients(R.string.screen_clients),
    Settings(R.string.screen_settings)
}
