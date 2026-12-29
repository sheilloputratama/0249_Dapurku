package com.dapurku.app.uicontroller.route

import com.dapurku.app.R

// Form item di dalam satu daftar: itemId = ID_BARU untuk item baru.
object DestinasiFormItem : DestinasiNavigasi {
    override val route = "item_form"
    override val titleRes = R.string.judul_item

    const val routeWithArgs = "item_form/{daftarId}/{itemId}"
    const val daftarIdArg = "daftarId"
    const val itemIdArg = "itemId"
    const val ID_BARU = -1
}
