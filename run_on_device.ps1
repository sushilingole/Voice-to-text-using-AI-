$env:PATH += ";$env:LOCALAPPDATA\Android\Sdk\platform-tools"
./gradlew.bat installDebug
if ($LASTEXITCODE -eq 0) {
    Write-Host "Build successful. Launching app..."
    adb shell am start -n com.example.voicetotext/.MainActivity
} else {
    Write-Error "Build failed."
}
