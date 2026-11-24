# Escenario 13: envía dos solicitudes realmente simultáneas para la misma sala y horario.
# Resultado esperado: una responde 201 y la otra 409 con codigo RN-01.
# Uso (con la aplicación corriendo):  powershell -ExecutionPolicy Bypass -File scripts\escenario13.ps1
param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$SalaId = 4,
    [int]$MiembroId = 3
)

$login = Invoke-RestMethod -Method Post -Uri "$BaseUrl/auth/login" -ContentType "application/json" `
    -Body '{"usuario":"recepcion","contrasena":"Recepcion123*"}'
$token = $login.token
$hoy = (Invoke-RestMethod -Uri "$BaseUrl/actuator/info").reloj.hoy
$dia = ([datetime]::ParseExact($hoy, "yyyy-MM-dd", $null)).AddDays(2).ToString("yyyy-MM-dd")
$body = "{`"miembroId`":$MiembroId,`"salaId`":$SalaId,`"inicio`":`"${dia}T15:00:00`",`"fin`":`"${dia}T16:00:00`",`"asistentes`":1}"

$enviar = {
    param($url, $token, $body)
    try {
        $r = Invoke-WebRequest -Method Post -Uri "$url/api/reservas" -ContentType "application/json" `
            -Headers @{ Authorization = "Bearer $token" } -Body $body -UseBasicParsing
        "$($r.StatusCode) $($r.Content)"
    } catch {
        $resp = $_.Exception.Response
        $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
        "$([int]$resp.StatusCode) $($reader.ReadToEnd())"
    }
}

$a = Start-Job -ScriptBlock $enviar -ArgumentList $BaseUrl, $token, $body
$b = Start-Job -ScriptBlock $enviar -ArgumentList $BaseUrl, $token, $body
Wait-Job $a, $b | Out-Null
"Solicitud A: $(Receive-Job $a)"
"Solicitud B: $(Receive-Job $b)"
Remove-Job $a, $b
