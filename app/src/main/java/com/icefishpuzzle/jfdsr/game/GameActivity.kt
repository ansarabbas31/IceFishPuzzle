package com.icefishpuzzle.jfdsr.game

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.icefishpuzzle.jfdsr.R
import com.icefishpuzzle.jfdsr.util.PrefsManager

class GameActivity : AppCompatActivity() {

    private lateinit var prefsManager: PrefsManager
    private lateinit var gridLayout: GridLayout
    private lateinit var tvLevel: TextView
    private lateinit var tvMoves: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvGridSize: TextView
    private lateinit var btnReset: Button
    private lateinit var btnBack: ImageButton

    private var currentLevel = 1
    private var gridSize = 3
    private var moves = 0
    private var startTime = 0L
    private var elapsedTime = 0L
    private var isRunning = false

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var tiles: Array<IntArray>
    private var emptyRow = 0
    private var emptyCol = 0

    private val tileImages = intArrayOf(
        R.drawable.tile_fish1, R.drawable.tile_ice1,
        R.drawable.tile_fish2, R.drawable.tile_ice2,
        R.drawable.tile_fish3, R.drawable.tile_ice3,
        R.drawable.tile_fish4, R.drawable.tile_ice4,
        R.drawable.tile_fish5, R.drawable.tile_ice5,
        R.drawable.tile_fish6, R.drawable.tile_ice6,
        R.drawable.tile_fish7, R.drawable.tile_ice7,
        R.drawable.tile_fish8, R.drawable.tile_ice8
    )

    private val tileBgColors = intArrayOf(
        0xFF1A237E.toInt(), 0xFF0D47A1.toInt(),
        0xFF1B5E20.toInt(), 0xFF01579B.toInt(),
        0xFF4A148C.toInt(), 0xFF006064.toInt(),
        0xFFE65100.toInt(), 0xFF263238.toInt(),
        0xFFB71C1C.toInt(), 0xFF004D40.toInt(),
        0xFF0D47A1.toInt(), 0xFF1A237E.toInt(),
        0xFF004D40.toInt(), 0xFF01579B.toInt(),
        0xFF880E4F.toInt(), 0xFF311B92.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        prefsManager = PrefsManager(this)
        currentLevel = intent.getIntExtra("level", 1)

        gridSize = when {
            currentLevel <= 4 -> 3
            currentLevel <= 8 -> 4
            else -> 5
        }

        gridLayout = findViewById(R.id.puzzle_grid)
        tvLevel = findViewById(R.id.tv_level)
        tvMoves = findViewById(R.id.tv_moves)
        tvTime = findViewById(R.id.tv_time)
        tvGridSize = findViewById(R.id.tv_grid_size)
        btnReset = findViewById(R.id.btn_reset)
        btnBack = findViewById(R.id.btn_back)

        tvLevel.text = "Level $currentLevel"
        tvGridSize.text = "${gridSize}x${gridSize}"

        btnReset.setOnClickListener {
            initGame()
        }

        btnBack.setOnClickListener {
            showExitDialog()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitDialog()
            }
        })

        prefsManager.incrementAttempts(currentLevel)
        initGame()
    }

    private fun initGame() {
        moves = 0
        elapsedTime = 0L
        isRunning = false
        updateMovesDisplay()
        updateTimeDisplay()

        tiles = Array(gridSize) { row ->
            IntArray(gridSize) { col ->
                row * gridSize + col + 1
            }
        }

        emptyRow = gridSize - 1
        emptyCol = gridSize - 1
        tiles[emptyRow][emptyCol] = 0

        shuffleTiles()
        createGridUI()

        startTime = System.currentTimeMillis()
        isRunning = true
        startTimer()
    }

    private fun shuffleTiles() {
        val shuffleMoves = gridSize * gridSize * 25
        val directions = arrayOf(
            intArrayOf(-1, 0), intArrayOf(1, 0),
            intArrayOf(0, -1), intArrayOf(0, 1)
        )

        repeat(shuffleMoves) {
            val validMoves = mutableListOf<IntArray>()
            for (dir in directions) {
                val newRow = emptyRow + dir[0]
                val newCol = emptyCol + dir[1]
                if (newRow in 0 until gridSize && newCol in 0 until gridSize) {
                    validMoves.add(intArrayOf(newRow, newCol))
                }
            }
            if (validMoves.isNotEmpty()) {
                val move = validMoves.random()
                swapTiles(move[0], move[1])
            }
        }
    }

    private fun swapTiles(row: Int, col: Int) {
        tiles[emptyRow][emptyCol] = tiles[row][col]
        tiles[row][col] = 0
        emptyRow = row
        emptyCol = col
    }

    private fun createGridUI() {
        gridLayout.removeAllViews()
        gridLayout.columnCount = gridSize
        gridLayout.rowCount = gridSize

        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val maxGridWidth = (screenWidth * 0.88).toInt()
        val margin = (2 * displayMetrics.density).toInt()
        val tileSize = (maxGridWidth / gridSize) - (margin * 2)

        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                val tileValue = tiles[row][col]

                val container = FrameLayout(this)
                val params = GridLayout.LayoutParams()
                params.width = tileSize
                params.height = tileSize
                params.setMargins(margin, margin, margin, margin)
                params.rowSpec = GridLayout.spec(row)
                params.columnSpec = GridLayout.spec(col)
                container.layoutParams = params

                if (tileValue == 0) {
                    container.visibility = View.INVISIBLE
                } else {
                    val imageIndex = (tileValue - 1) % tileImages.size
                    val bgColorIndex = (tileValue - 1) % tileBgColors.size

                    val bgDrawable = GradientDrawable()
                    bgDrawable.setColor(tileBgColors[bgColorIndex])
                    bgDrawable.cornerRadius = 8f * displayMetrics.density
                    container.background = bgDrawable
                    container.elevation = 4f * displayMetrics.density

                    val imageView = ImageView(this)
                    val imgParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    val imgPadding = (tileSize * 0.1).toInt()
                    imageView.layoutParams = imgParams
                    imageView.setPadding(imgPadding, imgPadding, imgPadding, imgPadding)
                    imageView.setImageResource(tileImages[imageIndex])
                    imageView.scaleType = ImageView.ScaleType.FIT_CENTER
                    container.addView(imageView)

                    val numberBadge = TextView(this)
                    val badgeSize = (tileSize * 0.3).toInt()
                    val badgeParams = FrameLayout.LayoutParams(badgeSize, badgeSize)
                    badgeParams.gravity = Gravity.END or Gravity.BOTTOM
                    val badgeMargin = (2 * displayMetrics.density).toInt()
                    badgeParams.setMargins(0, 0, badgeMargin, badgeMargin)
                    numberBadge.layoutParams = badgeParams
                    numberBadge.gravity = Gravity.CENTER
                    numberBadge.text = tileValue.toString()
                    numberBadge.setTextColor(Color.WHITE)
                    numberBadge.setTypeface(null, Typeface.BOLD)
                    numberBadge.textSize = when (gridSize) {
                        3 -> 14f
                        4 -> 11f
                        else -> 9f
                    }

                    val badgeBg = GradientDrawable()
                    badgeBg.setColor(0xAA000000.toInt())
                    badgeBg.cornerRadius = badgeSize / 2f
                    numberBadge.background = badgeBg
                    container.addView(numberBadge)
                }

                val tileRow = row
                val tileCol = col
                container.setOnClickListener {
                    onTileClick(tileRow, tileCol)
                }

                gridLayout.addView(container)
            }
        }
    }

    private fun onTileClick(row: Int, col: Int) {
        if (!isRunning) return

        val rowDiff = kotlin.math.abs(row - emptyRow)
        val colDiff = kotlin.math.abs(col - emptyCol)

        if ((rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1)) {
            swapTiles(row, col)
            moves++
            updateMovesDisplay()
            createGridUI()

            if (checkWin()) {
                isRunning = false
                onGameWin()
            }
        }
    }

    private fun checkWin(): Boolean {
        var expected = 1
        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                if (row == gridSize - 1 && col == gridSize - 1) {
                    if (tiles[row][col] != 0) return false
                } else {
                    if (tiles[row][col] != expected) return false
                    expected++
                }
            }
        }
        return true
    }

    private fun onGameWin() {
        val timeTaken = elapsedTime
        val stars = calculateStars(timeTaken, moves)

        prefsManager.updateLevelStats(currentLevel, timeTaken, moves, stars)

        showWinDialog(stars, timeTaken, moves)
    }

    private fun calculateStars(time: Long, moves: Int): Int {
        val baseTime = gridSize * gridSize * 2500L
        val baseMoves = gridSize * gridSize * 2

        return when {
            time < baseTime && moves < baseMoves -> 3
            time < baseTime * 2 && moves < baseMoves * 2 -> 2
            else -> 1
        }
    }

    private fun showWinDialog(stars: Int, time: Long, moves: Int) {
        val timeStr = formatTime(time)
        val starsStr = when (stars) {
            3 -> "★★★"
            2 -> "★★☆"
            else -> "★☆☆"
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.level_complete))
            .setMessage("$starsStr\n\nTime: $timeStr\nMoves: $moves")
            .setPositiveButton(getString(R.string.next_level)) { _, _ ->
                if (currentLevel < 12) {
                    currentLevel++
                    gridSize = when {
                        currentLevel <= 4 -> 3
                        currentLevel <= 8 -> 4
                        else -> 5
                    }
                    tvLevel.text = "Level $currentLevel"
                    tvGridSize.text = "${gridSize}x${gridSize}"
                    prefsManager.incrementAttempts(currentLevel)
                    initGame()
                } else {
                    finish()
                }
            }
            .setNegativeButton(getString(R.string.level_select)) { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showExitDialog() {
        if (!isRunning && moves == 0) {
            finish()
            return
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.exit_level))
            .setMessage(getString(R.string.progress_lost))
            .setPositiveButton(getString(R.string.exit)) { _, _ ->
                finish()
            }
            .setNegativeButton(getString(R.string.continue_game), null)
            .show()
    }

    private fun startTimer() {
        handler.post(object : Runnable {
            override fun run() {
                if (isRunning) {
                    elapsedTime = System.currentTimeMillis() - startTime
                    updateTimeDisplay()
                    handler.postDelayed(this, 100)
                }
            }
        })
    }

    private fun updateMovesDisplay() {
        tvMoves.text = moves.toString()
    }

    private fun updateTimeDisplay() {
        tvTime.text = formatTime(elapsedTime)
    }

    private fun formatTime(millis: Long): String {
        val seconds = (millis / 1000) % 60
        val minutes = (millis / 1000) / 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }
}
