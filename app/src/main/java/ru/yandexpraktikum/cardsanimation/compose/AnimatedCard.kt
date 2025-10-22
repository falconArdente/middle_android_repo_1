package ru.yandexpraktikum.cardsanimation.compose

import android.util.Log
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.cos
import kotlin.math.sin


@Composable
fun AnimatedCard(
    cardIndex: Int,
    cardData: CardData,
    targetRotation: Float,
    finalRotation: Float,
    animationStep: Int,
    isAnimating: Boolean,
    onAnimationStepComplete: ((Int) -> Unit)? = null,
    onAnimationComplete: (() -> Unit)? = null,
) {
    // для разворота/сворачивания карт
    val animatedRotation by animateFloatAsState(
        targetValue = when {
            animationStep == 3 -> finalRotation
            isAnimating -> targetRotation
            else -> targetRotation
        },
        animationSpec = tween(durationMillis = if (animationStep == 3) 300 else 800),
        finishedListener = {
            if (animationStep == 3 && isAnimating) onAnimationComplete?.invoke()
        },
        label = "rotation"
    )
// для вывода карты на первом этапе и выхода в центр на втором
    val animatedTranslationX by animateFloatAsState(
        targetValue = when {
            isAnimating && animationStep == 1 -> {
                val moveDistance = with(LocalDensity.current) { 50.dp.toPx() }
                val rotationRad = Math.toRadians(targetRotation.toDouble())
                moveDistance * cos(rotationRad).toFloat()
            }

            isAnimating && animationStep == 2 -> 0f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 300),
        finishedListener = {
            if (isAnimating && animationStep in 1..2 && cardIndex == 0) {
                onAnimationStepComplete?.invoke(animationStep)
            }
        },
        label = "translationX"
    )
    val animatedTranslationY by animateFloatAsState(
        targetValue = when {
            isAnimating && animationStep == 1 -> {
                val moveDistance = with(LocalDensity.current) { 50.dp.toPx() }
                val rotationRad = Math.toRadians(targetRotation.toDouble())
                moveDistance * sin(rotationRad).toFloat()
            }

            isAnimating && animationStep == 2 -> 0f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 300),
        label = "translationY"
    )

    val isElevated: Boolean = isAnimating && (animationStep == 2 && cardIndex == 0 ||animationStep == 3 && cardIndex == 3)

    Log.d("gesture_card_stage", animationStep.toString())
    Log.d("gesture_is_animating", isAnimating.toString())
    Card(
        modifier = Modifier
            .size(width = 100.dp, height = 160.dp)
            // TODO: [Задание 5] Добавьте анимацию карты при свайпе вправо или влево
            .graphicsLayer {
                rotationZ = animatedRotation
                transformOrigin = TransformOrigin(0.5f, 1.0f)
                // 0-index is bottom index
                translationX =
                    if (isAnimating && cardIndex == 0) animatedTranslationX else 0f
                translationY =
                    if (isAnimating && cardIndex == 0) animatedTranslationY else 0f
            }
            .let { modifier ->
                if (isElevated) {
                    Log.d("gesture_is_elvating", "is_elevating")
                    modifier.zIndex(1000f)
                } else modifier
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = (4 + cardIndex).dp
        )
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(cardData.imageResId),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    }
}