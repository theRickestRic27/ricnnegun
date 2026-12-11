# Runs the dev test server (gradlew runServer, port 25591, offline) and forwards every line appended to run\cmd.txt to its console.
# Output goes to run\console.log. Launch detached: Start-Process powershell -WindowStyle Hidden -ArgumentList '-NoProfile','-ExecutionPolicy','Bypass','-File','<this file>'
# Stop it with: test-env\send.ps1 stop
$proj = Join-Path (Split-Path $PSScriptRoot -Parent) 'rics_rinnegan_swap'
$jdk = 'C:\Users\ric\.jdks\jdk-25.0.5.1+2'
$env:JAVA_HOME = $jdk; $env:Path = "$jdk\bin;$env:Path"
$run = Join-Path $proj 'run'
$psi = New-Object Diagnostics.ProcessStartInfo
$psi.FileName = 'cmd.exe'
$psi.Arguments = '/c gradlew.bat runServer --console=plain > run\console.log 2>&1'
$psi.WorkingDirectory = $proj
$psi.RedirectStandardInput = $true
$psi.UseShellExecute = $false
$p = [Diagnostics.Process]::Start($psi)
$cmd = Join-Path $run 'cmd.txt'
Remove-Item $cmd -ErrorAction SilentlyContinue
while (-not $p.HasExited) {
    if (Test-Path $cmd) {
        $lines = Get-Content $cmd
        Remove-Item $cmd
        foreach ($l in $lines) { $p.StandardInput.WriteLine($l); $p.StandardInput.Flush(); Start-Sleep -Milliseconds 150 }
    }
    Start-Sleep -Milliseconds 200
}