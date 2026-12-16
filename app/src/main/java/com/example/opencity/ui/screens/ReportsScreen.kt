package com.example.opencity.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opencity.R
import com.example.opencity.models.Report
import com.example.opencity.models.ReportStatus
import com.example.opencity.ui.components.ReportCard
import com.example.opencity.ui.components.TopBar
import com.example.opencity.ui.view_models.ReportsViewModel
import com.example.opencity.ui.view_models.ReportsViewModelResult
import com.example.opencity.ui.view_models.ui_states.ReportsViewUiState

@Composable
fun ReportsScreen(
    onReportClick: (Int) -> Unit = {},
    viewModel: ReportsViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reports by viewModel.reportsList.collectAsStateWithLifecycle() // ReportsViewModelResult<List<Report>>
    LaunchedEffect(viewModel) { viewModel.refreshReports() } // Lauches once on COMPOSITION, not on REcomposition

    when (uiState) {
        // TODO: make the loading screen
        is ReportsViewUiState.Loading -> { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        is ReportsViewUiState.Error -> TODO()
        is ReportsViewUiState.Success -> {
            Column(modifier = Modifier.fillMaxSize()) {
            TopBar(stringResource(R.string.reports_top_bar_title), stringResource(R.string.reports_top_bar_description))
                when (val result = reports) {
                    is ReportsViewModelResult.Loading -> { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                    is ReportsViewModelResult.NotFound, // should never happen, but ok
                    is ReportsViewModelResult.LoadError -> TODO() // show an error message
                    is ReportsViewModelResult.Success -> {
                        val reportList = result.value
                        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            if (reportList.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.reports_no_reports_to_show)) }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {items(items = reportList, key = { report: Report -> report.id }) { report: Report ->
                                    val displayedReport = report.copy(status = report.status)
                                    ReportCard(report = displayedReport, onClick = { onReportClick(displayedReport.id) })
                                }}
                            }
                        }
                    }
                }
            }
        }
        else -> throw Error("INVALID MainViewUiState DETECTED!!")
    }
}
