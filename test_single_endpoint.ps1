# Prueba simple de un endpoint específico
$baseUrl = "http://localhost:8080"

Write-Host "=== Prueba de endpoint createEvent ===" -ForegroundColor Cyan

# 1. Login
Write-Host "1. Haciendo login..." -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "usuario_test1"
        password = "password123"
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.token
    Write-Host "   Token obtenido: $($token.Substring(0, 40))..." -ForegroundColor Green
} catch {
    Write-Host "   ERROR en login: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

# 2. Crear evento
Write-Host "2. Intentando crear evento..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

$eventBody = @{
    title = "Test Event"
    description = "Test Description"
    location = "Test Location"
    deporte = "FUTBOL"
} | ConvertTo-Json

try {
    $eventResponse = Invoke-RestMethod -Uri "$baseUrl/createEvent" -Method POST -Headers $headers -Body $eventBody
    Write-Host "   SUCCESS: Evento creado" -ForegroundColor Green
    $eventResponse | ConvertTo-Json -Depth 5
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    $errorMessage = $_.ErrorDetails.Message
    Write-Host "   ERROR: Status $statusCode" -ForegroundColor Red
    Write-Host "   Mensaje: $errorMessage" -ForegroundColor Yellow
}
