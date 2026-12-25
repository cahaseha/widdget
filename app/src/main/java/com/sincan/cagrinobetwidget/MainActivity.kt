package com.sincan.cagrinobetwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvUpdated: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tv_status)
        tvUpdated = findViewById(R.id.tv_updated)
        val btnRefresh = findViewById<Button>(R.id.btn_refresh)
        val btnAddWidget = findViewById<Button>(R.id.btn_add_widget)

        DutyRefreshWorker.schedulePeriodic(this)
        renderCached()
        refreshNow()

        btnRefresh.setOnClickListener {
            refreshNow()
        }

        btnAddWidget.setOnClickListener {
            requestPinWidget()
        }
    }

    private fun renderCached() {
        tvStatus.text = DutyPrefs.getDisplayText(this)
        tvUpdated.text = "Son güncelleme: ${DutyPrefs.getLastUpdated(this)}"
    }

    private fun refreshNow() {
        tvStatus.text = "Güncelleniyor..."
        lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                try {
                    val doctor = DutyPrefs.getDoctorName(applicationContext)
                    val result = ScheduleParser.fetchTodayDuty(doctorName = doctor)
                    val formatted = ScheduleParser.formatWidgetText(result)
                    DutyPrefs.saveResult(applicationContext, formatted)
                    DutyWidgetProvider.updateAllWidgets(applicationContext)
                    formatted
                } catch (e: Exception) {
                    "Bağlantı hatası: tekrar deneyin"
                }
            }
            tvStatus.text = text
            tvUpdated.text = "Son güncelleme: ${DutyPrefs.getLastUpdated(this@MainActivity)}"
        }
    }

    private fun requestPinWidget() {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, DutyWidgetProvider::class.java)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(
                this,
                "Ana ekrana uzun basıp Widget'lar bölümünden 'Bugün Neredeyim?' widget'ını ekleyebilirsiniz.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
