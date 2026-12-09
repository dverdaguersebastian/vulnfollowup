package es.nebrija.vulnfollowup.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val NavyDark = Color(0xFF0F172A)
private val BrandBlue = Color(0xFF1D4ED8)
private val CanvasBg = Color(0xFFF8FAFC)
private val CritBg = Color(0xFFFEE2E2)
private val CritFg = Color(0xFF991B1B)
private val OkBg = Color(0xFFDCFCE7)
private val OkFg = Color(0xFF166534)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = BrandBlue,
                    background = CanvasBg,
                    surface = Color.White,
                    onPrimary = Color.White,
                    onSurface = NavyDark
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = CanvasBg) {
                    VulnFollowUpApp()
                }
            }
        }
    }
}

@Composable
fun VulnFollowUpApp() {
    var session by remember { mutableStateOf<AuthSession?>(null) }
    if (session == null) {
        LoginScreen(onLoggedIn = { session = it })
    } else {
        HomeListingScreen(session = session!!, onLogout = { session = null })
    }
}

@Composable
fun LoginScreen(onLoggedIn: (AuthSession) -> Unit) {
    var baseUrl by remember { mutableStateOf("https://10.0.2.2:8443") }
    var username by remember { mutableStateOf("analyst_demo") }
    var password by remember { mutableStateOf("Analyst1234!") }
    var hintRole by remember { mutableStateOf("ANALYST") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyDark, RoundedCornerShape(12.dp))
                .padding(18.dp)
        ) {
            Text("VULNFOLLOWUP MOBILE · DORA", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Gestión de Vulnerabilidades HTTPS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("URL Backend HTTPS") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(
                Triple("ADMIN", "admin_demo", "Admin1234!"),
                Triple("ANALYST", "analyst_demo", "Analyst1234!"),
                Triple("VIEWER", "viewer_demo", "Viewer1234!")
            ).forEach { (role, usr, pwd) ->
                OutlinedButton(
                    onClick = {
                        hintRole = role
                        username = usr
                        password = pwd
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(role, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (errorMsg != null) {
            Text(
                text = "⚠ $errorMsg",
                color = CritFg,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CritBg, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            )
        }

        Button(
            onClick = {
                errorMsg = null
                loading = true
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            ApiClient.login(baseUrl, username, password, hintRole)
                        }
                    }.onSuccess {
                        loading = false
                        onLoggedIn(it)
                    }.onFailure {
                        loading = false
                        errorMsg = it.message ?: "Error de conexión"
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Text(if (loading) "Conectando por HTTPS..." else "Iniciar sesión segura (HTTPS)", fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeListingScreen(session: AuthSession, onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var vulns by remember { mutableStateOf<List<VulnItem>>(emptyList()) }
    var providers by remember { mutableStateOf<List<ProviderItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        loading = true
        errorMsg = null
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    if (selectedTab == 0) {
                        vulns = ApiClient.fetchVulnerabilities(session)
                    } else {
                        providers = ApiClient.fetchProviders(session)
                    }
                }
            }.onFailure {
                errorMsg = it.message ?: "Error al consultar el backend"
            }
            loading = false
        }
    }

    LaunchedEffect(session, selectedTab) {
        refresh()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("VulnFollowUp", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyDark)
                Text("${session.username} · ROL ${session.role}", fontSize = 12.sp, color = Color(0xFF475569))
            }
            OutlinedButton(onClick = onLogout, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Salir")
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.heightIn(min = 48.dp),
                text = { Text("CVEs") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.heightIn(min = 48.dp),
                text = { Text("Proveedores TIC") }
            )
        }

        when {
            loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(10.dp))
                        Text("Consultando API HTTPS...", color = NavyDark)
                    }
                }
            }
            errorMsg != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⚠ $errorMsg",
                        color = CritFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CritBg, RoundedCornerShape(8.dp))
                            .padding(14.dp)
                    )
                    Button(onClick = { refresh() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Reintentar consulta")
                    }
                }
            }
            selectedTab == 0 && vulns.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay vulnerabilidades registradas.")
                }
            }
            selectedTab == 0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(vulns) { v ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(v.cveId, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = BrandBlue)
                                    val isCrit = v.severity.equals("CRITICA", ignoreCase = true)
                                    Text(
                                        text = if (isCrit) "▲ CRÍTICA ${v.baseScore ?: ""}" else "◆ ${v.severity} ${v.baseScore ?: ""}",
                                        color = if (isCrit) CritFg else NavyDark,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(v.title, fontWeight = FontWeight.SemiBold, color = NavyDark)
                                val assetsTxt = if (v.affectedAssets.isEmpty()) "" else " · ${v.affectedAssets.joinToString(", ")}"
                                Text("Estado: ${v.status}$assetsTxt", fontSize = 12.sp, color = Color(0xFF475569))
                            }
                        }
                    }
                }
            }
            providers.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay proveedores TIC registrados.")
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(providers) { p ->
                        val atRisk = p.doraStatus == "EN_RIESGO"
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyDark)
                                Text(p.serviceProvided, fontSize = 13.sp, color = Color(0xFF475569))
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (atRisk) "⚠ EN_RIESGO · ${p.criticality}" else "✓ CONFORME · ${p.criticality}",
                                    color = if (atRisk) CritFg else OkFg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(if (atRisk) CritBg else OkBg, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text("Revisión contrato: ${p.contractReviewDate}", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
