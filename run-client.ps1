param(
    [Parameter(Mandatory = $true, Position = 0)]
    [string] $Version,
    [ValidateSet('auto', 'forge', 'neoforge', 'fabric')]
    [string] $Loader = 'auto',
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleArgs
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot

function Read-Properties([string] $Path) {
    $result = @{}
    foreach ($line in (Get-Content -LiteralPath $Path)) {
        $parts = $line.Trim().Split('=', 2)
        if ($parts.Length -eq 2 -and -not $parts[0].StartsWith('#')) {
            $result[$parts[0].Trim()] = $parts[1].Trim()
        }
    }
    return $result
}

# Read the same target registry as the family settings.gradle.kts files.
$registry = Read-Properties (Join-Path $root 'build-config/targets.properties')
$generations = Read-Properties (Join-Path $root 'build-config/generations.properties')
$targets = @($registry['targets'].Split(',') | ForEach-Object { $_.Trim() })
$matchingTargets = @($targets | Where-Object { $registry["target.$_.minecraft_version"] -eq $Version })
if ($Loader -eq 'auto') {
    $preferred = @($matchingTargets | Where-Object { $registry["target.$_.source.platform"] -ne 'fabric' })
    if ($preferred.Count -gt 0) { $matchingTargets = $preferred }
} else {
    $matchingTargets = @($matchingTargets | Where-Object { $registry["target.$_.source.platform"] -eq $Loader })
}
if ($matchingTargets.Count -ne 1) {
    throw "Unknown or ambiguous client target: $Version / $Loader. Supported: $($targets -join ', ')"
}
$target = $matchingTargets[0]
$generation = $registry["target.$target.build.generation"]
$gameJava = [int]$registry["target.$target.java_version"]
$buildRoot = Join-Path $root $generations["generation.$generation.root"]
$runDirectory = Join-Path $root "run/$generation/$target"
$task = ":${target}:runClient"

function Get-JdkHome([int] $Major) {
    # Prefer explicit homes, then installed JDKs. Never select a JRE or an IDE
    # runtime just because it has java.exe; Gradle must also be able to compile.
    $homes = @(
        [Environment]::GetEnvironmentVariable("JAVA_HOME_${Major}_X64"),
        [Environment]::GetEnvironmentVariable("JAVA_HOME_${Major}"),
        $env:JAVA_HOME
    )
    foreach ($java in @(Get-Command java.exe -All -ErrorAction SilentlyContinue)) {
        if ($java.Source) { $homes += Split-Path (Split-Path $java.Source -Parent) -Parent }
    }
    $directories = @()
    if ($env:USERPROFILE) {
        $directories += (Join-Path $env:USERPROFILE '.jdks'), (Join-Path $env:USERPROFILE '.gradle/jdks'), (Join-Path $env:USERPROFILE 'scoop/apps')
    }
    if ($env:LOCALAPPDATA) {
        $directories += (Join-Path $env:LOCALAPPDATA 'Programs/Eclipse Adoptium'), (Join-Path $env:LOCALAPPDATA 'Programs/Java')
    }
    if ($env:GRADLE_USER_HOME) { $directories += Join-Path $env:GRADLE_USER_HOME 'jdks' }
    if ($env:ProgramFiles) {
        foreach ($vendor in @('Java', 'Eclipse Adoptium', 'Microsoft', 'Amazon Corretto', 'BellSoft', 'Zulu', 'Semeru', 'OpenJDK')) {
            $directories += Join-Path $env:ProgramFiles $vendor
        }
    }
    foreach ($dir in $directories) {
        if (Test-Path -LiteralPath $dir -PathType Container) {
            foreach ($child in @(Get-ChildItem -LiteralPath $dir -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) {
                $homes += $child.FullName
                if (Test-Path -LiteralPath (Join-Path $child.FullName 'current') -PathType Container) {
                    $homes += Join-Path $child.FullName 'current'
                }
            }
        }
    }
    foreach ($candidateHome in @($homes | Where-Object { $_ } | Select-Object -Unique)) {
        if (-not (Test-Path -LiteralPath (Join-Path $candidateHome 'bin/java.exe') -PathType Leaf)) { continue }
        if (-not (Test-Path -LiteralPath (Join-Path $candidateHome 'bin/javac.exe') -PathType Leaf)) { continue }
        $release = Join-Path $candidateHome 'release'
        if (-not (Test-Path -LiteralPath $release -PathType Leaf)) { continue }
        $versionLine = Get-Content -LiteralPath $release | Where-Object { $_ -match '^JAVA_VERSION=' } | Select-Object -First 1
        if ($versionLine -match '^JAVA_VERSION="(\d+)(?:[.\-+\"]|$)' -and [int]$Matches[1] -eq $Major) {
            return (Resolve-Path -LiteralPath $candidateHome).Path
        }
    }
    return $null
}

$gameHome = Get-JdkHome $gameJava
if (-not $gameHome) { throw "JDK $gameJava not found. Set JAVA_HOME_${gameJava}_X64 to its installation directory." }
$gradleHome = $gameHome
$gradleJava = $gameJava
# The modern Gradle wrapper can run on JDK 25 as in BCCE, while Minecraft
# 1.21.1 still uses JDK 21. Keep the existing Java 21 option when no 25 is installed.
if ($generation -eq '1.21.X') {
    $newerHome = Get-JdkHome 25
    if ($newerHome) { $gradleHome = $newerHome; $gradleJava = 25 }
}

$originalDirectory = Join-Path $runDirectory 'ic2-original'
New-Item -ItemType Directory -Force -Path $originalDirectory | Out-Null
$archives = @(Get-ChildItem -LiteralPath $originalDirectory -File | Where-Object { $_.Extension -in @('.jar', '.zip') })
if ($archives.Count -eq 0) {
    throw "Missing original IC2 archive. Place industrialcraft-2-2.8.222-ex112.jar (or the supported ZIP) in '$originalDirectory', not in mods/. Then run again."
}

$oldJavaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'Process')
$oldPath = [Environment]::GetEnvironmentVariable('PATH', 'Process')
$toolchainPaths = @($gameHome, $gradleHome) | Select-Object -Unique
$result = 1
Write-Host "==> Running IC2 Modern Adapter $target"
Write-Host "==> Gradle task: $task"
Write-Host "==> Gradle JVM: Java $gradleJava ($gradleHome)"
Write-Host "==> Minecraft/compiler: Java $gameJava ($gameHome)"
Write-Host "==> Game directory: $runDirectory"
try {
    $env:JAVA_HOME = $gradleHome
    $env:PATH = (Join-Path $gradleHome 'bin') + [IO.Path]::PathSeparator + $oldPath
    Push-Location -LiteralPath $buildRoot
    try {
        & .\gradlew.bat $task "-Porg.gradle.java.installations.paths=$($toolchainPaths -join ',')" @GradleArgs
        $result = $LASTEXITCODE
    } finally { Pop-Location }
} finally {
    [Environment]::SetEnvironmentVariable('JAVA_HOME', $oldJavaHome, 'Process')
    [Environment]::SetEnvironmentVariable('PATH', $oldPath, 'Process')
}
exit $result
