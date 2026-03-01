package com.icefishpuzzle.jfdsr.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.icefishpuzzle.jfdsr.R
import com.icefishpuzzle.jfdsr.util.PrefsManager

class StatisticsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var prefsManager: PrefsManager
    private lateinit var tvTotalStars: TextView
    private lateinit var tvCompletedCount: TextView
    private lateinit var tvTotalAttempts: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        prefsManager = PrefsManager(this)

        tvTotalStars = findViewById(R.id.tv_total_stars)
        tvCompletedCount = findViewById(R.id.tv_completed_count)
        tvTotalAttempts = findViewById(R.id.tv_total_attempts)

        val btnBack: ImageButton = findViewById(R.id.btn_back)
        btnBack.setOnClickListener { finish() }

        recyclerView = findViewById(R.id.stats_recycler)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = StatsAdapter()

        updateTotals()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }

    private fun updateTotals() {
        var totalStars = 0
        var completedCount = 0
        var totalAttempts = 0
        for (level in 1..12) {
            totalStars += prefsManager.getStars(level)
            totalAttempts += prefsManager.getAttempts(level)
            if (prefsManager.isLevelCompleted(level)) completedCount++
        }
        tvTotalStars.text = totalStars.toString()
        tvCompletedCount.text = completedCount.toString()
        tvTotalAttempts.text = totalAttempts.toString()
    }

    inner class StatsAdapter : RecyclerView.Adapter<StatsAdapter.StatsViewHolder>() {

        private val totalLevels = 12

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatsViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_statistics, parent, false)
            return StatsViewHolder(view)
        }

        override fun onBindViewHolder(holder: StatsViewHolder, position: Int) {
            val level = position + 1
            val isCompleted = prefsManager.isLevelCompleted(level)
            val bestTime = prefsManager.getBestTime(level)
            val bestMoves = prefsManager.getBestMoves(level)
            val attempts = prefsManager.getAttempts(level)
            val stars = prefsManager.getStars(level)

            val gridSize = when {
                level <= 4 -> "3x3"
                level <= 8 -> "4x4"
                else -> "5x5"
            }

            holder.tvLevelNumber.text = "Level $level ($gridSize)"

            if (isCompleted) {
                holder.tvStatus.text = getString(R.string.completed)
                holder.tvStatus.setTextColor(0xFF4CAF50.toInt())
            } else {
                holder.tvStatus.text = getString(R.string.not_completed)
                holder.tvStatus.setTextColor(0xFF9E9E9E.toInt())
            }

            holder.tvBestTime.text = "${getString(R.string.best_time)}: ${formatTime(bestTime)}"
            holder.tvBestMoves.text = "${getString(R.string.best_moves)}: ${if (bestMoves > 0) bestMoves else "-"}"
            holder.tvAttempts.text = "${getString(R.string.attempts)}: $attempts"

            holder.star1.setImageResource(if (stars >= 1) R.drawable.ic_star_filled else R.drawable.ic_star_empty)
            holder.star2.setImageResource(if (stars >= 2) R.drawable.ic_star_filled else R.drawable.ic_star_empty)
            holder.star3.setImageResource(if (stars >= 3) R.drawable.ic_star_filled else R.drawable.ic_star_empty)
        }

        override fun getItemCount(): Int = totalLevels

        private fun formatTime(millis: Long): String {
            if (millis == 0L) return "-"
            val seconds = (millis / 1000) % 60
            val minutes = (millis / 1000) / 60
            return String.format("%02d:%02d", minutes, seconds)
        }

        inner class StatsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvLevelNumber: TextView = itemView.findViewById(R.id.tv_level_number)
            val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
            val tvBestTime: TextView = itemView.findViewById(R.id.tv_best_time)
            val tvBestMoves: TextView = itemView.findViewById(R.id.tv_best_moves)
            val tvAttempts: TextView = itemView.findViewById(R.id.tv_attempts)
            val star1: ImageView = itemView.findViewById(R.id.star1)
            val star2: ImageView = itemView.findViewById(R.id.star2)
            val star3: ImageView = itemView.findViewById(R.id.star3)
        }
    }
}
