package com.example.myapplication

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainLayout()
        }
    }
}

@Composable
fun MainLayout() {
    val navigationController = rememberNavController()
    Scaffold(
        bottomBar = {
            BottomAppBar(
                actions = {
                    IconButton(
                        modifier = Modifier.weight(1.0f),
                        onClick = {
                            navigationController.navigate("clicker")
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.cursor),
                            contentDescription = "cursor",
                            tint = Color.Unspecified
                        )
                    }
                    IconButton(
                        modifier = Modifier.weight(1.0f),
                        onClick = {
                            navigationController.navigate("action_log")
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.star),
                            contentDescription = "cursor",
                            tint = Color.Unspecified
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        NavHost(navController = navigationController, startDestination = "clicker") {
            composable("clicker") {
                Clicker()
            }
            composable(route = "action_log")
            {
                Store()
            }
        }
    }

}
@Composable
fun Clicker() {
    val config = LocalConfiguration.current
    val context = LocalContext.current
    val dataStoreManager = remember { DataStoreManager(context) }
    val coroutineScope = rememberCoroutineScope()
    val clicks by dataStoreManager.clicksValue().collectAsState(initial = 0, coroutineScope.coroutineContext)
    val time by dataStoreManager.timeValue().collectAsState(initial = 0, coroutineScope.coroutineContext)
    val money by dataStoreManager.moneyValue().collectAsState(initial = 0.0, coroutineScope.coroutineContext)
    val cps by dataStoreManager.cpsValue().collectAsState(initial = 0.0, coroutineScope.coroutineContext)
    val cpsMax by dataStoreManager.maxCpsValue().collectAsState(initial = 0.0, coroutineScope.coroutineContext)
    var running by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(key1 = null) {
        while (true) {
            delay(1000L.milliseconds)
            if (running) {
                coroutineScope.launch {
                    dataStoreManager.updateTime(time + 1)
                }
            }
            coroutineScope.launch {
                if (time != 0) {
                    dataStoreManager.updateCps(clicks / time.toDouble())
                }
            }
            if (cps > cpsMax) {
                coroutineScope.launch {
                    dataStoreManager.updateMaxCps(cps)
                }
            }
        }
    }

    val lifecycle = LocalLifecycleOwner.current
    DisposableEffect(key1 = lifecycle) {
        val observer = LifecycleEventObserver { source, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                running = false
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose {
            lifecycle.lifecycle.removeObserver(observer)
        }
    }

    if (config.orientation == Configuration.ORIENTATION_PORTRAIT) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(64.dp))
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Stats(time, clicks, money, cps, cpsMax)
            }
            Spacer(modifier = Modifier.height(24.dp))
            ClickButton(running) {
                coroutineScope.launch {
                    dataStoreManager.updateClicks(clicks + 1)
                }
            }
            if (clicks >= 10) {
                Offer(
                    intro = "Hello, I would like to offer: ",
                    offer = "$1. But you have to remember me when you make it big!"
                ) {
                    coroutineScope.launch {
                        dataStoreManager.updateMoney(money + 1)
                    }
                }
            }
        }

    } else {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ){
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Stats(time, clicks, money, cps, cpsMax)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                ClickButton(running) {
                    coroutineScope.launch {
                        dataStoreManager.updateClicks(clicks + 1)
                    }
                }
                ResumeButton(running) {
                    if (running) {
                        coroutineScope.launch {
                            dataStoreManager.updateTime(0)
                            dataStoreManager.updateClicks(clicks + 1)
                        }
                    } else {
                        running = true
                    }
                }
                Offer(
                    intro = "Hello, I would like to offer: ",
                    offer = "$1. But you have to remember me when you make it big!"
                ) {
                    coroutineScope.launch {
                        dataStoreManager.updateMoney(money + 1)
                    }
                }
            }
        }
    }
}

@Composable
fun Store(time: Int,
          clicks: Int,
          money: Double,
          cps: Double,
          cpsMax: Double){
    Stats(time,clicks,money,cps,cpsMax)
}
@Composable
fun Stats(
    time: Int,
    clicks: Int,
    money: Double,
    cps: Double,
    cpsMax: Double,
) {
    Row() {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.weight(2.0f)
        ) {
            Text(text = "Elapsed time:", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Clicks:", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Money:", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Clicks per second:", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Max:", fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.weight(1.0f)
        ) {
            Text(text = "$time", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "$clicks", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "${String.format("%.2f", money)}", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "${String.format("%.2f", cps)}", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "${String.format("%.2f", cpsMax)}", fontSize = 24.sp)
        }
    }
}

@Composable
fun ClickButton(running: Boolean, click: () -> Unit) {
    Button(
        enabled = running,
        onClick = {
            click()
        }
    ) {
        Text(text = "Click me", fontSize = 20.sp)
    }
    Spacer(modifier = Modifier.height(24.dp))
}

@Composable
fun ResumeButton(running: Boolean, click: () -> Unit){
    Button(
        onClick = {
            click()
        }
    ) {
        Text(text = if (running) "Reset" else "Resume", fontSize = 20.sp)
    }
    if (!running) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "PAUSED"
        )
    }
}

@Composable
fun Offer(intro: String, offer: String, click: () -> Unit) {
    var visibility by rememberSaveable { mutableStateOf(true) }
    AnimatedVisibility(
        visible = visibility,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(300.dp)
        ) {
            Text(text = intro, fontSize = 24.sp)
            Text(text = offer, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(

            ) {
                Button(
                    onClick = {
                        visibility = false
                    }
                ) {
                    Text(text = "Decline", fontSize = 24.sp)
                }
                Spacer(Modifier.width(16.dp))
                Button(
                    onClick = {
                        visibility = false
                    }
                ) {
                    Text(text = "Accept", fontSize = 24.sp)
                }
            }
        }
    }
}