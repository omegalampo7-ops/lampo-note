package com.example.monetization

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppStrings
import com.example.ui.LocalAppLanguage
import com.example.ui.theme.LocalAppTheme

/**
 * Opt-in Rewarded Ad unlock dialog for AI features.
 * Clearly explains the 2-ad requirement, daily quota cost protection,
 * and allows users to decline gracefully without disturbing their writing.
 */
@Composable
fun AiUnlockDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val monetizationState by MonetizationManager.state.collectAsState()
    val activity = context as? Activity

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.cardColor,
        titleContentColor = appTheme.textPrimaryColor,
        textContentColor = appTheme.textPrimaryColor,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(appTheme.accentColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = appTheme.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = AppStrings.unlockAiFor24h(currentLang),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = appTheme.textPrimaryColor
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = AppStrings.aiAccessExplanation(currentLang, monetizationState.aiDailyLimit),
                    fontSize = 12.5.sp,
                    color = appTheme.textMutedColor,
                    lineHeight = 17.sp
                )

                // Cost protection badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = appTheme.backgroundColor.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, appTheme.primaryColor.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Daily limit: ${monetizationState.aiDailyLimit} requests (protects server costs)",
                            fontSize = 11.sp,
                            color = appTheme.textPrimaryColor.copy(alpha = 0.8f)
                        )
                    }
                }

                // 2-Ad Progress Step Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..monetizationState.aiAdsRequired).forEach { stepIndex ->
                        val isDone = monetizationState.aiAdsCompleted >= stepIndex
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDone) appTheme.accentColor.copy(alpha = 0.15f) else appTheme.backgroundColor.copy(alpha = 0.4f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isDone) appTheme.accentColor else appTheme.textMutedColor.copy(alpha = 0.25f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.Check else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isDone) appTheme.accentColor else appTheme.textMutedColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Ad $stepIndex ${if (isDone) "✓" else ""}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDone) appTheme.accentColor else appTheme.textMutedColor
                                )
                            }
                        }
                    }
                }

                Text(
                    text = AppStrings.aiAdProgress(currentLang, monetizationState.aiAdsCompleted, monetizationState.aiAdsRequired),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = appTheme.textPrimaryColor
                )
            }
        },
        confirmButton = {
            val nextStep = monetizationState.aiAdsCompleted + 1
            Button(
                onClick = {
                    if (activity == null) {
                        Toast.makeText(context, "Cannot display ad in current context", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    MonetizationManager.showRewardedAd(
                        activity = activity,
                        onRewardEarned = {
                            MonetizationManager.recordAiRewardedAdStep(
                                onAiFullyUnlocked = {
                                    Toast.makeText(context, AppStrings.aiUnlockedToast(currentLang), Toast.LENGTH_LONG).show()
                                    onUnlocked()
                                },
                                onStepCompleted = { completed, required ->
                                    Toast.makeText(context, "$completed of $required ads completed! Watch 1 more to unlock AI.", Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        onDismissedWithoutReward = {
                            Toast.makeText(context, "Ad was not finished. Watch full video to earn reward.", Toast.LENGTH_SHORT).show()
                        },
                        onAdFailedToShow = {
                            Toast.makeText(context, AppStrings.adUnavailableToast(currentLang), Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_confirm_watch_ai_ad")
            ) {
                Text(
                    text = AppStrings.watchAiAdBtn(currentLang, nextStep, monetizationState.aiAdsRequired),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_dismiss_ai_unlock_dialog")
            ) {
                Text(
                    text = AppStrings.maybeLater(currentLang),
                    fontSize = 12.sp,
                    color = appTheme.textMutedColor
                )
            }
        }
    )
}
