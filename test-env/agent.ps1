# Sends commands to the test client's agent and prints the new agent log lines.
# Usage: test-env\agent.ps1 [-Wait 3] 'look 5.5 201.5 5' 'wait 5' 'use' 'wait 10' 'screen'
# Commands: wait N | echo T | chat T | cmd T | look X Y Z | sneak on|off | use | hit | screen | gui | block X Y Z | shot | closegui | quit
param([int]$Wait = 3, [Parameter(ValueFromRemainingArguments)][string[]]$Commands)
$dir = Join-Path $PSScriptRoot 'client\agent'
$log = Join-Path $dir 'agent.log'
$before = if (Test-Path $log) { @(Get-Content $log -ErrorAction SilentlyContinue).Count } else { 0 }
Add-Content (Join-Path $dir 'cmd.txt') $Commands
Start-Sleep $Wait
@(Get-Content $log -ErrorAction SilentlyContinue) | Select-Object -Skip $before

