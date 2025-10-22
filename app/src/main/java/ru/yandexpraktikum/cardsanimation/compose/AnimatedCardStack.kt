package ru.yandexpraktikum.cardsanimation.compose

import android.util.Log
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import ru.yandexpraktikum.cardsanimation.model.CardData

private const val minDragDistance = 60f

data class CardSwapAnimationState(
    val isAnimating: Boolean = false,
    val animationStep: Int = 0
)

/**
 * Метод для вычисления поворота карты в конкретной позиции
 */
fun calculateCardRotation(
    cardIndex: Int, cardCount: Int, isRotated: Boolean
): Float {
    if (cardCount <= 1) return 0f

    return if (isRotated) {
        val angleStep = 180f / (cardCount - 1)
        90f - (cardIndex * angleStep)
    } else {
        val angleStep = 45f / (cardCount - 1)
        22.5f - (cardIndex * angleStep)
    }
}

fun calculateFinalRotation(cardIndex: Int, cardCount: Int, isRotated: Boolean): Float {
    Log.d("gesture_","finalRotation")
    return if (isRotated) {
        val angleStep = if (cardCount > 1) 180f / (cardCount - 1) else 0f
        90f - (cardIndex * angleStep)
    } else {
        val angleStep = if (cardCount > 1) 45f / (cardCount - 1) else 0f
        22.5f - (cardIndex * angleStep)
    }
}

fun handleVerticalDrag(verticalDragOffset: Float, changeRotation: (Boolean) -> Unit) {
    Log.d("gesture_ODE", "")
    if (verticalDragOffset < -minDragDistance) changeRotation(true)
    if (verticalDragOffset > minDragDistance) changeRotation(false)
}

fun handleHorizontalDrag(
    horizontalDragOffset: Float,
    onCardsReorder: () -> Unit
) {
    if (horizontalDragOffset < -minDragDistance || horizontalDragOffset > minDragDistance) {
        onCardsReorder.invoke()
    }
}

// Простая функция перестановки карт
fun reorderCards(cards: List<CardData>): List<CardData> {
    Log.d("gesture_Com ", "reorder")
    return cards.drop(1) + cards.first()
}

@Composable
fun AnimatedCardStack(cards: List<CardData>) {
    val cardCount = cards.size
    var currentCards by remember { mutableStateOf(cards) }
    var isRotated by remember { mutableStateOf(false) }
    var verticalDragOffset by remember { mutableFloatStateOf(0f) }
    var horizonalDragOffset by remember { mutableFloatStateOf(0f) }
    var animationState by remember { mutableStateOf(CardSwapAnimationState()) }

//    var firstCardIndex by remember { mutableStateOf(0) }
    Box(
        modifier = Modifier.pointerInput(Unit) {// на один проход
            detectDragGestures(onDragEnd = {
                val isVertical: Boolean = kotlin.math.abs(verticalDragOffset) > kotlin.math.abs(
                    horizonalDragOffset
                )
                if (isVertical) handleVerticalDrag(
                    verticalDragOffset,
                    changeRotation = { newValue ->
                        isRotated = newValue
                    })
                else {
                    handleHorizontalDrag(
                        horizonalDragOffset,
                        onCardsReorder = {
                            Log.d("gesture_Box", "onCardsReorder")
                            animationState =
                                animationState.copy(animationStep = 1, isAnimating = true)
                        }
                    )
                }
                verticalDragOffset = 0f
                horizonalDragOffset = 0f
            }, onDrag = { _, offset ->
                verticalDragOffset += offset.y
                horizonalDragOffset += offset.x
//                Log.d("gesture_OD_offset ", offset.toString())
            })
        },
        contentAlignment = Alignment.Center,
    ) {

        Log.d("gesture_Box", "recomposition")
        currentCards.forEachIndexed { i, cardData ->
            key(cardData.imageResId) {
                val targetRotation = calculateCardRotation(i, cardCount, isRotated)
                val finalRotation = calculateFinalRotation(i, cardCount, isRotated)

                AnimatedCard(
                    cardIndex = i,
                    cardData = cardData,
                    targetRotation = targetRotation,
                    finalRotation = finalRotation,
                    isAnimating = animationState.isAnimating,
                    animationStep = animationState.animationStep,
                    onAnimationStepComplete = { stepDone ->
                        when (stepDone) {
                            1 -> animationState = animationState.copy(animationStep = 2)
                            2 ->{
                                animationState = animationState.copy(animationStep = 3)
                                currentCards = reorderCards(currentCards).toMutableList()
                            }
                            3 -> {

                                animationState = CardSwapAnimationState(animationStep = 0, isAnimating = false)
                            }

//                            else -> animationState = CardSwapAnimationState(animationStep = 0, isAnimating = true)
                        }
                    },
                    onAnimationComplete = {
                        CardSwapAnimationState(animationStep = 0, isAnimating = false)
                    }
                )
            }
        }
    }
}
