package com.dapurku.app.uicontroller.route

import com.dapurku.app.R

// Form riwayat: daftarId = ID_MANUAL untuk catatan manual,
// selain itu berarti dibuat dari daftar selesai tersebut.
object DestinasiFormRiwayat : DestinasiNavigasi {
    override val route = "riwayat_form"
    override val titleRes = R.string.judul_form_riwayat

    const val routeWithArgs = "riwayat_form/{daftarId}"
    const val daftarIdArg = "daftarId"
    const val ID_MANUAL = -1
}
