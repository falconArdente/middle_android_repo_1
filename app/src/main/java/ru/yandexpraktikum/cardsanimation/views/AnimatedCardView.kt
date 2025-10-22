package ru.yandexpraktikum.cardsanimation.views

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.cardview.widget.CardView
import ru.yandexpraktikum.cardsanimation.R
import ru.yandexpraktikum.cardsanimation.model.CardData

class AnimatedCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    val cardView: CardView
    private val cardImageView: ImageView
    private var rotationObjectAnimator: ObjectAnimator? = null
    private var rotationAngle = 0f

    init {
        LayoutInflater.from(context).inflate(R.layout.card_view, this, true)

        cardView = this.getChildAt(0) as CardView
        cardImageView = findViewById(R.id.cardImage)

        pivotX = width / 2f
        pivotY = height.toFloat()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        pivotX = w / 2f
        pivotY = h.toFloat()
    }

    fun setCardData(cardData: CardData) {
        cardImageView.setImageResource(cardData.imageResId)
    }

    fun setStackPosition(index: Int) {
        cardView.cardElevation = (4 + index * 1).toFloat() * resources.displayMetrics.density
    }

    // Методы для анимации
    /**
     * Под раскрытие/сворачивание веера колоды
     */
    fun animateToRotation(targetRotation: Float, duration: Long = 300) {
        rotationObjectAnimator?.cancel()
        rotationObjectAnimator = ObjectAnimator.ofFloat(
            this, "rotation", rotation, targetRotation
        ).apply {
            this.duration = duration
            addUpdateListener { rotationAngle = rotation }
            start()
        }
    }

    /**
     * 1 шаг анимации замены карты
     */
    fun moveCardRight(onComplete: (() -> Unit)? = null) {
        val moveDistance = 50f * resources.displayMetrics.density
        val currentRotationRad = Math.toRadians(rotation.toDouble())

        val deltaX = moveDistance * Math.cos(currentRotationRad).toFloat()
        val deltaY = moveDistance * Math.sin(currentRotationRad).toFloat()

        val currentX = this.x
        val currentY = this.y

        val animatorX = ObjectAnimator.ofFloat(this, "x", currentX, currentX + deltaX)
        val animatorY = ObjectAnimator.ofFloat(this, "y", currentY, currentY + deltaY)

        val animatorSet = AnimatorSet().apply {
            playTogether(animatorX, animatorY)
            duration = 300
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onComplete?.invoke()
                }
            })
        }

        animatorSet.start()
    }

    /**
     * 2 шаг анимации замены карты
     */
    fun moveCardToTop(onComplete: (() -> Unit)? = null) {
        val parent = parent as? FrameLayout ?: return
        val width = 100f * resources.displayMetrics.density
        val height = 160f * resources.displayMetrics.density
        val horizontalCenter = parent.width / 2f - width / 2f
        val verticalCenter = parent.height / 2f - height / 2f

        val horizontalAnimator = ObjectAnimator.ofFloat(this, "x", x, horizontalCenter)
        val verticalAnimator = ObjectAnimator.ofFloat(this, "y", y, verticalCenter)

        val animatorSet = AnimatorSet().apply {
            playTogether(horizontalAnimator, verticalAnimator)
            duration = 300
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onComplete?.invoke()
                }
            })
        }

        animatorSet.start()
    }

    /**
     * 3 шаг анимации замены карты
     */
    fun adjustToFinalPosition(
        finalRotation: Float,
        finalZOrder: Int,
        onComplete: (() -> Unit)? = null
    ) {
        ObjectAnimator.ofFloat(this, "rotation", rotation, finalRotation).apply {
            duration = 800
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    setStackPosition(finalZOrder)
                    onComplete?.invoke()
                }
            })
            start()
        }
    }
}