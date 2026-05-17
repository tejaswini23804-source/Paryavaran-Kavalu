package com.example.paryavaran_kavalu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paryavaran_kavalu.data.model.WasteReport
import com.example.paryavaran_kavalu.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {
    private val _reports = MutableStateFlow<List<WasteReport>>(emptyList())
    val reports: StateFlow<List<WasteReport>> = _reports.asStateFlow()

    private val _selectedReport = MutableStateFlow<WasteReport?>(null)
    val selectedReport: StateFlow<WasteReport?> = _selectedReport.asStateFlow()

    init {
        refreshReports()
    }

    fun refreshReports() {
        viewModelScope.launch {
            try {
                _reports.value = ReportRepository.getAllReports()
            } catch (_: Exception) {
                _reports.value = emptyList()
            }
        }
    }

    fun selectReport(report: WasteReport) {
        _selectedReport.value = report
    }

    fun clearSelection() {
        _selectedReport.value = null
    }

    fun markReportCleaned() {
        val report = _selectedReport.value ?: return
        viewModelScope.launch {
            try {
                ReportRepository.markReportCleaned(report.id)
                refreshReports()
                _selectedReport.value = report.copy(status = "Cleaned")
            } catch (_: Exception) {
            }
        }
    }
}
