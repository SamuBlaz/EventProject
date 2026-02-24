# Script completo de pruebas para todos los endpoints del EventProject
# Genera un reporte detallado de qué endpoints funcionan y cuáles no

$baseUrl = "http://localhost:8080"
$results = @()
$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "PRUEBAS COMPLETAS DE ENDPOINTS" -ForegroundColor Cyan
Write-Host "Fecha: $timestamp" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

function Test-Endpoint {
    param(
        [string]$Method,
        [string]$Url,
        [object]$Body = $null,
        [string]$Token = $null,
        [string]$Description,
        [bool]$ShouldFail = $false
    )
    
    $headers = @{
        "Content-Type" = "application/json"
    }
    
    if ($Token) {
        $headers["Authorization"] = "Bearer $Token"
    }
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $headers
            ErrorAction = "Stop"
        }
        
        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Depth 10)
        }
        
        $startTime = Get-Date
        $response = Invoke-RestMethod @params
        $endTime = Get-Date
        $duration = ($endTime - $startTime).TotalMilliseconds
        $statusCode = 200
        
        $isSuccess = if ($ShouldFail) { $false } else { $true }
        
        $result = @{
            Description = $Description
            Method = $Method
            Url = $Url
            Status = if ($isSuccess) { "SUCCESS" } else { "UNEXPECTED_SUCCESS" }
            StatusCode = $statusCode
            Response = $response
            Duration = $duration
            Expected = if ($ShouldFail) { "FAIL" } else { "SUCCESS" }
        }
        
        $color = if ($isSuccess) { "Green" } else { "Yellow" }
        Write-Host "[OK] $Description" -ForegroundColor $color
        return $result
        
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $errorMessage = $_.ErrorDetails.Message
        
        $isExpectedFailure = if ($ShouldFail) { $true } else { $false }
        
        $result = @{
            Description = $Description
            Method = $Method
            Url = $Url
            Status = if ($isExpectedFailure) { "EXPECTED_FAILURE" } else { "ERROR" }
            StatusCode = $statusCode
            Error = $errorMessage
            Expected = if ($ShouldFail) { "FAIL" } else { "SUCCESS" }
        }
        
        $color = if ($isExpectedFailure) { "Green" } else { "Red" }
        $prefix = if ($isExpectedFailure) { "[OK - Esperado]" } else { "[ERROR]" }
        Write-Host "$prefix $Description - Status: $statusCode" -ForegroundColor $color
        if ($errorMessage -and -not $isExpectedFailure) {
            Write-Host "  Error: $errorMessage" -ForegroundColor Yellow
        }
        return $result
    }
}

# ============================================
# FASE 1: Crear usuarios de prueba
# ============================================
Write-Host "FASE 1: Crear usuarios de prueba" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta

$user1 = @{
    username = "usuario_test1"
    email = "usuario_test1@test.com"
    password = "password123"
    role = "USER"
}

$user2 = @{
    username = "usuario_test2"
    email = "usuario_test2@test.com"
    password = "password123"
    role = "USER"
}

$result1 = Test-Endpoint -Method "POST" -Url "$baseUrl/createUser" -Body $user1 -Description "POST /createUser - Crear usuario 1"
$results += $result1
if ($result1.Status -eq "SUCCESS") {
    $userId1 = $result1.Response.id
    Write-Host "  Usuario 1 creado con ID: $userId1" -ForegroundColor Cyan
} else {
    $userId1 = $null
}

$result2 = Test-Endpoint -Method "POST" -Url "$baseUrl/createUser" -Body $user2 -Description "POST /createUser - Crear usuario 2"
$results += $result2
if ($result2.Status -eq "SUCCESS") {
    $userId2 = $result2.Response.id
    Write-Host "  Usuario 2 creado con ID: $userId2" -ForegroundColor Cyan
} else {
    $userId2 = $null
}

Write-Host "  Esperando 2 segundos para persistencia..." -ForegroundColor Yellow
Start-Sleep -Seconds 2
Write-Host ""

# ============================================
# FASE 2: Autenticación
# ============================================
Write-Host "FASE 2: Autenticación" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta

$loginBody1 = @{
    username = "usuario_test1"
    password = "password123"
}

$loginResult1 = Test-Endpoint -Method "POST" -Url "$baseUrl/login" -Body $loginBody1 -Description "POST /login - Login usuario 1"
$results += $loginResult1
if ($loginResult1.Status -eq "SUCCESS") {
    $token1 = $loginResult1.Response.token
    Write-Host "  Token 1 obtenido: $($token1.Substring(0, 40))..." -ForegroundColor Cyan
} else {
    $token1 = $null
    Write-Host "  No se pudo obtener token para usuario 1" -ForegroundColor Red
}

$loginBody2 = @{
    username = "usuario_test2"
    password = "password123"
}

$loginResult2 = Test-Endpoint -Method "POST" -Url "$baseUrl/login" -Body $loginBody2 -Description "POST /login - Login usuario 2"
$results += $loginResult2
if ($loginResult2.Status -eq "SUCCESS") {
    $token2 = $loginResult2.Response.token
    Write-Host "  Token 2 obtenido: $($token2.Substring(0, 40))..." -ForegroundColor Cyan
} else {
    $token2 = $null
    Write-Host "  No se pudo obtener token para usuario 2" -ForegroundColor Red
}

Write-Host ""

# ============================================
# FASE 3: Endpoints de Usuarios
# ============================================
Write-Host "FASE 3: Endpoints de Usuarios" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta

if ($token1) {
    $result = Test-Endpoint -Method "GET" -Url "$baseUrl/findAllUsers" -Token $token1 -Description "GET /findAllUsers - Obtener todos los usuarios"
    $results += $result
    
    $result = Test-Endpoint -Method "GET" -Url "$baseUrl/findUser/usuario_test1" -Token $token1 -Description "GET /findUser/{username} - Buscar usuario por username"
    $results += $result
    
    if ($userId1) {
        $updateUserBody = @{
            username = "usuario_test1_actualizado"
            email = "usuario_test1_actualizado@test.com"
            password = "newpassword123"
            role = "USER"
        }
        
        $result = Test-Endpoint -Method "PUT" -Url "$baseUrl/updateUser/$userId1" -Body $updateUserBody -Token $token1 -Description "PUT /updateUser/{id} - Actualizar usuario"
        $results += $result
        if ($result.Status -eq "SUCCESS" -and $result.Response.token) {
            $newToken1 = $result.Response.token
            Write-Host "  Nuevo token recibido después de actualizar" -ForegroundColor Cyan
            $token1 = $newToken1
        }
    }
} else {
    Write-Host "  Saltando pruebas de usuarios (no hay token válido)" -ForegroundColor Yellow
}

Write-Host ""

# ============================================
# FASE 4: Endpoints de Eventos
# ============================================
Write-Host "FASE 4: Endpoints de Eventos" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta

if ($token1) {
    $event1 = @{
        title = "Partido de Fútbol"
        description = "Partido amistoso en el parque"
        location = "Parque Central"
        eventDateTime = "2026-12-31T18:00:00"
        deporte = "FUTBOL"
    }
    
    $result = Test-Endpoint -Method "POST" -Url "$baseUrl/createEvent" -Body $event1 -Token $token1 -Description "POST /createEvent - Crear evento"
    $results += $result
    if ($result.Status -eq "SUCCESS" -and $result.Response.id) {
        $eventId1 = $result.Response.id
        Write-Host "  Evento 1 creado con ID: $eventId1" -ForegroundColor Cyan
    } else {
        $eventId1 = $null
    }
    
    if ($token2) {
        $event2 = @{
            title = "Torneo de Baloncesto"
            description = "Torneo local"
            location = "Polideportivo"
            eventDateTime = "2026-12-31T20:00:00"
            deporte = "BALONCESTO"
        }
        
        $result = Test-Endpoint -Method "POST" -Url "$baseUrl/createEvent" -Body $event2 -Token $token2 -Description "POST /createEvent - Crear evento (usuario 2)"
        $results += $result
        if ($result.Status -eq "SUCCESS" -and $result.Response.id) {
            $eventId2 = $result.Response.id
            Write-Host "  Evento 2 creado con ID: $eventId2" -ForegroundColor Cyan
        } else {
            $eventId2 = $null
        }
    }
    
    $result = Test-Endpoint -Method "GET" -Url "$baseUrl/findAllEvents" -Token $token1 -Description "GET /findAllEvents - Obtener todos los eventos"
    $results += $result
    
    $result = Test-Endpoint -Method "GET" -Url "$baseUrl/findEvent/Partido" -Token $token1 -Description "GET /findEvent/{title} - Buscar evento por título"
    $results += $result
    
    if ($eventId1) {
        $updateEventBody = @{
            title = "Partido Actualizado"
            description = "Partido actualizado"
            location = "Nuevo Parque"
            eventDateTime = "2026-12-31T19:00:00"
            deporte = "FUTBOL"
        }
        
        $result = Test-Endpoint -Method "PUT" -Url "$baseUrl/updateEvent/$eventId1" -Body $updateEventBody -Token $token1 -Description "PUT /updateEvent/{id} - Actualizar evento (creador)"
        $results += $result
        
        if ($token2) {
            $result = Test-Endpoint -Method "PUT" -Url "$baseUrl/updateEvent/$eventId1" -Body $updateEventBody -Token $token2 -Description "PUT /updateEvent/{id} - Intentar actualizar evento ajeno (debe fallar)" -ShouldFail $true
            $results += $result
        }
        
        $result = Test-Endpoint -Method "DELETE" -Url "$baseUrl/deleteEvent/$eventId1" -Token $token1 -Description "DELETE /deleteEvent/{id} - Eliminar evento (creador)"
        $results += $result
    }
} else {
    Write-Host "  Saltando pruebas de eventos (no hay token válido)" -ForegroundColor Yellow
}

Write-Host ""

# ============================================
# FASE 5: Refresh Token
# ============================================
Write-Host "FASE 5: Refresh Token" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta

if ($token1) {
    $refreshBody = @{
        token = $token1
    }
    
    $result = Test-Endpoint -Method "POST" -Url "$baseUrl/api/auth/refresh" -Body $refreshBody -Description "POST /api/auth/refresh - Renovar token"
    $results += $result
    if ($result.Status -eq "SUCCESS" -and $result.Response.token) {
        $refreshedToken = $result.Response.token
        Write-Host "  Token renovado recibido" -ForegroundColor Cyan
    }
}

$invalidRefreshBody = @{
    token = "token_invalido_12345"
}

$result = Test-Endpoint -Method "POST" -Url "$baseUrl/api/auth/refresh" -Body $invalidRefreshBody -Description "POST /api/auth/refresh - Token inválido (debe fallar)" -ShouldFail $true
$results += $result

Write-Host ""

# ============================================
# FASE 6: Validación de Seguridad
# ============================================
Write-Host "FASE 6: Validación de Endpoints Protegidos" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta

$result = Test-Endpoint -Method "GET" -Url "$baseUrl/findAllUsers" -Description "GET /findAllUsers sin token (debe fallar)" -ShouldFail $true
$results += $result

$result = Test-Endpoint -Method "GET" -Url "$baseUrl/findAllEvents" -Description "GET /findAllEvents sin token (debe fallar)" -ShouldFail $true
$results += $result

$result = Test-Endpoint -Method "POST" -Url "$baseUrl/createEvent" -Body $event1 -Description "POST /createEvent sin token (debe fallar)" -ShouldFail $true
$results += $result

Write-Host ""

# ============================================
# REPORTE FINAL
# ============================================
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "REPORTE FINAL DE PRUEBAS" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$successCount = ($results | Where-Object { $_.Status -eq "SUCCESS" -or $_.Status -eq "EXPECTED_FAILURE" }).Count
$errorCount = ($results | Where-Object { $_.Status -eq "ERROR" }).Count
$unexpectedSuccessCount = ($results | Where-Object { $_.Status -eq "UNEXPECTED_SUCCESS" }).Count
$totalCount = $results.Count

Write-Host "RESUMEN GENERAL:" -ForegroundColor Yellow
Write-Host "  Total de pruebas: $totalCount" -ForegroundColor White
Write-Host "  Exitosas: $successCount" -ForegroundColor Green
Write-Host "  Errores: $errorCount" -ForegroundColor Red
if ($unexpectedSuccessCount -gt 0) {
    Write-Host "  Exitosas inesperadas: $unexpectedSuccessCount" -ForegroundColor Yellow
}
Write-Host ""

# Endpoints que funcionan correctamente
Write-Host "ENDPOINTS QUE FUNCIONAN CORRECTAMENTE:" -ForegroundColor Green
Write-Host "----------------------------------------" -ForegroundColor Green
$workingEndpoints = $results | Where-Object { $_.Status -eq "SUCCESS" -or $_.Status -eq "EXPECTED_FAILURE" }
if ($workingEndpoints.Count -eq 0) {
    Write-Host "  Ninguno" -ForegroundColor Yellow
} else {
    foreach ($endpoint in $workingEndpoints) {
        $statusIcon = if ($endpoint.Status -eq "SUCCESS") { "[OK]" } else { "[OK - Esperado]" }
        Write-Host "  $statusIcon $($endpoint.Description)" -ForegroundColor Green
        Write-Host "    $($endpoint.Method) $($endpoint.Url)" -ForegroundColor Gray
    }
}
Write-Host ""

# Endpoints con errores
Write-Host "ENDPOINTS CON ERRORES:" -ForegroundColor Red
Write-Host "----------------------------------------" -ForegroundColor Red
$errorEndpoints = $results | Where-Object { $_.Status -eq "ERROR" }
if ($errorEndpoints.Count -eq 0) {
    Write-Host "  Ninguno" -ForegroundColor Green
} else {
    foreach ($endpoint in $errorEndpoints) {
        Write-Host "  [ERROR] $($endpoint.Description)" -ForegroundColor Red
        Write-Host "    $($endpoint.Method) $($endpoint.Url)" -ForegroundColor Gray
        Write-Host "    Status Code: $($endpoint.StatusCode)" -ForegroundColor Yellow
        if ($endpoint.Error) {
            Write-Host "    Error: $($endpoint.Error)" -ForegroundColor Yellow
        }
    }
}
Write-Host ""

# Endpoints con éxito inesperado
if ($unexpectedSuccessCount -gt 0) {
    Write-Host "ENDPOINTS CON ÉXITO INESPERADO (deberían fallar pero funcionan):" -ForegroundColor Yellow
    Write-Host "----------------------------------------" -ForegroundColor Yellow
    $unexpectedEndpoints = $results | Where-Object { $_.Status -eq "UNEXPECTED_SUCCESS" }
    foreach ($endpoint in $unexpectedEndpoints) {
        Write-Host "  [ADVERTENCIA] $($endpoint.Description)" -ForegroundColor Yellow
        Write-Host "    $($endpoint.Method) $($endpoint.Url)" -ForegroundColor Gray
    }
    Write-Host ""
}

# Tabla resumen por endpoint
Write-Host "TABLA RESUMEN POR ENDPOINT:" -ForegroundColor Cyan
Write-Host "----------------------------------------" -ForegroundColor Cyan
$endpointGroups = $results | Group-Object { $_.Method + " " + ($_.Url -replace '\d+', '{id}') }
foreach ($group in $endpointGroups) {
    $endpointName = $group.Name
    $tests = $group.Group
    $successTests = ($tests | Where-Object { $_.Status -eq "SUCCESS" -or $_.Status -eq "EXPECTED_FAILURE" }).Count
    $totalTests = $tests.Count
    
    $statusColor = if ($successTests -eq $totalTests) { "Green" } elseif ($successTests -eq 0) { "Red" } else { "Yellow" }
    $statusIcon = if ($successTests -eq $totalTests) { "[OK]" } elseif ($successTests -eq 0) { "[ERROR]" } else { "[PARCIAL]" }
    
    Write-Host "  $statusIcon $endpointName : $successTests/$totalTests pruebas exitosas" -ForegroundColor $statusColor
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Pruebas completadas - $timestamp" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
