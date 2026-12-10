package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppGlobalConfig
import com.example.data.SubscriptionPlan
import com.example.data.UserProfile
import java.util.Calendar

@Composable
fun PlansDialog(
    userProfile: UserProfile?,
    globalConfig: AppGlobalConfig,
    onSelectPlan: (SubscriptionPlan) -> Unit,
    onOpenPolicy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val plans = globalConfig.plansList()
    val currentPlanId = if (userProfile?.isProActive() == true) userProfile.planId else "free"
    val remainingDays = userProfile?.remainingDays() ?: 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Shree Ji AI Plans",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (remainingDays > 0)
                                "Current: ${userProfile?.planDisplayName()} • $remainingDays day(s) left"
                            else
                                "Automatic Razorpay activation • Auto-expires back to Free",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Plans")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                plans.forEach { plan ->
                    val isCurrent = currentPlanId == plan.id
                    val isHighlight = plan.id == "pro_30"
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            width = if (isHighlight || isCurrent) 1.5.dp else 1.dp,
                            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (plan.days > 0) "${plan.days} Days Validity" else "Default Tier",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (plan.priceInr == 0) "₹0" else "₹${plan.priceInr}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "• ${plan.dailyImageLimit} AI Images per day",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (plan.adFree) "• 100% Ad-Free Experience" else "• Includes Banner & Interstitial Ads",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (plan.unlimitedChat) "• Unlimited Priority AI Chat" else "• Standard AI Chat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (plan.id == "free") {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (isCurrent) "Active Plan" else "Default Free Tier")
                                }
                            } else {
                                Button(
                                    onClick = { onSelectPlan(plan) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("subscribe_${plan.id}"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isCurrent) "Extend / Renew (${plan.days} Days)" else "Subscribe via Razorpay",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = { onOpenPolicy("refund") }) {
                        Text("No Refund Policy", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onOpenPolicy("privacy") }) {
                        Text("Privacy Policy", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onOpenPolicy("terms") }) {
                        Text("Terms", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PolicyDialog(
    policyKey: String,
    onDismiss: () -> Unit
) {
    val year = Calendar.getInstance().get(Calendar.YEAR)
    val (title, body) = when (policyKey) {
        "privacy" -> "Privacy Policy — Shree Ji AI Technology World" to """
            Effective Year: $year

            Shree Ji AI (operated by Shree Ji AI Technology World • Founder & CEO: Ankush Porwal) respects your privacy.

            1. Account Information: When you sign in with Google or Phone Number (OTP), we store your display name, email address or phone number, and profile photo strictly for authentication, cloud workspace persistence (chats, tasks, notebooks, generated images), and subscription verification.
            2. AI Processing: Prompts entered into AI Chat, Shree Ji Notebook AI, and AI Image Generation are processed by Firebase AI Logic (Gemini) or administrator-configured AI providers.
            3. Payments: Pro subscriptions are processed through Razorpay. Shree Ji AI does not store your card, UPI, or banking credentials.
            4. Advertisements: Free-tier users may see banner and interstitial ads (10-minute cooldown). Pro subscribers receive a 100% ad-free experience.
        """.trimIndent()
        "terms" -> "Terms & Conditions — Shree Ji AI Technology World" to """
            By using Shree Ji AI (founded by Ankush Porwal), you agree to the following Terms & Conditions:

            1. Acceptable Use: You agree not to generate unlawful, abusive, or harmful material using AI Chat or AI Image Generation.
            2. Subscriptions & Expiry: Free and Pro tiers provide specific daily image limits and validity periods (7, 15, or 30 days). Upon expiration, accounts automatically revert to the Free tier.
            3. Service Updates: Shree Ji AI Technology World may update pricing, daily quotas, or features at any time via platform configuration.
        """.trimIndent()
        else -> "No Refund Policy — Shree Ji AI Technology World" to """
            All Pro subscription plans (Pro 7 Days, Pro 15 Days, and Pro 30 Days) in Shree Ji AI are digital services activated immediately upon Razorpay payment completion.

            STRICT NO REFUND POLICY:
            • Once a Pro subscription is activated, all purchases are final and non-refundable.
            • Partial refunds are not granted for unused subscription days or remaining daily image quotas.
            • If a payment was debited without automatic plan activation due to a network interruption, contact support with your Razorpay Payment ID for manual verification.
        """.trimIndent()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Policy")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Understood")
                }
            }
        }
    }
}
