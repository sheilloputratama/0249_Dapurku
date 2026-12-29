package com.dapurku.app.uicontroller.route

import com.dapurku.app.R

// Satu layar form untuk tambah dan ubah (layar 06 SRS):
// id = ID_BARU berarti tambah bahan baru.
object DestinasiFormBahan : DestinasiNavigasi {
    override val route = "bahan_form"
    override val titleRes = R.string.judul_bahan

    const val routeWithArgs = "bahan_form/{id}"
    const val itemIdArg = "id"
    const val ID_BARU = -1
}
