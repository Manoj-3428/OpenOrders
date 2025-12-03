package com.example.openorders.presentation.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.res.painterResource
import com.example.openorders.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.openorders.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SuccessAnimationScreen(
    onComplete: () -> Unit
) {
    var animationPhase by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        delay(200)
        animationPhase = 1 // Show check mark
        delay(1000)
        animationPhase = 2 // Show sending to sellers
        delay(2500)
        animationPhase = 3 // Complete
        delay(1000)
        onComplete()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Blue60, LightBlue60, Cyan60)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            // Success Check Animation (Paytm Style)
            AnimatedCheckMark(visible = animationPhase >= 1)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Success Text
            AnimatedVisibility(
                visible = animationPhase >= 1,
                enter = fadeIn() + slideInVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Request Sent Successfully!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextOnBlue,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Your RFQ is being sent to sellers",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextOnBlue.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Sending to Sellers Animation
            AnimatedVisibility(
                visible = animationPhase >= 2,
                enter = fadeIn() + expandVertically()
            ) {
                SendingToSellersAnimation()
            }
        }
    }
}

@Composable
fun AnimatedCheckMark(visible: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    val rotation by animateFloatAsState(
        targetValue = if (visible) 360f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "rotation"
    )
    
    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(scale)
            .background(
                color = Green60,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Success",
            modifier = Modifier.size(80.dp),
            tint = TextOnBlue
        )
    }
}

@Composable
fun SendingToSellersAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "sellers")
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Broadcasting to sellers in your area...",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextOnBlue,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Animated Seller Icons
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(5) { index ->
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, delayMillis = index * 200),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "alpha$index"
                )
                
                val scale by infiniteTransition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 1.2f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, delayMillis = index * 200),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale$index"
                )
                
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(48.dp)
                        .scale(scale)
                        .alpha(alpha)
                        .background(
                            color = TextOnBlue.copy(alpha = 0.3f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_store),
                        contentDescription = "Seller",
                        tint = TextOnBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Loading indicator
        CircularProgressIndicator(
            modifier = Modifier.size(40.dp),
            color = TextOnBlue,
            strokeWidth = 4.dp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Stats
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            StatItem("15+", "Sellers")
            StatItem("3", "Districts")
            StatItem("24h", "Response Time")
        }
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextOnBlue
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextOnBlue.copy(alpha = 0.8f)
        )
    }
}


