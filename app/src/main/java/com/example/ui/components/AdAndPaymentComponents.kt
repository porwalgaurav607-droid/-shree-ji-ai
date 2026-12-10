package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SubscriptionPlan
import org.json.JSONObject

private fun buildAdHtmlBody(rawCode: String, isBanner: Boolean): String {
    val trimmed = rawCode.trim()
    return if (trimmed.contains("<") && trimmed.contains(">")) {
        trimmed
    } else if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        """<iframe src="$trimmed" style="width:100%;height:100%;border:0;" allow="autoplay"></iframe>"""
    } else {
        // Plain Ad Unit ID (e.g., AdMob ca-app-pub-...) or promo text rendered cleanly
        val label = if (isBanner) "Sponsored Banner" else "Sponsored Full-Screen Ad"
        """
        <div style="width:100%;padding:${if (isBanner) "8px 14px" else "24px"};box-sizing:border-box;border-radius:12px;background:linear-gradient(135deg,#1E293B,#0F172A);color:#F8FAFC;border:1px solid #334155;text-align:center;">
          <div style="font-size:11px;letter-spacing:1px;text-transform:uppercase;color:#38BDF8;font-weight:700;">$label</div>
          <div style="font-size:${if (isBanner) "13px" else "18px"};font-weight:600;margin-top:4px;">Shree Ji AI Partner Ad</div>
          <div style="font-size:11px;color:#94A3B8;margin-top:4px;word-break:break-all;">Ad ID: ${android.text.TextUtils.htmlEncode(trimmed)}</div>
        </div>
        """.trimIndent()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BannerAdSlot(
    adHtmlCode: String,
    modifier: Modifier = Modifier
) {
    if (adHtmlCode.isBlank()) return
    val wrappedHtml = remember(adHtmlCode) {
        val bodyHtml = buildAdHtmlBody(adHtmlCode, isBanner = true)
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            html, body { margin: 0; padding: 0; background: transparent; display: flex; justify-content: center; align-items: center; overflow: hidden; font-family: sans-serif; width: 100%; height: 100%; }
          </style>
        </head>
        <body>$bodyHtml</body>
        </html>
        """.trimIndent()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                }
            },
            update = { webView ->
                if (webView.tag != wrappedHtml) {
                    webView.tag = wrappedHtml
                    webView.loadDataWithBaseURL("https://shreejiai.app/", wrappedHtml, "text/html", "UTF-8", null)
                }
            },
            onRelease = { webView ->
                webView.stopLoading()
                webView.destroy()
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InterstitialAdDialog(
    adHtmlCode: String,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    val wrappedHtml = remember(adHtmlCode) {
        val bodyHtml = buildAdHtmlBody(adHtmlCode, isBanner = false)
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            html, body { margin: 0; padding: 8px; background: #0B0E14; color: #F8FAFC; display: flex; justify-content: center; align-items: center; min-height: 85vh; font-family: sans-serif; }
          </style>
        </head>
        <body>$bodyHtml</body>
        </html>
        """.trimIndent()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sponsored",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Go Pro for an ad-free workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            onDismiss()
                            onUpgradeClick()
                        }) {
                            Text("Go Ad-Free")
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_interstitial_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close Ad")
                        }
                    }
                }
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = WebViewClient()
                            tag = wrappedHtml
                            loadDataWithBaseURL("https://shreejiai.app/", wrappedHtml, "text/html", "UTF-8", null)
                        }
                    },
                    update = { webView ->
                        if (webView.tag != wrappedHtml) {
                            webView.tag = wrappedHtml
                            webView.loadDataWithBaseURL("https://shreejiai.app/", wrappedHtml, "text/html", "UTF-8", null)
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
    }
}

private class RazorpayJsBridge(
    private val onSuccess: (String) -> Unit,
    private val onFailure: (String) -> Unit
) {
    @JavascriptInterface
    fun handlePaymentSuccess(paymentId: String) {
        onSuccess(paymentId)
    }

    @JavascriptInterface
    fun handlePaymentError(errorMessage: String) {
        onFailure(errorMessage)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RazorpayCheckoutDialog(
    plan: SubscriptionPlan,
    razorpayKeyId: String,
    merchantName: String = "Shree Ji AI",
    userName: String,
    userEmail: String,
    onSuccess: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Razorpay Checkout • ${plan.name}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "₹${plan.priceInr} INR • Automatic activation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Checkout")
                    }
                }

                if (razorpayKeyId.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Razorpay Key ID Not Configured",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "The owner has not configured the Razorpay API Key ID in the Admin Panel yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onDismiss) { Text("Close") }
                        }
                    }
                } else if (errorText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Payment Could Not Complete",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorText.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onDismiss) { Text("Close") }
                        }
                    }
                } else {
                    val effectiveMerchant = merchantName.ifBlank { "Shree Ji AI" }
                    val checkoutHtml = remember(plan.id, razorpayKeyId, effectiveMerchant, userName, userEmail) {
                        val safeKey = JSONObject.quote(razorpayKeyId)
                        val safeMerchant = JSONObject.quote(effectiveMerchant)
                        val safeName = JSONObject.quote(userName)
                        val safeEmail = JSONObject.quote(userEmail)
                        val safeDesc = JSONObject.quote("${plan.name} Subscription — $effectiveMerchant")
                        val amountPaise = plan.priceInr * 100
                        """
                        <!DOCTYPE html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                          <script src="https://checkout.razorpay.com/v1/checkout.js"></script>
                          <style>
                            body { margin: 0; background: #0B0E14; color: #F8FAFC; font-family: sans-serif; display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100vh; }
                            button { background: #3B82F6; color: #fff; border: none; padding: 14px 24px; border-radius: 10px; font-size: 15px; font-weight: 600; cursor: pointer; }
                            p { color: #94A3B8; font-size: 13px; margin-top: 12px; }
                          </style>
                        </head>
                        <body>
                          <button id="payBtn" onclick="openCheckout()">Pay ₹${plan.priceInr} with Razorpay</button>
                          <p>Opening secure Razorpay payment sheet...</p>
                          <script>
                            function openCheckout() {
                              if (!window.Razorpay) {
                                AndroidRazorpay.handlePaymentError("Razorpay Checkout script failed to load. Check internet connectivity.");
                                return;
                              }
                              var options = {
                                key: $safeKey,
                                amount: $amountPaise,
                                currency: "INR",
                                name: $safeMerchant,
                                description: $safeDesc,
                                prefill: { name: $safeName, email: $safeEmail },
                                theme: { color: "#3B82F6" },
                                handler: function(response) {
                                  AndroidRazorpay.handlePaymentSuccess(response.razorpay_payment_id || "rzp_verified");
                                },
                                modal: {
                                  ondismiss: function() {
                                    AndroidRazorpay.handlePaymentError("Payment checkout was dismissed.");
                                  }
                                }
                              };
                              var rzp = new Razorpay(options);
                              rzp.on('payment.failed', function(resp) {
                                AndroidRazorpay.handlePaymentError((resp.error && resp.error.description) || "Payment failed.");
                              });
                              rzp.open();
                            }
                            window.onload = function() { setTimeout(openCheckout, 350); };
                          </script>
                        </body>
                        </html>
                        """.trimIndent()
                    }

                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.javaScriptCanOpenWindowsAutomatically = true
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean = false
                                }
                                addJavascriptInterface(
                                    RazorpayJsBridge(
                                        onSuccess = { paymentId ->
                                            post { onSuccess(paymentId) }
                                        },
                                        onFailure = { msg ->
                                            post { errorText = msg }
                                        }
                                    ),
                                    "AndroidRazorpay"
                                )
                                loadDataWithBaseURL(
                                    "https://shreejiai.app/",
                                    checkoutHtml,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        },
                        onRelease = { webView ->
                            webView.stopLoading()
                            webView.destroy()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                    )
                }
            }
        }
    }
}
