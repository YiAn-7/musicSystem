param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$NodePath = ''
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $root 'backend/musicback'
$runtime = Join-Path $root '.runtime'
$logs = Join-Path $runtime 'logs'
$media = (Join-Path $runtime 'media').Replace('\', '/') + '/'
New-Item -ItemType Directory -Force $logs, (Join-Path $media 'image'), (Join-Path $media 'music'), (Join-Path $media 'lyric') | Out-Null

if (-not $JavaHome) {
    $javaCommand = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCommand) { $JavaHome = Split-Path (Split-Path $javaCommand.Source) }
}
$java = if ($JavaHome) { Join-Path $JavaHome 'bin/java.exe' } else { '' }
if (-not $java -or -not (Test-Path -LiteralPath $java)) { throw 'Set JAVA_HOME to a JDK 8 installation before starting.' }
if (-not $NodePath) {
    $nodeCommand = Get-Command node -ErrorAction SilentlyContinue
    if ($nodeCommand) { $NodePath = $nodeCommand.Source }
}
if (-not $NodePath -or -not (Test-Path -LiteralPath $NodePath)) { throw 'Install Node.js and make node available on PATH.' }
$env:JAVA_HOME = $JavaHome

function Test-LocalPort([int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try { $client.Connect('127.0.0.1', $Port); return $true }
    catch { return $false }
    finally { $client.Dispose() }
}

foreach ($dependency in @(@{name='MySQL';port=3306}, @{name='Redis';port=6379}, @{name='Nacos';port=8848})) {
    if (-not (Test-LocalPort $dependency.port)) { throw "$($dependency.name) is not listening on port $($dependency.port). Start it first." }
}

$modules = @(
    @{name='Mod_login';port=8001}, @{name='Mod_music';port=8002},
    @{name='Mod_admin';port=8003}, @{name='Mod_singer';port=8004},
    @{name='Mod_setting';port=8005}, @{name='Mod_msg';port=8006},
    @{name='Mod_upload';port=8007}, @{name='Mod_songList';port=8008},
    @{name='Mod_like';port=8009}, @{name='music_gateway';port=80}
)
$started = @()
foreach ($module in $modules) {
    if (Test-LocalPort $module.port) { Write-Host "$($module.name) already listening on $($module.port)"; continue }
    $jar = Join-Path $backend "$($module.name)/target/$($module.name)-1.0-SNAPSHOT.jar"
    if (-not (Test-Path -LiteralPath $jar)) { throw "Backend JAR missing: $jar. Build with mvn -f backend/musicback/pom.xml package -DskipTests" }
    $args = @('-Xms64m','-Xmx256m','-jar',$jar,'--spring.cloud.nacos.discovery.ip=127.0.0.1')
    if ($module.name -eq 'Mod_upload') {
        $args += @('--service.ipAddr=http://localhost', "--download.address=$media", "--spring.resources.static-locations=file:$media")
    }
    if ($module.name -eq 'Mod_login') { $args += '--music.registration.require-activation=false' }
    $process = Start-Process -FilePath $java -ArgumentList $args -WorkingDirectory $root -WindowStyle Hidden -RedirectStandardOutput (Join-Path $logs "$($module.name).log") -RedirectStandardError (Join-Path $logs "$($module.name).err.log") -PassThru
    $started += [pscustomobject]@{name=$module.name;processId=$process.Id}
}

$frontends = @(
    @{name='music-web';port=5173;directory='frontend/music-web';entry='node_modules/vite/bin/vite.js';arguments=@('--host','127.0.0.1','--port','5173')},
    @{name='admin-web';port=9092;directory='frontend/admin-web';entry='node_modules/@vue/cli-service/bin/vue-cli-service.js';arguments=@('serve','--host','127.0.0.1','--port','9092')}
)
foreach ($frontend in $frontends) {
    if (Test-LocalPort $frontend.port) { Write-Host "$($frontend.name) already listening on $($frontend.port)"; continue }
    $directory = Join-Path $root $frontend.directory
    $entry = Join-Path $directory $frontend.entry
    if (-not (Test-Path -LiteralPath $entry)) { throw "Frontend dependencies missing. Run npm ci in $directory" }
    $process = Start-Process -FilePath $NodePath -ArgumentList (@($entry) + $frontend.arguments) -WorkingDirectory $directory -WindowStyle Hidden -RedirectStandardOutput (Join-Path $logs "$($frontend.name).log") -RedirectStandardError (Join-Path $logs "$($frontend.name).err.log") -PassThru
    $started += [pscustomobject]@{name=$frontend.name;processId=$process.Id}
}

$pidFile = Join-Path $runtime 'processes.json'
$existing = @()
if (Test-Path -LiteralPath $pidFile) {
    foreach ($prior in @(Get-Content -Raw $pidFile | ConvertFrom-Json)) {
        $processInfo = Get-CimInstance Win32_Process -Filter "ProcessId = $($prior.processId)" -ErrorAction SilentlyContinue
        if ($processInfo -and $processInfo.CommandLine -and $processInfo.CommandLine.Contains($root)) { $existing += $prior }
    }
}
$all = @($existing + $started | Sort-Object processId -Unique)
$all | ConvertTo-Json | Set-Content -Encoding UTF8 $pidFile
Write-Host 'MusicDreamer services are starting.'
Write-Host 'Music web: http://127.0.0.1:5173/'
Write-Host 'Admin web: http://127.0.0.1:9092/'
Write-Host "Logs: $logs"
