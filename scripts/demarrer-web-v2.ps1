# Ghaith v2 (nouvelle interface animee) : compile ghaith-web-v2, le deploie dans Tomcat a cote de la v1 et demarre Tomcat.
# La v1 reste disponible sur /ghaith, la v2 sur /ghaith-v2 (meme base de donnees).
# Utilisation : .\scripts\demarrer-web-v2.ps1
$ErrorActionPreference = "Stop"
$racine = Split-Path -Parent $PSScriptRoot
$tomcat = if ($env:CATALINA_HOME) { $env:CATALINA_HOME } else { "E:\outils jee\apache-tomcat-10.1.61" }

& "$PSScriptRoot\demarrer-base.ps1"

Write-Host "1/3 Compilation de la v2 (mvn package)..." -ForegroundColor Cyan
Push-Location "$racine\ghaith-web-v2"
mvn -q -B clean package -DskipTests
Pop-Location

Write-Host "2/3 Deploiement dans $tomcat\webapps ..." -ForegroundColor Cyan
& "$tomcat\bin\shutdown.bat" 2>$null | Out-Null
Start-Sleep -Seconds 3
Remove-Item "$tomcat\webapps\ghaith-v2" -Recurse -Force -ErrorAction SilentlyContinue
# Pages JSP deja compilees par Tomcat : a effacer, sinon l'ancienne version reste affichee
Remove-Item "$tomcat\work\Catalina\localhost\ghaith-v2" -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item "$racine\ghaith-web-v2\target\ghaith-v2.war" "$tomcat\webapps\ghaith-v2.war" -Force

Write-Host "3/3 Demarrage de Tomcat..." -ForegroundColor Cyan
$env:CATALINA_HOME = $tomcat
& "$tomcat\bin\startup.bat"
Write-Host ""
Write-Host "Nouvelle interface : http://localhost:8080/ghaith-v2  (attendre ~15 s)" -ForegroundColor Green
Write-Host "Ancienne interface : http://localhost:8080/ghaith (si ghaith.war est deja deploye)" -ForegroundColor Green
