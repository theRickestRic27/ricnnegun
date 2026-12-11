# Sends console commands to the running test server and prints the new log lines.
# Usage: test-env\send.ps1 [-Wait 3] [-Tail 15] 'op Tester' 'rics_rinnegan_swap cooldown'
param([int]$Wait = 3, [int]$Tail = 15, [Parameter(Position = 0, ValueFromRemainingArguments)][string[]]$Commands)
$proj = Join-Path (Split-Path $PSScriptRoot -Parent) 'rics_rinnegan_swap'
$log = Join-Path $proj 'run\console.log'
$before = if (Test-Path $log) { @(Get-Content $log).Count } else { 0 }
Add-Content (Join-Path $proj 'run\cmd.txt') $Commands
Start-Sleep $Wait
@(Get-Content $log) | Select-Object -Skip $before | ForEach-Object { if ($_.Length -gt 200) { $_.Substring(0, 200) + '...' } else { $_ } } | Select-Object -Last $Tail