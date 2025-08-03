package com.example.snakegame

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class SnakeView(context: Context, val updateUI: (score: Int, gameOver: Boolean) -> Unit) : View(context) {

    private val snake = mutableListOf(Point(5, 5))
    private var direction = Direction.RIGHT
    private var food = Point(10, 10)
    private var cellSize = 60
    private var numCellsX = 0
    private var numCellsY = 0
    private var score = 0
    private var gameOver = false
    private var lastX = 0f
    private var lastY = 0f

    private val snakePaint = Paint().apply { color = Color.GREEN }
    private val foodPaint = Paint().apply { color = Color.RED }
    private val backgroundPaint = Paint().apply { color = Color.BLACK }

    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop: Runnable = object : Runnable {
        override fun run() {
            if (!gameOver) {
                updateGame()
                invalidate()
                handler.postDelayed(this, 300)
            }
        }
    }

    init {
        handler.post(gameLoop)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        numCellsX = width / cellSize
        numCellsY = height / cellSize
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        for (point in snake) {
            canvas.drawRect(
                (point.x * cellSize).toFloat(),
                (point.y * cellSize).toFloat(),
                ((point.x + 1) * cellSize).toFloat(),
                ((point.y + 1) * cellSize).toFloat(),
                snakePaint
            )
        }

        canvas.drawRect(
            (food.x * cellSize).toFloat(),
            (food.y * cellSize).toFloat(),
            ((food.x + 1) * cellSize).toFloat(),
            ((food.y + 1) * cellSize).toFloat(),
            foodPaint
        )
    }

    private fun updateGame() {
        val head = snake.first()
        val newHead = Point(head.x, head.y)

        when (direction) {
            Direction.UP -> newHead.y--
            Direction.DOWN -> newHead.y++
            Direction.LEFT -> newHead.x--
            Direction.RIGHT -> newHead.x++
        }

        if (newHead.x !in 0 until numCellsX ||
            newHead.y !in 0 until numCellsY ||
            snake.contains(newHead)
        ) {
            gameOver = true
            updateUI(score, true)
            return
        }

        snake.add(0, newHead)

        if (newHead == food) {
            score++
            spawnFood()
        } else {
            snake.removeAt(snake.size - 1)
        }

        updateUI(score, false)
    }

    private fun spawnFood() {
        do {
            food = Point(Random.nextInt(numCellsX), Random.nextInt(numCellsY))
        } while (snake.contains(food))
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
            }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - lastX
                val dy = event.y - lastY

                if (Math.abs(dx) > Math.abs(dy)) {
                    if (dx > 0 && direction != Direction.LEFT) direction = Direction.RIGHT
                    else if (dx < 0 && direction != Direction.RIGHT) direction = Direction.LEFT
                } else {
                    if (dy > 0 && direction != Direction.UP) direction = Direction.DOWN
                    else if (dy < 0 && direction != Direction.DOWN) direction = Direction.UP
                }
            }
        }
        return true
    }

    fun restartGame() {
        snake.clear()
        snake.add(Point(5, 5))
        direction = Direction.RIGHT
        spawnFood()
        score = 0
        gameOver = false
        handler.post(gameLoop)
        invalidate()
    }
}
