$ErrorActionPreference = 'Stop'

$buildProperties = @{
    minecraft_version = '26.2'
    loader_version = '0.19.3'
    loom_version = '1.17.19'
    fabric_api_version = '0.161.1+26.2'
    mod_version = '0.2.1+mc26.2'
    modmenu_version = '20.0.4'
    archives_base_name = 'ghost-tracer-mc26.2'
}

Push-Location $PSScriptRoot
try {
    foreach ($property in $buildProperties.GetEnumerator()) {
        Set-Item -Path "Env:ORG_GRADLE_PROJECT_$($property.Key)" -Value $property.Value
    }

    & .\gradlew.bat build
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
