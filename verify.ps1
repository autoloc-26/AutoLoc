# Verification script for Requetes Metier implementation

Write-Host "============================================"
Write-Host "  Verification Requetes Metier - AutoLoc"
Write-Host "============================================"
Write-Host ""

$total = 0
$passed = 0

# Check Repositories
Write-Host "1. REPOSITORIES" -ForegroundColor Yellow
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\repository\IContratRepository.java") { Write-Host "OK IContratRepository" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING IContratRepository" -ForegroundColor Red }
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\repository\IReservationRepository.java") { Write-Host "OK IReservationRepository" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING IReservationRepository" -ForegroundColor Red }
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\repository\IAgenceRepository.java") { Write-Host "OK IAgenceRepository" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING IAgenceRepository" -ForegroundColor Red }
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\repository\IVehiculeRepository.java") { Write-Host "OK IVehiculeRepository" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING IVehiculeRepository" -ForegroundColor Red }

Write-Host ""
Write-Host "2. DTOs" -ForegroundColor Yellow
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\dto\ChiffreAffairesAgenceDTO.java") { Write-Host "OK ChiffreAffairesAgenceDTO" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING ChiffreAffairesAgenceDTO" -ForegroundColor Red }
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\dto\TopClientDTO.java") { Write-Host "OK TopClientDTO" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING TopClientDTO" -ForegroundColor Red }

Write-Host ""
Write-Host "3. SERVICES" -ForegroundColor Yellow
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\services\IRequetesMetierService.java") { Write-Host "OK IRequetesMetierService" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING IRequetesMetierService" -ForegroundColor Red }
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\services\RequetesMetierServiceImpl.java") { Write-Host "OK RequetesMetierServiceImpl" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING RequetesMetierServiceImpl" -ForegroundColor Red }

Write-Host ""
Write-Host "4. CONTROLLER" -ForegroundColor Yellow
$total++; if (Test-Path "src\main\java\esprit\tn\autoloc\controller\RequetesMetierController.java") { Write-Host "OK RequetesMetierController" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING RequetesMetierController" -ForegroundColor Red }

Write-Host ""
Write-Host "5. DOCUMENTATION" -ForegroundColor Yellow
$total++; if (Test-Path "README-REQUETES-METIER.md") { Write-Host "OK README-REQUETES-METIER.md" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING README" -ForegroundColor Red }
$total++; if (Test-Path "docs\requetes-metier-documentation.md") { Write-Host "OK Documentation detaillee" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING Documentation" -ForegroundColor Red }
$total++; if (Test-Path "docs\guide-test-captures-ecran.md") { Write-Host "OK Guide de test" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING Guide" -ForegroundColor Red }
$total++; if (Test-Path "docs\sql-queries-generated.md") { Write-Host "OK Documentation SQL" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING SQL doc" -ForegroundColor Red }
$total++; if (Test-Path "docs\tableau-recapitulatif.md") { Write-Host "OK Tableau recapitulatif" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING Tableau" -ForegroundColor Red }
$total++; if (Test-Path "docs\test-data-requetes-metier.sql") { Write-Host "OK Script SQL test" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING SQL script" -ForegroundColor Red }

Write-Host ""
Write-Host "6. POSTMAN" -ForegroundColor Yellow
$total++; if (Test-Path "postman_requetes_metier_collection.json") { Write-Host "OK Collection Postman" -ForegroundColor Green; $passed++ } else { Write-Host "MISSING Postman collection" -ForegroundColor Red }

Write-Host ""
Write-Host "============================================"
Write-Host "  SUMMARY"
Write-Host "============================================"
Write-Host ""
Write-Host "Total checks: $total"
Write-Host "Passed: $passed" -ForegroundColor Green
Write-Host "Failed: $($total - $passed)" -ForegroundColor Red

$percentage = [math]::Round(($passed / $total) * 100, 2)
Write-Host "Success rate: $percentage%" -ForegroundColor Cyan

Write-Host ""
if ($passed -eq $total) {
    Write-Host "SUCCESS! All files are in place." -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:"
    Write-Host "1. Start application: .\mvnw.cmd spring-boot:run"
    Write-Host "2. Insert test data from docs\test-data-requetes-metier.sql"
    Write-Host "3. Open Swagger: http://localhost:8089/autoloc/swagger-ui/index.html"
    Write-Host "4. Import Postman collection"
    Write-Host "5. Test endpoints and capture screenshots"
} else {
    Write-Host "Some files are missing. Check above for details." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "For more information, see README-REQUETES-METIER.md"
Write-Host ""
