package com.aryan.bmicalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

class StatisticsActivity : AppCompatActivity() {

    private lateinit var btnHome: Button
    private lateinit var btnHistory: Button
    private lateinit var btnStatistics: Button
    private lateinit var btnProfile: Button

    private lateinit var tvTotalCalculations: TextView
    private lateinit var tvAverageBMI: TextView
    private lateinit var tvHighestBMI: TextView
    private lateinit var tvLowestBMI: TextView

    private lateinit var tvUnderweightCount: TextView
    private lateinit var tvNormalCount: TextView
    private lateinit var tvOverweightCount: TextView
    private lateinit var tvObeseCount: TextView

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_statistics)

        btnHome = findViewById(R.id.btnHome)
        btnHistory = findViewById(R.id.btnHistory)
        btnStatistics = findViewById(R.id.btnStatistics)
        btnProfile = findViewById(R.id.btnProfile)

        tvTotalCalculations =
            findViewById(R.id.tvTotalCalculations)

        tvAverageBMI =
            findViewById(R.id.tvAverageBMI)

        tvHighestBMI =
            findViewById(R.id.tvHighestBMI)

        tvLowestBMI =
            findViewById(R.id.tvLowestBMI)

        tvUnderweightCount =
            findViewById(R.id.tvUnderweightCount)

        tvNormalCount =
            findViewById(R.id.tvNormalCount)

        tvOverweightCount =
            findViewById(R.id.tvOverweightCount)

        tvObeseCount =
            findViewById(R.id.tvObeseCount)

        database =
            AppDatabase.getDatabase(this)

        btnHome.setOnClickListener {
            val intent =
                Intent(this, MainActivity::class.java)

            startActivity(intent)
            finish()
        }

        btnHistory.setOnClickListener {
            val intent =
                Intent(this, HistoryActivity::class.java)

            startActivity(intent)
            finish()
        }

        btnStatistics.setOnClickListener {
            // Already on Statistics
        }

        btnProfile.setOnClickListener {
            val intent =
                Intent(this, ProfileActivity::class.java)

            startActivity(intent)
            finish()
        }

        loadStatistics()
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    private fun loadStatistics() {

        lifecycleScope.launch {

            val profile =
                database.userProfileDao()
                    .getLatestProfile()

            if (profile == null) {

                showEmptyStatistics()
                return@launch
            }

            val records =
                database.bmiRecordDao()
                    .getRecordsByUser(profile.id)

            if (records.isEmpty()) {

                showEmptyStatistics()
                return@launch
            }

            val total =
                records.size

            val average =
                records.map { it.bmi }
                    .average()

            val highest =
                records.maxOf { it.bmi }

            val lowest =
                records.minOf { it.bmi }

            val underweight =
                records.count {
                    it.category ==
                            getString(
                                R.string.underweight
                            )
                }

            val normal =
                records.count {
                    it.category ==
                            getString(
                                R.string.normal_weight
                            )
                }

            val overweight =
                records.count {
                    it.category ==
                            getString(
                                R.string.overweight
                            )
                }

            val obese =
                records.count {
                    it.category ==
                            getString(
                                R.string.obese
                            )
                }

            runOnUiThread {

                tvTotalCalculations.text =
                    total.toString()

                tvAverageBMI.text =
                    String.format(
                        Locale.US,
                        "%.2f",
                        average
                    )

                tvHighestBMI.text =
                    String.format(
                        Locale.US,
                        "%.2f",
                        highest
                    )

                tvLowestBMI.text =
                    String.format(
                        Locale.US,
                        "%.2f",
                        lowest
                    )

                tvUnderweightCount.text =
                    underweight.toString()

                tvNormalCount.text =
                    normal.toString()

                tvOverweightCount.text =
                    overweight.toString()

                tvObeseCount.text =
                    obese.toString()
            }
        }
    }

    private fun showEmptyStatistics() {

        runOnUiThread {

            tvTotalCalculations.text = "0"
            tvAverageBMI.text = "-"
            tvHighestBMI.text = "-"
            tvLowestBMI.text = "-"

            tvUnderweightCount.text = "0"
            tvNormalCount.text = "0"
            tvOverweightCount.text = "0"
            tvObeseCount.text = "0"
        }
    }
}