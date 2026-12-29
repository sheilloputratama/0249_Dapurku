package com.dapurku.app.uicontroller.route

import com.dapurku.app.R

object DestinasiDetailRiwayat : DestinasiNavigasi {
    override val route = "riwayat_detail"
    override val titleRes = R.string.judul_detail_riwayat

    const val routeWithArgs = "riwayat_detail/{id}"
    const val itemIdArg = "id"
}
