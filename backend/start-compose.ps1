$ErrorActionPreference = "Stop"

# Определяем корневую папку проекта
$projectRoot = Split-Path -Parent $PSScriptRoot

# Получаем пути к конфигурационным файлам
$envFile = Join-Path $projectRoot ".env"
$composeFile = Join-Path $PSScriptRoot "docker-compose.yml"

# Проверяем наличие .env
if (-not (Test-Path $envFile)) {
    throw "Файл .env не найден в корне проекта. Создайте его из .env.example."
}

# Запускаем Docker Compose
docker compose `
    --env-file $envFile `
    -f $composeFile `
    up -d --build --wait

if ($LASTEXITCODE -ne 0) {
    throw "Не удалось запустить Docker Compose."
}

Write-Host ""
Write-Host "Fitness Club Backend запущен!" -ForegroundColor Green
Write-Host "Backend: http://localhost:8080"
Write-Host "PostgreSQL: localhost:55432"
