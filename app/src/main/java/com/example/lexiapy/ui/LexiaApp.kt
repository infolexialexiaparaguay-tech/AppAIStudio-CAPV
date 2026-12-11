package com.example.lexiapy.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lexiapy.ai.LexiaAiViewModel
import com.example.lexiapy.ui.components.LexiaBrandEmblem
import com.example.lexiapy.ui.screens.AsistenteScreen
import com.example.lexiapy.ui.screens.CalculadorasScreen
import com.example.lexiapy.ui.screens.ContratosScreen
import com.example.lexiapy.ui.screens.FuentesScreen
import com.example.lexiapy.ui.screens.HomeScreen
import com.example.lexiapy.ui.screens.JurisprudenciaScreen
import com.example.lexiapy.ui.screens.ManualScreen
import com.example.lexiapy.ui.screens.PreciosScreen
import com.example.lexiapy.ui.screens.VigilanciaScreen
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.DarkGoldBorder
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors
import com.example.lexiapy.ui.theme.Navy800
import com.example.lexiapy.ui.theme.Navy900
import com.example.lexiapy.ui.theme.SidebarDark

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Calculadoras : Screen("calculadoras", "Calculadoras", Icons.Default.Calculate)
    object Jurisprudencia : Screen("jurisprudencia", "Jurisprudencia", Icons.Default.Gavel)
    object Contratos : Screen("contratos", "Contratos", Icons.Default.Description)
    object Asistente : Screen("asistente", "Asistente", Icons.Default.SmartToy)
    object Vigilancia : Screen("vigilancia", "Vigilancia", Icons.Default.Visibility)
    object Fuentes : Screen("fuentes", "Fuentes", Icons.Default.AccountBalance)
    object Precios : Screen("precios", "Precios", Icons.Default.Star)
    object Manual : Screen("manual", "Guía de Uso", Icons.AutoMirrored.Filled.HelpOutline)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexiaApp(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    userDisplayName: String = "Profesional LexIA",
    userEmail: String = "",
    onSignOut: () -> Unit = {},
    lexiaViewModel: LexiaAiViewModel
) {
    var currentRoute by rememberSaveable { mutableStateOf("home") }
    var showAccountDialog by remember { mutableStateOf(false) }
    val saveableStateHolder = rememberSaveableStateHolder()
    val lexiaColors = LocalLexiaColors.current
    val syncError by lexiaViewModel.syncError.collectAsStateWithLifecycle()

    BackHandler(enabled = currentRoute != "home") {
        currentRoute = "home"
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            containerColor = lexiaColors.paperCard,
            titleContentColor = lexiaColors.textPrimary,
            textContentColor = lexiaColors.textMuted,
            icon = {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = if (lexiaColors.isDark) GoldLight else Navy800,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = userDisplayName,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (userEmail.isNotBlank()) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = lexiaColors.textPrimary
                        )
                    }
                    Text(
                        text = "Sesión activa sincronizada con Cloud Firestore. Tus expedientes CSJ, cálculos y consultas jurídicas están protegidos por tu cuenta Google.",
                        style = MaterialTheme.typography.bodySmall,
                        color = lexiaColors.textMuted
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAccountDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_sign_out")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cerrar sesión", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("Continuar", color = lexiaColors.textPrimary)
                }
            }
        )
    }

    val primaryNavItems = listOf(
        Screen.Home,
        Screen.Calculadoras,
        Screen.Jurisprudencia,
        Screen.Contratos,
        Screen.Asistente,
        Screen.Vigilancia
    )

    val secondaryNavItems = listOf(
        Screen.Fuentes,
        Screen.Precios,
        Screen.Manual
    )

    val currentTitle = (primaryNavItems + secondaryNavItems)
        .find { it.route == currentRoute }?.title ?: "Inicio"

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        val isExpandedLayout = maxWidth >= 840.dp

        if (isExpandedLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(lexiaColors.background)
            ) {
                CorporateSidebar(
                    currentRoute = currentRoute,
                    primaryItems = primaryNavItems,
                    secondaryItems = secondaryNavItems,
                    isDarkTheme = isDarkTheme,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    onToggleTheme = onToggleTheme,
                    onOpenAccount = { showAccountDialog = true },
                    onSelectRoute = { currentRoute = it }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LexIAParaguay",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = lexiaColors.textPrimary
                            )
                            Text(
                                text = "  /  $currentTitle",
                                style = MaterialTheme.typography.bodySmall,
                                color = lexiaColors.textMuted
                            )
                        }

                        ThemeTogglePill(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = onToggleTheme,
                            modifier = Modifier.testTag("btn_theme_toggle")
                        )
                    }

                    HorizontalDivider(color = lexiaColors.cardBorder)

                    SyncErrorBanner(
                        message = syncError,
                        onDismiss = { lexiaViewModel.dismissSyncError() }
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        LexiaScreenRouter(
                            currentRoute = currentRoute,
                            saveableStateHolder = saveableStateHolder,
                            viewModel = lexiaViewModel,
                            onNavigate = { currentRoute = it }
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = lexiaColors.background,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LexiaBrandEmblem(size = 34.dp)
                                Column {
                                    Text(
                                        text = "LexIAParaguay",
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                        color = DarkCreamText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentTitle.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        letterSpacing = 1.6.sp,
                                        color = GoldLight,
                                        maxLines = 1
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = SidebarDark,
                            titleContentColor = DarkCreamText
                        ),
                        actions = {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier.testTag("btn_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isDarkTheme) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                                    tint = GoldLight
                                )
                            }
                            IconButton(
                                onClick = { currentRoute = "manual" },
                                modifier = Modifier.testTag("btn_nav_manual")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = "Manual de uso",
                                    tint = if (currentRoute == "manual") GoldPrimary else DarkCreamText.copy(alpha = 0.85f)
                                )
                            }
                            IconButton(
                                onClick = { currentRoute = "precios" },
                                modifier = Modifier.testTag("btn_nav_precios")
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "Precios",
                                    tint = if (currentRoute == "precios") GoldPrimary else DarkCreamText.copy(alpha = 0.85f)
                                )
                            }
                            IconButton(
                                onClick = { currentRoute = "fuentes" },
                                modifier = Modifier.testTag("btn_nav_fuentes")
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = "Fuentes",
                                    tint = if (currentRoute == "fuentes") GoldPrimary else DarkCreamText.copy(alpha = 0.85f)
                                )
                            }
                            IconButton(
                                onClick = { showAccountDialog = true },
                                modifier = Modifier.testTag("btn_account_menu")
                            ) {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = "Cuenta y sesión",
                                    tint = GoldLight
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    Surface(
                        color = lexiaColors.navBarBg,
                        border = BorderStroke(1.dp, lexiaColors.cardBorder),
                        shadowElevation = 8.dp
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            primaryNavItems.forEach { screen ->
                                val selected = currentRoute == screen.route
                                NavigationBarItem(
                                    icon = {
                                        Icon(
                                            screen.icon,
                                            contentDescription = screen.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                letterSpacing = 0.sp
                                            )
                                        )
                                    },
                                    selected = selected,
                                    onClick = { currentRoute = screen.route },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (lexiaColors.isDark) GoldLight else Navy900,
                                        selectedTextColor = if (lexiaColors.isDark) GoldLight else Navy900,
                                        indicatorColor = if (lexiaColors.isDark) GoldPrimary.copy(alpha = 0.20f) else GoldPrimary.copy(alpha = 0.24f),
                                        unselectedIconColor = lexiaColors.textMuted,
                                        unselectedTextColor = lexiaColors.textMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${screen.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    color = lexiaColors.background
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SyncErrorBanner(
                            message = syncError,
                            onDismiss = { lexiaViewModel.dismissSyncError() }
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            LexiaScreenRouter(
                                currentRoute = currentRoute,
                                saveableStateHolder = saveableStateHolder,
                                viewModel = lexiaViewModel,
                                onNavigate = { currentRoute = it }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncErrorBanner(
    message: String?,
    onDismiss: () -> Unit
) {
    if (message.isNullOrBlank()) return
    val lexiaColors = LocalLexiaColors.current
    Surface(
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = lexiaColors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar aviso",
                    tint = lexiaColors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun LexiaScreenRouter(
    currentRoute: String,
    saveableStateHolder: androidx.compose.runtime.saveable.SaveableStateHolder,
    viewModel: LexiaAiViewModel,
    onNavigate: (String) -> Unit
) {
    saveableStateHolder.SaveableStateProvider(key = currentRoute) {
        when (currentRoute) {
            "home" -> HomeScreen(onNavigate = onNavigate)
            "calculadoras" -> CalculadorasScreen(viewModel = viewModel)
            "jurisprudencia" -> JurisprudenciaScreen(viewModel = viewModel)
            "contratos" -> ContratosScreen(viewModel = viewModel)
            "asistente" -> AsistenteScreen(viewModel = viewModel)
            "vigilancia" -> VigilanciaScreen(viewModel = viewModel)
            "fuentes" -> FuentesScreen()
            "precios" -> PreciosScreen(viewModel = viewModel)
            "manual" -> ManualScreen(onNavigate = onNavigate)
            else -> HomeScreen(onNavigate = onNavigate)
        }
    }
}

@Composable
private fun ThemeTogglePill(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lexiaColors = LocalLexiaColors.current
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleTheme),
        shape = RoundedCornerShape(12.dp),
        color = lexiaColors.paperCard,
        border = BorderStroke(1.dp, lexiaColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (isDarkTheme) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                tint = if (isDarkTheme) GoldLight else lexiaColors.goldDeep,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isDarkTheme) "Modo claro" else "Modo oscuro",
                style = MaterialTheme.typography.labelLarge,
                color = lexiaColors.textPrimary
            )
        }
    }
}

@Composable
private fun CorporateSidebar(
    currentRoute: String,
    primaryItems: List<Screen>,
    secondaryItems: List<Screen>,
    isDarkTheme: Boolean,
    userDisplayName: String,
    userEmail: String,
    onToggleTheme: () -> Unit,
    onOpenAccount: () -> Unit,
    onSelectRoute: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .width(264.dp)
            .fillMaxHeight()
            .background(SidebarDark)
            .safeDrawingPadding()
            .padding(horizontal = 15.dp, vertical = 18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            LexiaBrandEmblem(size = 38.dp)
            Column {
                Text(
                    text = "LexIAParaguay",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = DarkCreamText
                )
                Text(
                    text = "ESTUDIO JURÍDICO CORPORATIVO",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    letterSpacing = 1.4.sp,
                    color = GoldLight
                )
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        Text(
            text = "PLATAFORMA",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            letterSpacing = 2.sp,
            color = Color(0xFF7E786B),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )

        primaryItems.forEach { screen ->
            SidebarNavItem(
                screen = screen,
                selected = currentRoute == screen.route,
                onClick = { onSelectRoute(screen.route) },
                modifier = Modifier.testTag("nav_${screen.route}")
            )
        }

        Text(
            text = "INSTITUCIONAL",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            letterSpacing = 2.sp,
            color = Color(0xFF7E786B),
            modifier = Modifier.padding(start = 8.dp, top = 6.dp, bottom = 2.dp)
        )

        secondaryItems.forEach { screen ->
            SidebarNavItem(
                screen = screen,
                selected = currentRoute == screen.route,
                onClick = { onSelectRoute(screen.route) },
                modifier = Modifier.testTag("nav_${screen.route}")
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Account Card in Sidebar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .clickable(onClick = onOpenAccount)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("btn_account_sidebar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Cuenta Google",
                tint = GoldLight,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userDisplayName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkCreamText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (userEmail.isNotBlank()) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color(0xFFB7B0A0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Sidebar Theme Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .clickable(onClick = onToggleTheme)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = null,
                tint = GoldLight,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isDarkTheme) "Cambiar a Modo Claro" else "Cambiar a Modo Oscuro",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = DarkCreamText
            )
        }

        Surface(
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.dp, DarkGoldBorder),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Navy800, Navy900)
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "LexIA Paraguay",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                    color = Color(0xFFF0E6D2)
                )
                Text(
                    text = "Sincronización Cloud Firestore y asistencia jurídica inteligente para Paraguay.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = Color(0xFFB7B0A0)
                )
                Text(
                    text = "www.lexiapy.com",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldLight
                )
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    screen: Screen,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) GoldPrimary.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Icon(
            imageVector = screen.icon,
            contentDescription = screen.title,
            tint = if (selected) GoldLight else Color(0xFFC2BCAF),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = screen.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color(0xFFF0E6D2) else Color(0xFFC2BCAF)
        )
    }
}
