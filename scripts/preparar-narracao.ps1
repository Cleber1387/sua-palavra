<#
.SYNOPSIS
  Baixa a biblioteca de voz (sherpa-onnx) e a voz neural em portugues para dentro do app.
  Esses arquivos sao grandes e ficam fora do Git; rode este script depois de clonar o projeto.

.PARAMETER Voz
  Voz Piper pt-BR (versao int8 do repositorio do sherpa-onnx). Padrao: cadu-medium (CC0), escolhida pelo Cleber.
  Outras: cadu-medium, jeff-medium (CC0); miro-high, dii-high (CC BY-NC-SA 4.0, uso nao comercial).

.NOTES
  sherpa-onnx fica na 1.13.8: a 2.0 removeu o espeak-ng, que as vozes Piper usam para a pronuncia.
#>
param([string]$Voz = "cadu-medium")

$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $PSScriptRoot
$versao = "1.13.8"
$libs = Join-Path $raiz "app\libs"
$assetsVoz = Join-Path $raiz "app\src\main\assets\voz"
$tmp = Join-Path ([IO.Path]::GetTempPath()) "palavra-narracao"
New-Item -ItemType Directory -Force $libs, $tmp | Out-Null

# 1) biblioteca Android
$aar = Join-Path $libs "sherpa-onnx-static-link-onnxruntime-$versao.aar"
if (-not (Test-Path $aar)) {
    Write-Host "Baixando sherpa-onnx $versao (37 MB)..."
    Invoke-WebRequest -UseBasicParsing "https://github.com/k2-fsa/sherpa-onnx/releases/download/v$versao/sherpa-onnx-static-link-onnxruntime-$versao.aar" -OutFile $aar
}

# 2) voz
$pacote = "vits-piper-pt_BR-$Voz-int8"
$arquivo = Join-Path $tmp "$pacote.tar.bz2"
if (-not (Test-Path $arquivo)) {
    Write-Host "Baixando voz $Voz (20 MB)..."
    Invoke-WebRequest -UseBasicParsing "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/$pacote.tar.bz2" -OutFile $arquivo
}
$extraido = Join-Path $tmp $pacote
if (-not (Test-Path $extraido)) {
    python -I -c "import sys,tarfile; tarfile.open(sys.argv[1],'r:bz2').extractall(sys.argv[2], filter='data')" $arquivo $tmp
}

# 3) copia para assets/voz com nomes fixos (o app nao precisa saber qual voz e)
if (Test-Path $assetsVoz) { Remove-Item -Recurse -Force $assetsVoz }
New-Item -ItemType Directory -Force $assetsVoz | Out-Null
Copy-Item (Get-ChildItem $extraido -Filter *.onnx | Select-Object -First 1).FullName (Join-Path $assetsVoz "voz.onnx")
Copy-Item (Join-Path $extraido "tokens.txt") $assetsVoz
foreach ($licenca in "MODEL_CARD", "README.md") {
    $l = Join-Path $extraido $licenca
    if (Test-Path $l) { Copy-Item $l (Join-Path $assetsVoz "LICENCA_VOZ.txt") }
}
[IO.File]::WriteAllText((Join-Path $assetsVoz "nome.txt"), $Voz)  # sem BOM

# 4) espeak-ng-data so com o portugues (os outros ~100 dicionarios nao sao usados)
$espeakOrigem = Join-Path $extraido "espeak-ng-data"
$espeakDestino = Join-Path $assetsVoz "espeak-ng-data"
Copy-Item -Recurse $espeakOrigem $espeakDestino
Get-ChildItem $espeakDestino -Filter "*_dict" | Where-Object { $_.Name -ne "pt_dict" } | Remove-Item -Force
Get-ChildItem (Join-Path $espeakDestino "lang") -Directory | ForEach-Object {
    if ($_.Name -ne "roa") { Remove-Item -Recurse -Force $_.FullName }
}

$mb = (Get-ChildItem $assetsVoz -Recurse -File | Measure-Object Length -Sum).Sum / 1MB
Write-Host ("Pronto: voz '{0}' em app\src\main\assets\voz ({1:N1} MB)" -f $Voz, $mb)

