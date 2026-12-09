$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$build = Join-Path $PSScriptRoot 'build'
if (Test-Path $build) { Remove-Item $build -Recurse -Force }
New-Item -ItemType Directory -Path $build | Out-Null

javac -d $build .\HotelBooking.java .\tests\P03Verification.java
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }

java -cp $build P03Verification
if ($LASTEXITCODE -ne 0) { throw 'P03 verification checks failed.' }

Write-Host "`n--- Normal demo ---"
java -cp $build HotelBooking
if ($LASTEXITCODE -ne 0) { throw 'Normal demo failed.' }

Write-Host "`n--- Intentional race demo ---"
java -cp $build HotelBooking --race
if ($LASTEXITCODE -ne 0) { throw 'Race demo failed.' }
