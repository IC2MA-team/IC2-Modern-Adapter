param(
    [Parameter(Position=0)]
    [ValidateSet("build", "assemble", "buildAndCollect")]
    [string]$Task = "build",
    [switch]$SkipModernTests
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$out = Join-Path $root "build\libs"
function Read-Properties([string]$Path) {
    $result = @{}
    Get-Content -LiteralPath $Path | ForEach-Object {
        $line = $_.Trim()
        if ($line.Length -gt 0 -and -not $line.StartsWith("#")) {
            $parts = $line.Split("=", 2)
            if ($parts.Length -eq 2) { $result[$parts[0].Trim()] = $parts[1].Trim() }
        }
    }
    return $result
}
$generations = Read-Properties (Join-Path $root "build-config/generations.properties")
$registry = Read-Properties (Join-Path $root "build-config/targets.properties")
$common = Read-Properties (Join-Path $root "build-config/common.properties")
$families = $generations["generations"].Split(",") | ForEach-Object { $_.Trim() } | Where-Object { $_ }
$targets = $registry["targets"].Split(",") | ForEach-Object { $_.Trim() } | Where-Object { $_ }
$collector = if ($Task -eq "assemble") { "assembleAndCollect" } else { "buildAndCollect" }

if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item $out -ItemType Directory -Force | Out-Null
foreach ($family in $families) {
    $familyDir = Join-Path $root $generations["generation.$family.root"]
    $familyOut = Join-Path $familyDir "build/libs"
    if (Test-Path $familyOut) { Remove-Item $familyOut -Recurse -Force }
    Write-Host "==> Building $family family"
    Push-Location $familyDir
    try {
        $gradleArgs = @($collector, "--no-daemon")
        if ($SkipModernTests -and $family -eq "1.21.X" -and $Task -ne "assemble") {
            $gradleArgs += @("-x", "test")
        }
        & .\gradlew.bat @gradleArgs
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    } finally { Pop-Location }
    foreach ($target in $targets) {
        if ($registry["target.$target.build.generation"] -ne $family) { continue }
        $jar = "$($common['common.mod.archive_name'])-$($common['common.mod.version'])+$target.jar"
        $artifact = Join-Path $familyDir "build/libs/$jar"
        if (-not (Test-Path -LiteralPath $artifact -PathType Leaf)) { throw "Missing release artifact: $artifact" }
        Copy-Item -LiteralPath $artifact -Destination $out -Force
    }
}
Write-Host "==> Collected artifacts:"
Get-ChildItem $out -Filter "*.jar" -File | Sort-Object Name | ForEach-Object { Write-Host "    $($_.Name)" }
