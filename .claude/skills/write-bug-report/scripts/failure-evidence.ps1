<#
.SYNOPSIS
  Lists the failed/broken tests of the latest run with their evidence, or checks the finished bug reports.

.DESCRIPTION
  Default: matches target/allure-results with target/evidence, copies the evidence to
  <OutDir>/evidence/<bug id or UNTRIAGED>/ and writes the list to -Json. Exit 0 = every failure has a
  screenshot, 3 = some evidence is missing (rerun those tests), 2 = no results.
  -Check: verifies that every test in -Json is named in a report, every evidence link resolves and no
  evidence file is unused. Exit 0 = OK, 1 = problems. It never deletes anything.
#>
param(
    [string]$ProjectDir = (Get-Location).Path,
    [string]$OutDir = 'bug-reports\demoblaze',
    [string]$Json = 'target\bug-report-failures.json',
    [switch]$Check
)
$ErrorActionPreference = 'Stop'
function Resolve-InProject([string]$p) { if ([IO.Path]::IsPathRooted($p)) { $p } else { Join-Path $ProjectDir $p } }
$out = Resolve-InProject $OutDir
$jsonPath = Resolve-InProject $Json

if ($Check) {
    $problems = @()
    $reports = @(Get-ChildItem $out -Filter '*.md' -File)
    $all = ($reports | ForEach-Object { Get-Content $_.FullName -Raw -Encoding UTF8 }) -join "`n"
    $failures = Get-Content $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($f in $failures) {
        if (-not $all.Contains($f.test)) { $problems += "NOT REPORTED: $($f.test)" }
        foreach ($e in @($f.screenshot, $f.video)) {
            if ($e -and -not $all.Contains($e)) { $problems += "EVIDENCE NOT LINKED: $e" }
        }
    }
    foreach ($m in [regex]::Matches($all, '\]\((evidence/[^)]+)\)')) {
        if (-not (Test-Path -LiteralPath (Join-Path $out $m.Groups[1].Value))) { $problems += "BROKEN LINK: $($m.Groups[1].Value)" }
    }
    $evidenceRoot = Join-Path $out 'evidence'
    if (Test-Path $evidenceRoot) {
        foreach ($file in Get-ChildItem $evidenceRoot -Recurse -File) {
            $rel = 'evidence/' + $file.FullName.Substring($evidenceRoot.Length + 1).Replace('\', '/')
            if (-not $all.Contains($rel)) { $problems += "UNUSED FILE: $rel" }
        }
    }
    $problems | Sort-Object -Unique | Write-Output
    if ($problems) { exit 1 }
    Write-Output "OK: $(@($failures).Count) failures reported in $($reports.Count) files, all evidence linked."
    exit 0
}

$resultFiles = @(Get-ChildItem (Join-Path $ProjectDir 'target\allure-results') -Filter '*-result.json' -ErrorAction SilentlyContinue)
if (-not $resultFiles) { Write-Output 'NO RESULTS: run the tests first.'; exit 2 }

# Evidence folders: test name, end time and parameters from test.txt
$evidence = @()
$evidenceDir = Join-Path $ProjectDir 'target\evidence'
if (Test-Path $evidenceDir) {
    $evidence = @(Get-ChildItem $evidenceDir -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'test.txt') } | ForEach-Object {
        $lines = @(Get-Content (Join-Path $_.FullName 'test.txt') -Encoding UTF8)
        [pscustomobject]@{ Dir = $_.FullName; Test = $lines[0]; Time = [long]$lines[1]; Used = $false
            Params = (@($lines | Select-Object -Skip 2) | Sort-Object) -join '|' }
    })
}

$bad = foreach ($file in $resultFiles) {
    $r = Get-Content $file.FullName -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($r.status -in 'failed', 'broken') { $r }
}
$counts = @{}
$missing = @()
$list = foreach ($r in @($bad | Sort-Object fullName, start)) {
    $values = @($r.parameters | Where-Object { $_ } | Sort-Object name | ForEach-Object { "$($_.value)" -replace '[\r\n]+', ' ' })
    $key = ($values | Sort-Object) -join '|'
    # Same test and parameters, saved within 60 s of the failure
    $match = $evidence | Where-Object { -not $_.Used -and $_.Test -eq $r.fullName -and $_.Params -eq $key -and [math]::Abs($_.Time - $r.stop) -lt 60000 } |
        Sort-Object { [math]::Abs($_.Time - $r.stop) } | Select-Object -First 1

    $bugId = [regex]::Match("$($r.name) $($r.description)", 'BUG_[A-Z]+_\d+').Value
    $folder = if ($bugId) { $bugId } else { 'UNTRIAGED' }
    $counts[$r.fullName] = 1 + [int]$counts[$r.fullName]
    $base = "$($r.fullName)-$($counts[$r.fullName])"
    $links = @{ png = $null; webm = $null }
    if ($match) {
        $match.Used = $true
        foreach ($pair in @(@('screenshot.png', 'png'), @('video.webm', 'webm'))) {
            $source = Join-Path $match.Dir $pair[0]
            if (Test-Path $source) {
                $target = Join-Path $out "evidence\$folder"
                New-Item -ItemType Directory -Force $target | Out-Null
                Copy-Item $source (Join-Path $target "$base.$($pair[1])") -Force
                $links[$pair[1]] = "evidence/$folder/$base.$($pair[1])"
            }
        }
    }
    if (-not $links.png) { $missing += $r.fullName }

    # First project frame, and the TC_ ids in the Javadoc above the test method
    $frame = ("$($r.statusDetails.trace)" -split "`r?`n") | Where-Object { $_ -match '^\s*at (pages\.|utils\.|\w+Tests\.)' } | Select-Object -First 1
    $class, $method = $r.fullName -split '\.', 2
    $cases = ''
    $source = Join-Path $ProjectDir "src\test\java\$class.java"
    if (Test-Path $source) {
        $code = Get-Content $source -Raw -Encoding UTF8
        $at = $code.IndexOf(" $method(")
        if ($at -gt 0) {
            $doc = $code.LastIndexOf('/**', $at)
            if ($doc -ge 0) { $cases = ([regex]::Matches($code.Substring($doc, $at - $doc), 'TC_[A-Z0-9_]+') | ForEach-Object Value | Select-Object -Unique) -join ', ' }
        }
    }
    [pscustomobject]@{
        # Lambda parameters are only memory addresses, different in every run
        test = $r.fullName; params = @($values | Where-Object { $_ -notmatch '\$\$Lambda' }); status = $r.status; bugId = $bugId; name = $r.name; testCases = $cases
        failedAt = [DateTimeOffset]::FromUnixTimeMilliseconds([long]$r.stop).LocalDateTime.ToString('yyyy-MM-dd HH:mm:ss')
        error = "$($r.statusDetails.message)"; location = "$frame".Trim() -replace '^at ', ''
        screenshot = $links.png; video = $links.webm
    }
}
$list = @($list | Where-Object { $_ })
ConvertTo-Json -InputObject $list -Depth 5 | Out-File $jsonPath -Encoding utf8

Write-Output "Failures: $($list.Count) | with screenshot: $(@($list | Where-Object screenshot).Count) | with video: $(@($list | Where-Object video).Count)"
Write-Output "Details : $jsonPath"
foreach ($g in $list | Group-Object bugId | Sort-Object Name) {
    $label = if ($g.Name) { $g.Name } else { 'UNTRIAGED (no known bug id)' }
    Write-Output "$label"
    foreach ($f in $g.Group) { Write-Output "  [$($f.status)] $($f.test) ($($f.params -join ', ')) $($f.testCases)" }
}
if ($missing) {
    $filter = ($missing | Select-Object -Unique | Group-Object { ($_ -split '\.')[0] } | ForEach-Object {
        $_.Name + '#' + (($_.Group | ForEach-Object { ($_ -split '\.', 2)[1] }) -join '+') }) -join ','
    Write-Output "EVIDENCE MISSING for $($missing.Count) failure(s). Rerun them with:"
    Write-Output "  mvn test `"-Dvideo=true`" `"-Dtest=$filter`""
    exit 3
}
exit 0
