package com.dapurku.app.repositori

import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.modeldata.BahanDto
import com.dapurku.app.modeldata.DashboardSummary

interface RepositoryDashboard {
    suspend fun ringkasan(): DashboardSummary
    suspend fun bahanMenipis(): List<BahanDto>
}

class JaringanRepositoryDashboard(
    private val serviceApi: ServiceApiDapurku
) : RepositoryDashboard {

    override suspend fun ringkasan(): DashboardSummary {
        return ServerResponse.tangani(serviceApi.dashboardSummary())
    }

    override suspend fun bahanMenipis(): List<BahanDto> {
        return ServerResponse.tangani(serviceApi.dashboardBahanMenipis())
    }
}
