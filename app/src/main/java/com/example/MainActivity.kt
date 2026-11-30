package com.example

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.BermudaGold
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NightSlate
import com.example.ui.theme.SakuraPink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = NightSlate,
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          BermudaRoyaleScreen(modifier = Modifier.fillMaxSize().padding(innerPadding))
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BermudaRoyaleScreen(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  var htmlContent by remember { mutableStateOf<String?>(null) }
  var isPageReady by remember { mutableStateOf(false) }
  var loadError by remember { mutableStateOf(false) }
  var reloadTrigger by remember { mutableStateOf(0) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  LaunchedEffect(reloadTrigger) {
    loadError = false
    isPageReady = false
    htmlContent =
      withContext(Dispatchers.IO) {
        runCatching {
            context.assets.open("bermuda_royale.html").bufferedReader().use { it.readText() }
          }
          .getOrNull()
      }
    if (htmlContent == null) {
      loadError = true
    }
  }

  BackHandler(enabled = webViewRef != null) {
    webViewRef?.evaluateJavascript(
      "(function(){ const modal = document.getElementById('pass-modal'); if (modal && !modal.classList.contains('hidden')) { document.getElementById('btn-close-modal').click(); return 'closed'; } const exitBtn = document.getElementById('btn-exit-match'); const hud = document.getElementById('match-hud'); if (hud && !hud.classList.contains('hidden') && exitBtn) { exitBtn.click(); return 'lobby'; } return 'root'; })()"
    ) { result ->
      if (result?.contains("root") == true) {
        (context as? ComponentActivity)?.finish()
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.apply {
        stopLoading()
        destroy()
      }
      webViewRef = null
    }
  }

  Box(modifier = modifier.background(NightSlate)) {
    val html = htmlContent
    if (html != null && !loadError) {
      AndroidView(
        modifier = Modifier.fillMaxSize().testTag("game_webview"),
        factory = { ctx ->
          WebView(ctx).apply {
            layoutParams =
              ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
            setBackgroundColor(AndroidColor.parseColor("#0D111A"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isFocusable = true
            isFocusableInTouchMode = true

            settings.apply {
              javaScriptEnabled = true
              domStorageEnabled = true
              mediaPlaybackRequiresUserGesture = false
              useWideViewPort = true
              loadWithOverviewMode = true
              allowFileAccess = false
              allowContentAccess = false
              mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }

            webChromeClient = WebChromeClient()
            webViewClient =
              object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                  isPageReady = true
                }

                override fun onReceivedError(
                  view: WebView?,
                  request: WebResourceRequest?,
                  error: WebResourceError?,
                ) {
                  if (request?.isForMainFrame == true) {
                    loadError = true
                  }
                }
              }

            loadDataWithBaseURL(
              "https://bermuda-royale.local/",
              html,
              "text/html",
              "UTF-8",
              null,
            )
            webViewRef = this
          }
        },
        update = { view ->
          webViewRef = view
        },
      )
    }

    if (!isPageReady && !loadError) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(listOf(Color(0xFF231636), NightSlate)),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(24.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.SportsEsports,
            contentDescription = stringResource(R.string.app_name),
            tint = SakuraPink,
            modifier = Modifier.size(56.dp),
          )
          Text(
            text = stringResource(R.string.loading_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = BermudaGold,
          )
          Text(
            text = stringResource(R.string.loading_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFFFD1E3),
          )
          Spacer(modifier = Modifier.height(8.dp))
          CircularProgressIndicator(color = BermudaGold)
        }
      }
    }

    if (loadError) {
      Box(
        modifier = Modifier.fillMaxSize().background(NightSlate),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
          modifier = Modifier.padding(24.dp),
        ) {
          Text(
            text = stringResource(R.string.error_load_failed),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
          )
          Button(
            onClick = { reloadTrigger++ },
            modifier = Modifier.testTag("retry_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(text = stringResource(R.string.action_retry))
          }
        }
      }
    }
  }
}
