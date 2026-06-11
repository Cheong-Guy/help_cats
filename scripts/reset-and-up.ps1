$ErrorActionPreference = "Stop"

Write-Host "[1/3] Stopping and removing old containers/volumes..."
docker compose down -v

Write-Host "[2/4] Packaging backend jar..."
Push-Location .\backend
mvn -q -DskipTests package
Pop-Location

Write-Host "[3/4] Building and starting all services..."
docker compose up -d --build

Write-Host "[4/4] Current service status:"
docker compose ps

Write-Host "Done. Frontend: http://localhost:5173  Backend: http://localhost:8080/api"
