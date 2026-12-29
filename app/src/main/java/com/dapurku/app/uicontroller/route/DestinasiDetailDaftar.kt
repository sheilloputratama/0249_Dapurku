package com.dapurku.app.uicontroller.route

import com.dapurku.app.R

object DestinasiDetailDaftar : DestinasiNavigasi {
    override val route = "daftar_detail"
    override val titleRes = R.string.judul_detail_daftar

    const val routeWithArgs = "daftar_detail/{id}"
    const val itemIdArg = "id"
}
