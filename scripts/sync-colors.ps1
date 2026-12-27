param([switch]$Check)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$source = Join-Path $root 'designsystem/tokens/colors.css'
$target = Join-Path $root 'designsystem/src/main/res/values/colors.xml'
$css = [System.IO.File]::ReadAllText($source)
$matches = [regex]::Matches($css, '(?m)^\s*--([a-z][a-z0-9-]*):\s*(#[0-9A-Fa-f]{6});\s*$')
if ($matches.Count -eq 0) { throw 'Nenhuma cor encontrada em colors.css.' }

$names = @{}
$lines = @(
    '<?xml version="1.0" encoding="utf-8"?>'
    '<!-- Generated from designsystem/tokens/colors.css. Run scripts/sync-colors.ps1. -->'
    '<resources>'
)
foreach ($match in $matches) {
    $name = 'ds_' + $match.Groups[1].Value.Replace('-', '_')
    if ($names.ContainsKey($name)) { throw "Nome duplicado: $name" }
    $names[$name] = $true
    $color = $match.Groups[2].Value.ToUpperInvariant()
    $lines += "    <color name=`"$name`">$color</color>"
}
$lines += '</resources>'
$xml = ($lines -join "`n") + "`n"
if ($Check) {
    $existing = [System.IO.File]::ReadAllText($target).Replace("`r`n", "`n")
    if ($existing -cne $xml) { throw 'colors.xml está desatualizado. Execute scripts/sync-colors.ps1.' }
} else {
    [System.IO.File]::WriteAllText($target, $xml, [System.Text.UTF8Encoding]::new($false))
}
