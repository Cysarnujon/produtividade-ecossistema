package com.produtividade.ecossistema

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.produtividade.ecossistema.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1E6F5C),
                    primaryContainer = Color(0xFFD5F2E8),
                    secondary = Color(0xFF289672),
                    secondaryContainer = Color(0xFFE6F4F1)
                )
            ) {
                EcossistemaApp()
            }
        }
    }
}

@Composable
fun EcossistemaApp(vm: MainViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        Triple("Hoje", Icons.Default.Today, 0),
        Triple("Ação", Icons.Default.CheckCircle, 1),
        Triple("Metas", Icons.Default.Flag, 2),
        Triple("Contas v4", Icons.Default.AccountBalanceWallet, 3),
        Triple("Mais", Icons.Default.Apps, 4)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { (label, icon, idx) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> TodayScreen(vm)
                1 -> ActionScreen(vm)
                2 -> GoalsScreen(vm)
                3 -> FinanceV4Screen(vm)
                else -> EcosystemHubScreen(vm)
            }
        }
    }
}
