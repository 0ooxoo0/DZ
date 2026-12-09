<#
.SYNOPSIS
    Публикует страницы из папки wiki/ в GitHub Wiki.
.DESCRIPTION
    Репозиторий вики создаётся только после первой страницы,
    созданной через интерфейс GitHub. Поэтому сначала:
      1. Откройте https://github.com/0ooxoo0/DZ/wiki
      2. Нажмите "Create the first page", вставьте любой текст, сохраните.
      3. Запустите этот скрипт.
#>
$ErrorActionPreference = 'Stop'
$repo = 'https://github.com/0ooxoo0/DZ.wiki.git'
$tmp = Join-Path $env:TEMP 'dz-wiki-publish'
Remove-Item -Recurse -Force $tmp -ErrorAction SilentlyContinue

git clone $repo $tmp
Copy-Item (Join-Path $PSScriptRoot '*.md') $tmp -Force
Push-Location $tmp
try {
    git add -A
    git -c user.name='Dmitriy' -c user.email='d.sherin@list.ru' commit -m 'Добавить документацию проекта'
    git push origin HEAD
} finally {
    Pop-Location
}
Write-Host 'Готово: https://github.com/0ooxoo0/DZ/wiki'
