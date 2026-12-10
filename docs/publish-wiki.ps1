<#
.SYNOPSIS
    Публикует документацию из docs/ в GitHub Wiki проекта.
.DESCRIPTION
    Источник страниц — папка docs/. Имена файлов переводятся в имена страниц вики.
    GitHub создаёт репозиторий вики только после первой страницы, созданной
    через веб-интерфейс, поэтому порядок такой:
      1. открыть https://github.com/0ooxoo0/DZ/wiki
      2. нажать "Create the first page", сохранить любую страницу
      3. запустить этот скрипт
#>
$ErrorActionPreference = 'Stop'

$repoUrl = 'https://github.com/0ooxoo0/DZ.wiki.git'
$workDir = Join-Path $env:TEMP 'dz-wiki-publish'
$docsDir = Join-Path $PSScriptRoot '..\docs'

$pages = @{
    '00-project-brief.md'   = 'Project-Brief.md'
    '01-requirements.md'    = 'Requirements.md'
    '02-traceability.md'    = 'Traceability.md'
    '03-architecture.md'    = 'Architecture.md'
    '04-activity-diagram.md'= 'Activity-Diagram.md'
    '06-deployment.md'      = 'Deployment.md'
    '07-git-workflow.md'    = 'Git-Workflow.md'
    'wiki-home.md'          = 'Home.md'
}

Write-Host "Клонирую вики..."
Remove-Item -Recurse -Force $workDir -ErrorAction SilentlyContinue
git clone $repoUrl $workDir
if ($LASTEXITCODE -ne 0) {
    throw "Не удалось склонировать вики. Сначала создайте первую страницу в веб-интерфейсе."
}

# страница REST API собирается из OpenAPI-файла
$apiYaml = Get-Content (Join-Path $docsDir '05-api.yaml') -Raw
$apiPage = @"
# REST API

Спецификация OpenAPI 3.0.3. Файл в репозитории: docs/05-api.yaml.

``````yaml
$apiYaml
``````
"@

Write-Host "Копирую страницы из docs..."
foreach ($src in $pages.Keys) {
    Copy-Item (Join-Path $docsDir $src) (Join-Path $workDir $pages[$src]) -Force
}
Set-Content -Path (Join-Path $workDir 'REST-API.md') -Value $apiPage -Encoding UTF8

Push-Location $workDir
try {
    git add -A
    git -c user.name='Dmitriy' -c user.email='d.sherin@list.ru' commit -m 'Обновить документацию проекта'
    git push origin HEAD
    if ($LASTEXITCODE -ne 0) { throw "Не удалось запушить вики" }
} finally {
    Pop-Location
}

Write-Host "Готово: https://github.com/0ooxoo0/DZ/wiki"
