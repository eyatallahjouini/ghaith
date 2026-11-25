# Demarre le service Spring Boot de statistiques sur http://localhost:8081
# Laisser cette fenetre ouverte pendant la demo (Ctrl+C pour arreter).
$racine = Split-Path -Parent $PSScriptRoot
& "$PSScriptRoot\demarrer-base.ps1"
Set-Location "$racine\ghaith-stats"
mvn -q spring-boot:run
