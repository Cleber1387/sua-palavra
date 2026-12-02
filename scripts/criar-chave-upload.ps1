# Cria a chave de upload da Google Play e o keystore.properties que o Gradle usa no build de release.
# A senha e digitada por voce (nao aparece na tela) e fica so neste computador.
# Uso: powershell -ExecutionPolicy Bypass -File scripts\criar-chave-upload.ps1
param(
    [string]$Pasta = "$env:USERPROFILE\chaves-android",
    [string]$Alias = "upload"
)
$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $PSScriptRoot
$keytool = "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe"
$arquivo = Join-Path $Pasta "sua-palavra-upload.jks"
$props = Join-Path $raiz "keystore.properties"

if (Test-Path $arquivo) { Write-Host "Ja existe $arquivo - nada foi alterado."; exit 1 }
New-Item -ItemType Directory -Force $Pasta | Out-Null

$s1 = Read-Host "Crie uma senha para a chave (minimo 6 caracteres)" -AsSecureString
$s2 = Read-Host "Repita a senha" -AsSecureString
$p1 = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s1))
$p2 = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s2))
if ($p1 -ne $p2) { Write-Host "As senhas nao conferem."; exit 1 }
if ($p1.Length -lt 6) { Write-Host "A senha precisa ter pelo menos 6 caracteres."; exit 1 }

& $keytool -genkeypair -v -keystore $arquivo -storetype PKCS12 -alias $Alias -keyalg RSA -keysize 2048 -validity 10000 `
    -dname "CN=Cleber, OU=Sua Palavra, O=Cleber, L=Brasil, C=BR" -storepass $p1 -keypass $p1
if ($LASTEXITCODE -ne 0) { Write-Host "O keytool falhou."; exit 1 }

$caminho = $arquivo -replace '\\', '/'
@"
storeFile=$caminho
storePassword=$p1
keyAlias=$Alias
keyPassword=$p1
"@ | Set-Content -Encoding ascii $props

Write-Host ""
Write-Host "Pronto. Chave: $arquivo"
Write-Host "Configuracao: $props (fora do Git)"
Write-Host "IMPORTANTE: guarde uma copia da chave e da senha em lugar seguro (pendrive, gerenciador de senhas)."
