param(
    [Parameter(Mandatory=$true)][string]$Mc,
    [string]$ModJar = "",
    [int]$Cycles = 15,
    [int]$Port = 25610,
    [string]$Label = ""
)

$ErrorActionPreference = "Stop"

$rigRoot = "e:\Prochee\Coding\MINECRAFT - TestRig"
$specPath = Join-Path $rigRoot "runner\build\rig\$Mc\launch.json"

$isModded = -not [string]::IsNullOrWhiteSpace($ModJar)
if ($isModded) {
    $ModJar = (Resolve-Path $ModJar).Path
}
if ([string]::IsNullOrWhiteSpace($Label)) {
    $Label = if ($isModded) { "modded" } else { "vanilla-control" }
}

$runDir = Join-Path "e:\Prochee\Coding\MINECRAFT - AllayRegenFix\test\runs" "$Mc-$Label"
if (Test-Path $runDir) {
    Remove-Item -Recurse -Force $runDir
}
New-Item -ItemType Directory -Force -Path $runDir | Out-Null

if (Test-Path $specPath) {
    $spec = Get-Content -Raw $specPath | ConvertFrom-Json
    $javaExe = $spec.server.java
    $cp = ($spec.server.classpath -join ";")
    $mainClass = $spec.server.mainClass
} else {
    # Dynamic fallback for any version not yet in TestRig (e.g. 26.4, 26.4.1, future releases)
    $major = [int]($Mc.Split('.')[0])
    $javaExe = if ($major -ge 26) {
        "C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot\bin\java.exe"
    } else {
        "e:\Prochee\Coding\MINECRAFT - TestRig\.gradle-home\jdks\eclipse_adoptium-21-amd64-windows.2\bin\java.exe"
    }
    $installerJar = "C:\Users\Misha\.gradle\caches\modules-2\files-2.1\net.fabricmc\fabric-installer\1.0.3\a900b27d89d98dd58943dd41525971349576540\fabric-installer-1.0.3-server.jar"
    $propsJar = Join-Path $runDir "server_properties.jar"
    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $fs = [System.IO.File]::Open($propsJar, [System.IO.FileMode]::Create)
    $za = New-Object System.IO.Compression.ZipArchive($fs, [System.IO.Compression.ZipArchiveMode]::Create)
    $entry = $za.CreateEntry("install.properties")
    $sw = New-Object System.IO.StreamWriter($entry.Open(), [System.Text.Encoding]::ASCII)
    $sw.Write("fabric-loader-version=0.19.3`ngame-version=$Mc`n")
    $sw.Dispose(); $za.Dispose(); $fs.Dispose()
    $cp = "$installerJar;$propsJar"
    $mainClass = "net.fabricmc.installer.ServerLauncher"
}

# Reuse cached vanilla server jar/libraries from TestRig if present, else Fabric ServerLauncher downloads once into runDir
$serverCache = Join-Path "e:\Prochee\Coding\MINECRAFT - AllayRegenFix\test\server-cache" $Mc
New-Item -ItemType Directory -Force -Path $serverCache | Out-Null
foreach ($item in @(".fabric", "libraries", "versions")) {
    $cached = Join-Path $serverCache $item
    if (Test-Path $cached) {
        New-Item -ItemType Junction -Path (Join-Path $runDir $item) -Target $cached | Out-Null
    }
}

Set-Content -Path (Join-Path $runDir "eula.txt") -Value "eula=true" -Encoding ASCII
$props = @"
server-port=$Port
online-mode=false
level-type=minecraft\:flat
generator-settings={"layers"\:[{"block"\:"minecraft\:bedrock","height"\:1},{"block"\:"minecraft\:dirt","height"\:2},{"block"\:"minecraft\:grass_block","height"\:1}],"biome"\:"minecraft\:plains"}
spawn-protection=0
pause-when-empty-seconds=0
simulation-distance=4
view-distance=4
max-players=1
motd=AllayRegenFix Test $Mc
enable-command-block=true
spawn-monsters=true
difficulty=normal
spawn-animals=false
spawn-npcs=false
"@
Set-Content -Path (Join-Path $runDir "server.properties") -Value $props -Encoding ASCII

$jvmArgs = @(
    "-Xmx1536M",
    "-Dfabric.noGui=true",
    "-Djava.awt.headless=true",
    "-Doshi.os.windows.hkeyperfdata=false",
    "-Dmixin.debug.verify=true",
    "-Dmixin.checks.interfaces=true"
)
if ($isModded) {
    $jvmArgs += "`"-Dfabric.addMods=$ModJar`""
}
$allArgs = $jvmArgs + @("-cp", "`"$cp`"", $mainClass, "nogui")

$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = $javaExe
$psi.Arguments = ($allArgs -join " ")
$psi.WorkingDirectory = $runDir
$psi.UseShellExecute = $false
$psi.RedirectStandardInput = $true
$psi.RedirectStandardOutput = $true
$psi.RedirectStandardError = $true
$psi.CreateNoWindow = $true

$proc = New-Object System.Diagnostics.Process
$proc.StartInfo = $psi

$outLog = Join-Path $runDir "stdout.log"
$errLog = Join-Path $runDir "stderr.log"

$outBuilder = [System.Collections.Concurrent.ConcurrentQueue[string]]::new()
$errBuilder = [System.Collections.Concurrent.ConcurrentQueue[string]]::new()

$outAction = {
    if ($null -ne $EventArgs.Data) {
        $Event.MessageData.Enqueue($EventArgs.Data)
    }
}
$outSub = Register-ObjectEvent -InputObject $proc -EventName OutputDataReceived -Action $outAction -MessageData $outBuilder
$errSub = Register-ObjectEvent -InputObject $proc -EventName ErrorDataReceived -Action $outAction -MessageData $errBuilder

function Send-Cmd([string]$cmd) {
    $bytes = [System.Text.Encoding]::ASCII.GetBytes("$cmd`n")
    $proc.StandardInput.BaseStream.Write($bytes, 0, $bytes.Length)
    $proc.StandardInput.BaseStream.Flush()
}

function Get-LogLines {
    $arr = $outBuilder.ToArray()
    return $arr
}

function Wait-ForPattern([string]$pattern, [int]$timeoutSec = 90) {
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    while ($sw.Elapsed.TotalSeconds -lt $timeoutSec) {
        if ($proc.HasExited) { return $false }
        foreach ($l in $outBuilder.ToArray()) {
            if ($l -match $pattern) { return $true }
        }
        Start-Sleep -Milliseconds 200
    }
    return $false
}

Write-Output "[$Mc/$Label] Starting headless server ($javaExe)..."
$proc.Start() | Out-Null
$proc.BeginOutputReadLine()
$proc.BeginErrorReadLine()

try {
    if (-not (Wait-ForPattern 'Done \(' 120)) {
        throw "Server failed to reach Done ( within 120s (exited=$($proc.HasExited))"
    }
    Write-Output "[$Mc/$Label] Server ready. Setting up Allay campfire + water + infestation arena..."

    # Freeze daylight/weather cleanly without relying on gamerule names that changed in 1.21.11
    Send-Cmd "time set noon"
    Send-Cmd "weather clear"
    Send-Cmd "forceload add 992 992 1024 1024"
    Start-Sleep -Milliseconds 600

    Send-Cmd "fill 998 -60 998 1014 -56 1002 minecraft:air"
    # Campfire cage (glass ceiling at y=-59 is non-suffocating and keeps 0.6-tall Allay inside campfire at y=-60)
    Send-Cmd "fill 999 -60 999 1001 -58 1001 minecraft:glass"
    Send-Cmd "setblock 1000 -60 1000 minecraft:campfire[lit=true]"
    Send-Cmd 'summon minecraft:allay 1000.5 -59.6 1000.5 {PersistenceRequired:1b,Tags:["campAllay"]}'

    # Water cage (glass ceiling at y=-59 keeps Allay eyes submerged in water at y=-60)
    Send-Cmd "fill 1005 -60 999 1007 -58 1001 minecraft:glass"
    Send-Cmd "setblock 1006 -60 1000 minecraft:water"
    Send-Cmd 'summon minecraft:allay 1006.5 -59.6 1000.5 {PersistenceRequired:1b,Air:-18s,Tags:["waterAllay"]}'

    # Damaged campfire Allay (starts at 10.0 HP: v1.0.1 must gently heal it back up on regular campfire!)
    Send-Cmd "fill 1011 -60 999 1013 -58 1001 minecraft:glass"
    Send-Cmd "setblock 1012 -60 1000 minecraft:campfire[lit=true]"
    Send-Cmd 'summon minecraft:allay 1012.5 -59.6 1000.5 {PersistenceRequired:1b,Health:10.0f,Tags:["recoverAllay"]}'

    # Soul campfire Allay (must STILL die like vanilla - proves zero artificial immortality!)
    Send-Cmd "fill 1017 -60 999 1019 -58 1001 minecraft:glass"
    Send-Cmd "setblock 1018 -60 1000 minecraft:soul_campfire[lit=true]"
    Send-Cmd 'summon minecraft:allay 1018.5 -59.6 1000.5 {PersistenceRequired:1b,Health:10.0f,Tags:["soulAllay"]}'

    # Wait 6s so soulAllay dies (4 HP/s - 2 HP/s = -2 HP/s -> 10 HP dies in 5s) and recoverAllay starts climbing!
    Start-Sleep -Milliseconds 6500

    Send-Cmd "say MARK_BEFORE"
    Send-Cmd "data get entity @e[tag=campAllay,limit=1] Health"
    Send-Cmd "data get entity @e[tag=waterAllay,limit=1] Health"
    Send-Cmd "data get entity @e[tag=recoverAllay,limit=1] Health"
    Send-Cmd "execute if entity @e[tag=soulAllay]"
    Start-Sleep -Milliseconds 300

    Write-Output "[$Mc/$Label] Running $Cycles real chunk unload/reload cycles..."
    for ($c = 1; $c -le $Cycles; $c++) {
        Send-Cmd "forceload remove all"
        # Wait 1.6s so chunk loses ticket and PersistentEntitySectionManager serializes entities to disk
        Start-Sleep -Milliseconds 1600
        Send-Cmd "forceload add 992 992 1024 1024"
        # Short 0.25s (~5 ticks) active window: in vanilla, campfire deals 1 HP on tick 1 while tickCount < 10 -> 0 heal!
        Start-Sleep -Milliseconds 250
    }

    # Final settle (1.2s = 24 ticks)
    Start-Sleep -Milliseconds 1200
    Send-Cmd "say MARK_AFTER"
    Send-Cmd "execute if entity @e[tag=campAllay]"
    Send-Cmd "data get entity @e[tag=campAllay,limit=1] Health"
    Send-Cmd "data get entity @e[tag=recoverAllay,limit=1] Health"
    Send-Cmd "execute if entity @e[tag=waterAllay]"
    Send-Cmd "data get entity @e[tag=waterAllay,limit=1] Health"
    Start-Sleep -Milliseconds 500

    Send-Cmd "stop"
    if (-not $proc.WaitForExit(30000)) {
        $proc.Kill()
        throw "Server did not exit within 30s after stop"
    }
} finally {
    Unregister-Event -SubscriptionId $outSub.Id -ErrorAction SilentlyContinue
    Unregister-Event -SubscriptionId $errSub.Id -ErrorAction SilentlyContinue
    $lines = $outBuilder.ToArray()
    $errLines = $errBuilder.ToArray()
    Set-Content -Path $outLog -Value $lines -Encoding UTF8
    Set-Content -Path $errLog -Value $errLines -Encoding UTF8

    # Harvest server cache (.fabric / libraries / versions) if not already cached
    foreach ($item in @(".fabric", "libraries", "versions")) {
        $srcItem = Join-Path $runDir $item
        $dstItem = Join-Path $serverCache $item
        if ((Test-Path $srcItem) -and -not (Test-Path $dstItem)) {
            $fi = Get-Item $srcItem -Force
            if (-not ($fi.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
                Move-Item -Path $srcItem -Destination $dstItem -Force
            }
        }
    }
}

$lines = Get-Content $outLog
$errLines = Get-Content $errLog
$exitCode = $proc.ExitCode

# Parse results
$modLoaded = ($lines | Select-String -Pattern "\[allayregenfix\] MC-278599 fix active").Count -gt 0
$fatalLines = @($lines | Select-String -Pattern "MixinApplyError|InvalidInjectionException|NoSuchMethodError|NoSuchFieldError|NoClassDefFoundError|FATAL|\[Server thread/ERROR\]|\[main/ERROR\]")

function Extract-Section([string[]]$all, [string]$marker, [int]$count = 8) {
    $idx = -1
    for ($i = 0; $i -lt $all.Length; $i++) {
        if ($all[$i] -match [regex]::Escape($marker)) { $idx = $i; break }
    }
    if ($idx -lt 0) { return @() }
    $end = [Math]::Min($all.Length - 1, $idx + $count)
    return $all[($idx + 1)..$end]
}

$beforeSec = Extract-Section $lines "MARK_BEFORE" 5
$afterSec  = Extract-Section $lines "MARK_AFTER" 7

Write-Output "=== RESULT [$Mc / $Label] exit=$exitCode modLoaded=$modLoaded fatalErrors=$($fatalLines.Count) ==="
if ($fatalLines.Count -gt 0) {
    Write-Output "FATAL/ERROR LINES:"
    $fatalLines | ForEach-Object { Write-Output "  $_" }
}
Write-Output "BEFORE ($Cycles cycles):"
$beforeSec | ForEach-Object { Write-Output "  $_" }
Write-Output "AFTER ($Cycles cycles):"
$afterSec | ForEach-Object { Write-Output "  $_" }
