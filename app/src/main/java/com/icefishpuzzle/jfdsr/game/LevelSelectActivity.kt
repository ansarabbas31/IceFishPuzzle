package com.icefishpuzzle.jfdsr.game

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.icefishpuzzle.jfdsr.R
import com.icefishpuzzle.jfdsr.util.PrefsManager

class LevelSelectActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var prefsManager: PrefsManager
    private lateinit var tvTotalStars: TextView
    private lateinit var tvCompletedCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_select)

        prefsManager = PrefsManager(this)

        tvTotalStars = findViewById(R.id.tv_total_stars)
        tvCompletedCount = findViewById(R.id.tv_completed_count)

        val btnBack: ImageButton = findViewById(R.id.btn_back)
        btnBack.setOnClickListener { finish() }

        recyclerView = findViewById(R.id.levels_recycler)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = LevelAdapter()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        updateTotals()
        recyclerView.adapter?.notifyDataSetChanged()
    }

    private fun updateTotals() {
        var totalStars = 0
        var completedCount = 0
        for (level in 1..12) {
            totalStars += prefsManager.getStars(level)
            if (prefsManager.isLevelCompleted(level)) completedCount++
        }
        tvTotalStars.text = "$totalStars/36"
        tvCompletedCount.text = "$completedCount/12"
    }

    inner class LevelAdapter : RecyclerView.Adapter<LevelAdapter.LevelViewHolder>() {

        private val totalLevels = 12

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LevelViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_level, parent, false)
            return LevelViewHolder(view)
        }

        override fun onBindViewHolder(holder: LevelViewHolder, position: Int) {
            val level = position + 1
            val isUnlocked = level <= prefsManager.maxUnlockedLevel
            val stars = prefsManager.getStars(level)

            holder.levelNumber.text = level.toString()

            val difficultyText = when {
                level <= 4 -> "3x3"
                level <= 8 -> "4x4"
                else -> "5x5"
            }
            holder.levelDifficulty.text = difficultyText

            if (isUnlocked) {
                holder.itemView.alpha = 1f
                holder.lockIcon.visibility = View.GONE
                holder.levelDifficulty.visibility = View.VISIBLE

                holder.star1.setImageResource(if (stars >= 1) R.drawable.ic_star_filled else R.drawable.ic_star_empty)
                holder.star2.setImageResource(if (stars >= 2) R.drawable.ic_star_filled else R.drawable.ic_star_empty)
                holder.star3.setImageResource(if (stars >= 3) R.drawable.ic_star_filled else R.drawable.ic_star_empty)

                holder.star1.visibility = View.VISIBLE
                holder.star2.visibility = View.VISIBLE
                holder.star3.visibility = View.VISIBLE

                holder.itemView.setOnClickListener {
                    val intent = Intent(this@LevelSelectActivity, GameActivity::class.java)
                    intent.putExtra("level", level)
                    startActivity(intent)
                }
            } else {
                holder.itemView.alpha = 0.5f
                holder.lockIcon.visibility = View.VISIBLE
                holder.levelDifficulty.visibility = View.GONE
                holder.star1.visibility = View.INVISIBLE
                holder.star2.visibility = View.INVISIBLE
                holder.star3.visibility = View.INVISIBLE
                holder.itemView.setOnClickListener(null)
            }
        }

        override fun getItemCount(): Int = totalLevels

        inner class LevelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val levelNumber: TextView = itemView.findViewById(R.id.level_number)
            val levelDifficulty: TextView = itemView.findViewById(R.id.level_difficulty)
            val lockIcon: ImageView = itemView.findViewById(R.id.lock_icon)
            val star1: ImageView = itemView.findViewById(R.id.star1)
            val star2: ImageView = itemView.findViewById(R.id.star2)
            val star3: ImageView = itemView.findViewById(R.id.star3)
        }
    }
}
