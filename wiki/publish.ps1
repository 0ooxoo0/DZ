<#
.SYNOPSIS
    Публикует страницы из папки wiki/ в GitHub Wiki проекта.
.DESCRIPTION
    GitHub создаёт репозиторий вики только после того, как первая страница
    создана через веб-интерфейс. Поэтому порядок такой:
      1. открыть https://github.com/0ooxoo0/DZ/wiki
      2. нажать "Create the first page", вставить любой текст и сохранить
      3. запустить этот скрипт из корня проекта
    Скрипт клонирует вики, копирует туда все .md из папки wiki/ и пушит.
#>
$ErrorActionPreference = 'Stop'

$repoUrl = 'https://github.com/0ooxoo0/DZ.wiki.git'
$workDir = Join-Path $env:TEMP 'dz-wiki-publish'
$sourceDir = Join-Path $PSScriptRoot '.'

Write-Host "Клонирую вики..."
Remove-Item -Recurse -Force $workDir -ErrorAction SilentlyContinue
git clone $repoUrl $workDir
if ($LASTEXITCODE -ne 0) {
    throw "Не удалось склонировать $repoUrl. Сначала создайте первую страницу в веб-интерфейсе."
}

Write-Host "Копирую страницы..."
Copy-Item (Join-Path $sourceDir '*.md') $workDir -Force

Push-Location $workDir
try {
    git add -A
    git -c user.name='Dmitriy' -c user.email='d.sherin@list.ru' commit -m 'Добавить документацию проекта'
    git push origin HEAD
    if ($LASTEXITCODE -ne 0) { throw "Не удалось запушить вики" }
} finally {
    Pop-Location
}

Write-Host "Готово: https://github.com/0ooxoo0/DZ/wiki"
