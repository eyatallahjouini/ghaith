# Demarre la base PostgreSQL dediee a Ghaith (port 5433, donnees dans database\pgdata).
# Appele automatiquement par demarrer-web.ps1 et demarrer-stats.ps1.
$racine = Split-Path -Parent $PSScriptRoot
$bin = "E:\Program Files (x86)\PostgreSQL\bin"
$data = "$racine\database\pgdata"
$enRoute = Get-NetTCPConnection -LocalPort 5433 -State Listen -ErrorAction SilentlyContinue
if ($enRoute) {
    Write-Host "Base PostgreSQL Ghaith deja demarree (port 5433)." -ForegroundColor Green
    return
}
Write-Host "Demarrage de la base PostgreSQL Ghaith (port 5433)..." -ForegroundColor Cyan
Start-Process -FilePath "$bin\pg_ctl.exe" -ArgumentList @('-D', "`"$data`"", '-o', '"-p 5433"', '-l', "`"$racine\database\postgres.log`"", 'start') -WindowStyle Hidden
for ($i = 0; $i -lt 20; $i++) {
    Start-Sleep -Seconds 1
    if (Get-NetTCPConnection -LocalPort 5433 -State Listen -ErrorAction SilentlyContinue) {
        Write-Host "Base prete." -ForegroundColor Green
        return
    }
}
Write-Host "La base ne demarre pas : voir database\postgres.log" -ForegroundColor Red
