-- Remet la base Ghaith a zero : toutes les tables sont supprimees.
-- Au prochain demarrage de Tomcat, Hibernate recree les tables et l'application
-- recharge automatiquement les donnees de demonstration.
--
-- Utilisation (PowerShell) :
--   $env:PGPASSWORD='ghaith'; & 'E:\Program Files (x86)\PostgreSQL\bin\psql.exe' -U ghaith -h localhost -p 5433 -d ghaith -f database\reset.sql

DROP TABLE IF EXISTS historique, notification, photo, mission, demande, don, beneficiaire, association_partenaire, vehicule, utilisateur CASCADE;
