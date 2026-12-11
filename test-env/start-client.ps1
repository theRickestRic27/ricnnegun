# Starts the test client (visible window) and connects it to the test server on localhost:25565 as "Tester".
# The server must be running (test-env\start-server.ps1). Output: client\client.log, agent results: client\agent\agent.log
# Launch detached:
#   Start-Process powershell -WindowStyle Hidden -ArgumentList '-NoProfile','-ExecutionPolicy','Bypass','-File','<this file>'
param([string]$User = 'Tester', [string]$Server = 'localhost:25591', [switch]$Show, [string]$World = '', [string]$Client = 'client', [int]$Width = 854, [int]$Height = 480)
$here = $PSScriptRoot
$client = "$here\$Client"
$jdk = 'C:\Users\ric\.jdks\jdk-25.0.5.1+2'
$shared = 'c:\Users\ric\Documents\dev\minecraft_mods\26.3\rics_litematica_cannon\test-env\client'
$index = (Get-Content "$shared\asset-index.txt" -Raw).Trim()
$main = (Get-Content "$shared\main-class.txt" -Raw).Trim()
Remove-Item "$client\agent\agent.log", "$client\agent\cmd.txt" -ErrorAction SilentlyContinue
$uuid = [guid]::new((([Security.Cryptography.MD5]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes("OfflinePlayer:$User"))))).ToString()
$jvmArgs = @(
    '-Xmx3G', '-XX:StackShadowPages=32', '--enable-native-access=ALL-UNNAMED', '--add-exports', 'java.base/jdk.internal.misc=ALL-UNNAMED',
    "-Djava.library.path=$client\natives\java", "-Djna.tmpdir=$client\natives\jna", "-Dorg.lwjgl.system.SharedLibraryExtractPath=$client\natives\lwjgl",
    "-Dio.netty.native.workdir=$client\natives\netty",
    '-cp', "$shared\libs\*", $main,
    '--username', $User, '--version', '26.3', '--gameDir', $client, '--assetsDir', "$shared\assets", '--assetIndex', $index,
    '--uuid', $uuid, '--accessToken', '0', '--clientId', '0', '--xuid', '0', '--versionType', 'release',
    '--width', "$Width", '--height', "$Height"
)
$jvmArgs += if ($World) { @('--quickPlaySingleplayer', $World) } else { @('--quickPlayMultiplayer', $Server) }
# Headless-style: the game still needs an OpenGL window, but it is hidden as soon as it appears (no taskbar entry, no focus).
# Pass -Show to keep it visible for debugging.
Add-Type -Namespace Win -Name User32 -MemberDefinition '[DllImport("user32.dll")] public static extern bool ShowWindow(System.IntPtr h, int cmd);'
$p = Start-Process "$jdk\bin\java.exe" -ArgumentList $jvmArgs -PassThru -WindowStyle Hidden -RedirectStandardOutput "$client\client.log" -RedirectStandardError "$client\client.err.log"
$hidden = $false
while (-not $p.HasExited) {
    if (-not $hidden -and -not $Show) {
        $p.Refresh()
        if ($p.MainWindowHandle -ne [IntPtr]::Zero) { [Win.User32]::ShowWindow($p.MainWindowHandle, 0) | Out-Null; $hidden = $true }
    }
    Start-Sleep -Milliseconds 200
}


