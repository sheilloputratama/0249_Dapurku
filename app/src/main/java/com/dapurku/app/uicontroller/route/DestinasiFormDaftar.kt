package com.dapurku.app.uicontroller.route

import com.dapurku.app.R

// Form daftar belanja: id = ID_BARU untuk membuat daftar manual baru.
object DestinasiFormDaftar : DestinasiNavigasi {
    override val route = "daftar_form"
    override val titleRes = R.string.judul_tambah_daftar

    const val routeWithArgs = "daftar_form/{id}"
    const val itemIdArg = "id"
    const val ID_BARU = -1
}
