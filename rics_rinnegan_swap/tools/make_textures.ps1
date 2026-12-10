# Regenerates the two 16x16 item textures: a plain rinnegan and a rinnegan with a ring of nine tomoe.
Add-Type -AssemblyName System.Drawing
$out = Join-Path $PSScriptRoot '..\src\main\resources\assets\rics_rinnegan_swap\textures\item'

function C($hex) { [System.Drawing.ColorTranslator]::FromHtml($hex) }
$outline = C '#2b1146'
$dark    = C '#6a2fa6'
$mid     = C '#9657d6'
$light   = C '#cfa8f2'
$pupil   = C '#1b0a2c'
$gleam   = C '#f3e6ff'
$tomoe   = C '#0e0418'

function New-Eye([bool]$withTomoe) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    for ($y = 0; $y -lt 16; $y++) {
        for ($x = 0; $x -lt 16; $x++) {
            $d = [Math]::Sqrt(($x - 7.5) * ($x - 7.5) + ($y - 7.5) * ($y - 7.5))
            if ($d -gt 7.9) { $bmp.SetPixel($x, $y, [System.Drawing.Color]::Transparent); continue }
            if     ($d -ge 7.0) { $c = $outline }
            elseif ($d -ge 6.0) { $c = $light }
            elseif ($d -ge 5.0) { $c = $dark }
            elseif ($d -ge 4.0) { $c = $mid }
            elseif ($d -ge 3.0) { $c = $dark }
            elseif ($d -ge 2.0) { $c = $light }
            else                { $c = $pupil }
            $bmp.SetPixel($x, $y, $c)
        }
    }
    if ($withTomoe) {
        for ($i = 0; $i -lt 9; $i++) {
            $a = 2 * [Math]::PI * $i / 9 - [Math]::PI / 2
            $px = [int][Math]::Round(7.5 + 4.5 * [Math]::Cos($a))
            $py = [int][Math]::Round(7.5 + 4.5 * [Math]::Sin($a))
            $bmp.SetPixel($px, $py, $tomoe)
        }
    }
    $bmp.SetPixel(4, 4, $gleam)
    $bmp.SetPixel(5, 4, $gleam)
    return $bmp
}

foreach ($spec in @(@('eye', $false), @('overpowered_eye', $true))) {
    $bmp = New-Eye $spec[1]
    $path = [System.IO.Path]::GetFullPath((Join-Path $out ($spec[0] + '.png')))
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    "wrote $path"
}
