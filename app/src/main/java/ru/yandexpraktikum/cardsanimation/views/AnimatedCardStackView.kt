package ru.yandexpraktikum.cardsanimation.views

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.GestureDetector
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.MotionEvent
import android.widget.FrameLayout
import ru.yandexpraktikum.cardsanimation.model.CardData

private const val minDragDistance = 60f

class AnimatedCardStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private var isAnimating = false
    private var animationStep = 0
    private var cardDataList: List<CardData> = emptyList()
    private val cards = mutableListOf<AnimatedCardView>()
    private var verticalDragOffset: Float = 0f
    private var horizontalDragOffset: Float = 0f
    private var isRotated = false
        set(newValue) {
            field = newValue
            updateCardPositions()
        }
    private val simpleGestureDetector =
        GestureDetector(context, object : SimpleOnGestureListener() {
            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                verticalDragOffset = 0f
                horizontalDragOffset = 0f
                return true
            }

            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                verticalDragOffset += distanceY
                horizontalDragOffset += -distanceX
                val isVertical: Boolean = kotlin.math.abs(verticalDragOffset) > kotlin.math.abs(
                    horizontalDragOffset
                )
                if (isVertical) handleVerticalEnd(
                    verticalDragOffset
                )
                else {
                    handleHorizontalEnd(
                        horizontalDragOffset
                    )
                }
                Log.d("gesture_V_Scroll", "x $distanceX y $distanceY")
                return true
            }
        }
        )

    override fun onTouchEvent(event: MotionEvent): Boolean {
        simpleGestureDetector.onTouchEvent(event)
        return true
    }

    fun setCards(newCardDataList: List<CardData>) {
        cardDataList = newCardDataList
        setupCards()
    }

    private fun setupCards() {
        clearCards()
        cardDataList.forEachIndexed { index, cardData ->
            val cardView = AnimatedCardView(context).apply {
                setCardData(cardData)
                setStackPosition(index)
            }
            cards.add(cardView)
            addView(cardView)
        }
        // Возврат в исходное положение
        isRotated = false
        updateCardPositions()
    }

    private fun clearCards() {
        cards.clear()
        removeAllViews()
    }

    private fun updateCardPositions() {
        val cardCount = cards.size

        cards.forEachIndexed { index, cardView ->
            // Расчёт расположения карт в исходной позиции
            val baseRotation = if (cardCount > 1) {
                val angleStep = 45f / (cardCount - 1)
                22.5f - (index * angleStep)
            } else {
                0f
            }

            // Расчёт финальной позиции (для эффекта раскрытой колоды карт)
            val targetRotation = if (isRotated) {
                val angleStep = if (cardCount > 1) 180f / (cardCount - 1) else 0f
                90f - (index * angleStep)
            } else {
                baseRotation
            }

            val cardWidth = 100f * resources.displayMetrics.density
            val cardHeight = 160f * resources.displayMetrics.density
            val sharedX = width / 2f - cardWidth / 2f
            val sharedY = height / 2f - cardHeight / 2f

            cardView.x = sharedX
            cardView.y = sharedY

            cardView.pivotX = cardWidth / 2f
            cardView.pivotY = cardHeight

            cardView.animateToRotation(targetRotation)
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (changed) {
            updateCardPositions()
        }
    }

    /**
     * По конкретной карте
     */
    private fun startCardSwapAnimation(bottomCard: AnimatedCardView) {
        if (isAnimating) return
        isAnimating = true
        animationStep = 1
        // Сдвиг вправо
        bottomCard.moveCardRight {
            animationStep = 2
            moveCardToTop(bottomCard)
            bottomCard.moveCardToTop {
                isAnimating = false
                animationStep = 0
            }
        }
}

// Простая функция перестановки карт
fun reorderCards(cards: List<CardData>): List<CardData> {
    return cards.drop(1) + cards.first()
}

private fun moveCardToTop(bottomCard: AnimatedCardView) {
    bottomCard.bringToFront()
    val maxElevation = (4 + cards.size + 20).toFloat() * resources.displayMetrics.density
    bottomCard.cardView.cardElevation = maxElevation
}

fun handleHorizontalEnd(
    horizontalDragOffset: Float,
) {
    Log.d("gesture_H_", "Fling velx $horizontalDragOffset ")
    if (horizontalDragOffset < -minDragDistance || horizontalDragOffset > minDragDistance) {
        startCardSwapAnimation(cards.firstOrNull() ?: return)
    }
}

fun handleVerticalEnd(verticalDragOffset: Float) {
    Log.d("gesture_V_ODE", "Fling velY $verticalDragOffset ")
    if (verticalDragOffset < -minDragDistance) isRotated = false
    if (verticalDragOffset > minDragDistance) isRotated = true
}

}