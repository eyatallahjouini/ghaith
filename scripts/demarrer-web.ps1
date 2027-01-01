# Compile l'application web, la deploie dans Tomcat et demarre Tomcat.
# Utilisation : clic droit > Executer avec PowerShell, ou dans un terminal :  .\scripts\demarrer-web.ps1
$ErrorActionPreference = "Stop"
$racine = Split-Path -Parent $PSScriptRoot
$tomcat = if ($env:CATALINA_HOME) { $env:CATALINA_HOME } else { "E:\outils jee\apache-tomcat-10.1.61" }

& "$PSScriptRoot\demarrer-base.ps1"

Write-Host "1/3 Compilation (mvn package)..." -ForegroundColor Cyan
Push-Location "$racine\ghaith-web"
mvn -q -B clean package -DskipTests
Pop-Location

Write-Host "2/3 Deploiement dans $tomcat\webapps ..." -ForegroundColor Cyan
& "$tomcat\bin\shutdown.bat" 2>$null | Out-Null
Start-Sleep -Seconds 3
Remove-Item "$tomcat\webapps\ghaith" -Recurse -Force -ErrorAction SilentlyContinue
# Pages JSP deja compilees par Tomcat : a effacer, sinon l'ancienne version reste affichee
Remove-Item "$tomcat\work\Catalina\localhost\ghaith" -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item "$racine\ghaith-web\target\ghaith.war" "$tomcat\webapps\ghaith.war" -Force

Write-Host "3/3 Demarrage de Tomcat..." -ForegroundColor Cyan
$env:CATALINA_HOME = $tomcat
& "$tomcat\bin\startup.bat"
Write-Host ""
Write-Host "Application : http://localhost:8080/ghaith  (attendre ~15 s au premier demarrage)" -ForegroundColor Green
