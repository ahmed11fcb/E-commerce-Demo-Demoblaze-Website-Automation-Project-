<#
.SYNOPSIS
  Checks that the Allure report of the latest run exists and prints its summary.

.DESCRIPTION
  Reads target/allure-report/summary.json (written by allure-maven) and the raw
  results in target/allure-results, then prints:
    - whether index.html exists and was built after -Since (the run start),
    - total / passed / failed / broken / skipped counts,
    - every failed or broken test with the first line of its error.
  Exit code: 0 = report OK, 2 = report missing or stale (regenerate it).

.EXAMPLE
  $start = Get-Date; mvn test -Dheadless=true; .\.claude\skills\allure-report\scripts\allure-summary.ps1 -Since $start
#>
param(
    [string]$ProjectDir = (Get-Location).Path,
    [Nullable[datetime]]$Since = $null
)

$reportDir  = Join-Path $ProjectDir 'target\allure-report'
$resultsDir = Join-Path $ProjectDir 'target\allure-results'
$index      = Join-Path $reportDir 'index.html'
$summary    = Join-Path $reportDir 'summary.json'

if (-not (Test-Path $index) -or -not (Test-Path $summary)) {
    Write-Output "REPORT MISSING: $index"
    Write-Output "Regenerate it from the existing results with: mvn allure:report"
    exit 2
}

$built = (Get-Item $index).LastWriteTime
if ($Since -and $built -lt $Since) {
    Write-Output "REPORT STALE: index.html was built $built, before this run started ($Since)."
    Write-Output "Regenerate it from the existing results with: mvn allure:report"
    exit 2
}

$s = (Get-Content $summary -Raw -Encoding UTF8 | ConvertFrom-Json).stats
$durationSec = [math]::Round(((Get-Content $summary -Raw -Encoding UTF8 | ConvertFrom-Json).duration) / 1000)

Write-Output "Allure report : $index"
Write-Output "Built at      : $built"
Write-Output ("Totals        : total {0} | passed {1} | failed {2} | broken {3} | skipped {4} | unknown {5}" -f `
    $s.total, $s.passed, $s.failed, $s.broken, $s.skipped, $s.unknown)
Write-Output "Duration      : $durationSec s"

if (Test-Path $resultsDir) {
    $bad = Get-ChildItem $resultsDir -Filter '*-result.json' | ForEach-Object {
        $r = Get-Content $_.FullName -Raw -Encoding UTF8 | ConvertFrom-Json
        if ($r.status -eq 'failed' -or $r.status -eq 'broken') { $r }
    }
    if ($bad) {
        Write-Output ""
        Write-Output "Failed / broken tests:"
        foreach ($r in ($bad | Sort-Object fullName)) {
            $msg = ''
            if ($r.statusDetails -and $r.statusDetails.message) {
                $msg = ($r.statusDetails.message -split "`r?`n")[0]
                if ($msg.Length -gt 160) { $msg = $msg.Substring(0, 160) + '...' }
            }
            $where = ''
            if ($r.statusDetails -and $r.statusDetails.trace) {
                # First stack frame inside the project's own code (pages.*, utils.*, or a *Tests class)
                $frame = ($r.statusDetails.trace -split "`r?`n") |
                    Where-Object { $_ -match '^\s*at (pages\.|utils\.|\w+Tests\.)' } |
                    Select-Object -First 1
                if ($frame) { $where = ' @ ' + $frame.Trim().Substring(3) }
            }
            $desc = ''
            if ($r.description) { $desc = " [$($r.description)]" }
            Write-Output ("  [{0}] {1}{2}" -f $r.status.ToUpper(), $r.fullName, $desc)
            if ($msg)   { Write-Output "      $msg" }
            if ($where) { Write-Output "      $where" }
        }
    }
}
exit 0
