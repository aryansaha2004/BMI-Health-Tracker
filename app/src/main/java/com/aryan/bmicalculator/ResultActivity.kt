package com.aryan.bmicalculator

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class ResultActivity : AppCompatActivity() {

    private lateinit var tvGreeting: TextView
    private lateinit var tvBMI: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvHealthyRange: TextView
    private lateinit var tvPersonalDetails: TextView
    private lateinit var tvHealthTip: TextView

    private lateinit var tvIndicatorValue: TextView
    private lateinit var indicatorBar: View

    private lateinit var btnReset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_result)

        tvGreeting =
            findViewById(R.id.tvGreeting)

        tvBMI =
            findViewById(R.id.tvBMI)

        tvCategory =
            findViewById(R.id.tvCategory)

        tvHealthyRange =
            findViewById(R.id.tvHealthyRange)

        tvPersonalDetails =
            findViewById(R.id.tvPersonalDetails)

        tvHealthTip =
            findViewById(R.id.tvHealthTip)

        tvIndicatorValue =
            findViewById(R.id.tvIndicatorValue)

        indicatorBar =
            findViewById(R.id.indicatorBar)

        btnReset =
            findViewById(R.id.btnReset)

        val name =
            intent.getStringExtra("name")
                ?: getString(R.string.hello_name_default)

        val age =
            intent.getIntExtra("age", 0)

        val gender =
            intent.getStringExtra("gender")
                ?: getString(R.string.not_specified)

        val height =
            intent.getDoubleExtra("height", 0.0)

        val weight =
            intent.getDoubleExtra("weight", 0.0)

        val bmi =
            intent.getDoubleExtra("bmi", 0.0)

        val category =
            intent.getStringExtra("category")
                ?: getString(R.string.default_category)

        val healthTip =
            intent.getStringExtra("healthTip")
                ?: getString(R.string.default_health_tip)

        val minHealthyWeight =
            intent.getDoubleExtra(
                "minHealthyWeight",
                0.0
            )

        val maxHealthyWeight =
            intent.getDoubleExtra(
                "maxHealthyWeight",
                0.0
            )

        tvGreeting.text =
            getString(
                R.string.hello_name_default
            ) + ", " + name

        tvBMI.text =
            String.format(
                Locale.US,
                "%.2f",
                bmi
            )

        tvCategory.text =
            category

        tvHealthyRange.text =
            String.format(
                Locale.US,
                "%.1f kg - %.1f kg",
                minHealthyWeight,
                maxHealthyWeight
            )

        tvPersonalDetails.text =
            String.format(
                Locale.US,
                "Age: %d | Gender: %s\nHeight: %.1f cm | Weight: %.1f kg",
                age,
                gender,
                height,
                weight
            )

        tvHealthTip.text =
            healthTip

        setupBMIIndicator(bmi)

        btnReset.setOnClickListener {

            val intent =
                Intent(
                    this,
                    MainActivity::class.java
                )

            intent.putExtra(
                "RESET_FIELDS",
                true
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP

            startActivity(intent)

            finish()
        }
    }

    private fun setupBMIIndicator(bmi: Double) {

        tvIndicatorValue.text =
            String.format(
                Locale.US,
                "Your BMI: %.2f",
                bmi
            )

        val maxBMI = 40.0

        val limitedBMI =
            bmi.coerceIn(10.0, maxBMI)

        val percentage =
            ((limitedBMI - 10.0) / 30.0)
                .toFloat()

        indicatorBar.post {

            val parentWidth =
                (indicatorBar.parent as View).width

            val availableWidth =
                parentWidth -
                        indicatorBar.width

            val position =
                (availableWidth * percentage)
                    .toInt()

            indicatorBar.translationX =
                position.toFloat()
        }

        when {

            bmi < 18.5 -> {
                tvIndicatorValue.setTextColor(
                    Color.rgb(25, 118, 210)
                )
            }

            bmi < 25.0 -> {
                tvIndicatorValue.setTextColor(
                    Color.rgb(46, 125, 50)
                )
            }

            bmi < 30.0 -> {
                tvIndicatorValue.setTextColor(
                    Color.rgb(245, 124, 0)
                )
            }

            else -> {
                tvIndicatorValue.setTextColor(
                    Color.rgb(198, 40, 40)
                )
            }
        }
    }
}