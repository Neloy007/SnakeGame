package com.example.snakegame

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var snakeView: SnakeView
    private lateinit var scoreText: TextView
    private lateinit var restartButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        scoreText = findViewById(R.id.scoreText)
        restartButton = findViewById(R.id.restartButton)
        val gameContainer = findViewById<FrameLayout>(R.id.game_container)

        snakeView = SnakeView(this) { score, gameOver ->
            scoreText.text = "Score: $score"
            restartButton.visibility = if (gameOver) View.VISIBLE else View.GONE
        }

        gameContainer.addView(snakeView)

        restartButton.setOnClickListener {
            restartButton.visibility = View.GONE
            snakeView.restartGame()
        }
    }
}
