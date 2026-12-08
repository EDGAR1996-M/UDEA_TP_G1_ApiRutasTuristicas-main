[CmdletBinding()]
param(
    [string]$ApiBaseUrl = "http://localhost:8080/api",
    [string]$OutputDirectory
)

$ErrorActionPreference = "Stop"
$minimumPhotos = 8
$commonsApi = "https://commons.wikimedia.org/w/api.php"
$requestHeaders = @{
    "User-Agent" = "UDEATourRoutesCatalog/1.0 (https://github.com/EDGAR1996-M/UDEA_TP_G1_ApiRutasTuristicas-main)"
}
if ([string]::IsNullOrWhiteSpace($OutputDirectory)) {
    $OutputDirectory = Join-Path $PSScriptRoot "..\src\main\resources\static"
}
$staticRoot = [System.IO.Path]::GetFullPath($OutputDirectory)
$catalogRoot = Join-Path $staticRoot "img\catalogo"
$manifestPath = Join-Path $staticRoot "data\catalogo_fotos.json"
$createdFiles = New-Object "System.Collections.Generic.List[string]"

function ConvertTo-Slug {
    param([string]$Value)

    $repaired = Repair-Utf8Text $Value
    $normalized = $repaired.Normalize([System.Text.NormalizationForm]::FormD)
    $withoutMarks = [regex]::Replace($normalized, "\p{Mn}", "")
    $slug = ($withoutMarks.ToLowerInvariant() -replace "[^a-z0-9]+", "-").Trim("-")
    if (-not $slug) {
        return "destino"
    }
    return $slug
}

function Repair-Utf8Text {
    param([string]$Value)

    if ([string]::IsNullOrEmpty($Value)) {
        return $Value
    }

    $latin1 = [System.Text.Encoding]::GetEncoding(28591)
    $decoded = [System.Text.Encoding]::UTF8.GetString($latin1.GetBytes($Value))
    if ($decoded.Contains([char]0xFFFD)) {
        $decoded = $Value
    }
    $decoded = $decoded.Replace(("Par" + [char]0x00A1 + "s"), ("Par" + [char]0x00ED + "s"))
    $decoded = $decoded.Replace(("Medell" + [char]0x00A1 + "n"), ("Medell" + [char]0x00ED + "n"))
    return $decoded.Replace(("Cit" + [char]0x201A), ("Cit" + [char]0x00E9))
}

function Get-EnglishAlias {
    param([string]$Name)

    switch (ConvertTo-Slug $Name) {
        "ciudad-de-mexico" { return "Mexico City" }
        "los-angeles" { return "Los Angeles" }
        "rio-de-janeiro" { return "Rio de Janeiro" }
        "nueva-york" { return "New York City" }
        "paris" { return "Paris" }
        "kioto" { return "Kyoto" }
        "pekin" { return "Beijing" }
        "el-cairo" { return "Cairo" }
        "ciudad-del-cabo" { return "Cape Town" }
        "seul" { return "Seoul" }
        "dubai" { return "Dubai" }
        default { return $null }
    }
}

function Get-PlainText {
    param([string]$Value)

    $withoutTags = [regex]::Replace(($Value -as [string]), "<[^>]*>", " ")
    return [System.Net.WebUtility]::HtmlDecode($withoutTags).Trim()
}

function Test-ReusableLicense {
    param([string]$License)

    return $License -match "^(CC0(\s|$)|Public domain(\s|$)|CC BY(\s|$)|CC BY-SA(\s|$))"
}

function Get-ImageExtension {
    param([byte[]]$Bytes)

    if ($Bytes.Length -ge 3 -and $Bytes[0] -eq 0xFF -and $Bytes[1] -eq 0xD8 -and $Bytes[2] -eq 0xFF) {
        return ".jpg"
    }
    if ($Bytes.Length -ge 8 -and $Bytes[0] -eq 0x89 -and
        $Bytes[1] -eq 0x50 -and $Bytes[2] -eq 0x4E -and $Bytes[3] -eq 0x47 -and
        $Bytes[4] -eq 0x0D -and $Bytes[5] -eq 0x0A -and
        $Bytes[6] -eq 0x1A -and $Bytes[7] -eq 0x0A) {
        return ".png"
    }
    if ($Bytes.Length -ge 6 -and
        [System.Text.Encoding]::ASCII.GetString($Bytes, 0, 3) -eq "GIF") {
        return ".gif"
    }
    if ($Bytes.Length -ge 12 -and
        [System.Text.Encoding]::ASCII.GetString($Bytes, 0, 4) -eq "RIFF" -and
        [System.Text.Encoding]::ASCII.GetString($Bytes, 8, 4) -eq "WEBP") {
        return ".webp"
    }
    return $null
}

function Get-CommonsCandidates {
    param([string]$SearchTerm)

    $search = [uri]::EscapeDataString("filetype:bitmap $SearchTerm")
    $url = "${commonsApi}?action=query&generator=search&gsrsearch=$search&gsrnamespace=6&gsrlimit=50&prop=imageinfo&iiprop=url%7Cextmetadata%7Cmime&iiurlwidth=700&format=json"
    $response = $null
    for ($attempt = 1; $attempt -le 3; $attempt++) {
        try {
            $response = Invoke-RestMethod -Uri $url -Headers $requestHeaders -TimeoutSec 30
            break
        } catch {
            if ($_.Exception.Message -match "429|Too many requests" -and $attempt -lt 3) {
                Start-Sleep -Seconds (10 * $attempt)
                continue
            }
            throw
        }
    }
    Start-Sleep -Milliseconds 250
    if (-not $response.query.pages) {
        return @()
    }
    return @($response.query.pages.PSObject.Properties |
        ForEach-Object { $_.Value } |
        Sort-Object index)
}

function Get-PhotosForPlace {
    param(
        [hashtable]$Place,
        [int]$Count
    )

    $photos = New-Object "System.Collections.Generic.List[object]"
    $seenPageIds = New-Object "System.Collections.Generic.HashSet[string]"

    foreach ($searchTerm in $Place.searchTerms) {
        if ($photos.Count -ge $Count) {
            break
        }

        try {
            $candidates = Get-CommonsCandidates -SearchTerm $searchTerm
        } catch {
            Write-Warning "No se pudo consultar Wikimedia Commons para '$($Place.name)': $($_.Exception.Message)"
            continue
        }

        foreach ($candidate in $candidates) {
            if ($photos.Count -ge $Count) {
                break
            }

            $info = $candidate.imageinfo | Select-Object -First 1
            if (-not $info -or $info.mime -notmatch "^image/(jpeg|png|gif|webp)$" -or
                -not $info.thumburl -or -not $info.descriptionurl) {
                continue
            }

            $metadata = $info.extmetadata
            $license = Get-PlainText $metadata.LicenseShortName.value
            if (-not (Test-ReusableLicense $license)) {
                continue
            }

            $pageId = [string]$candidate.pageid
            if (-not $seenPageIds.Add($pageId)) {
                continue
            }

            $imageUri = [uri]$info.thumburl
            if (-not $imageUri.IsAbsoluteUri -or $imageUri.Scheme -ne "https" -or
                $imageUri.Host -notin @("thumb.wikimedia.org", "upload.wikimedia.org")) {
                continue
            }

            $placeDirectory = Join-Path $catalogRoot $Place.relativeDirectory
            [System.IO.Directory]::CreateDirectory($placeDirectory) | Out-Null
            $temporaryPath = Join-Path $placeDirectory (".foto_{0}.part" -f ($photos.Count + 1))
            try {
                $downloaded = $false
                for ($attempt = 1; $attempt -le 3; $attempt++) {
                    try {
                        Invoke-WebRequest -Uri $imageUri.AbsoluteUri -Headers $requestHeaders `
                            -OutFile $temporaryPath -UseBasicParsing -TimeoutSec 30 | Out-Null
                        $downloaded = $true
                        break
                    } catch {
                        if ($_.Exception.Message -match "429|Too many requests" -and $attempt -lt 3) {
                            Start-Sleep -Seconds (10 * $attempt)
                            continue
                        }
                        throw
                    }
                }
                if (-not $downloaded) {
                    throw "Wikimedia no permitio descargar la miniatura tras varios intentos."
                }
                $bytes = [System.IO.File]::ReadAllBytes($temporaryPath)
                $extension = Get-ImageExtension -Bytes $bytes
                if (-not $extension -or $bytes.Length -gt 8MB) {
                    throw "La miniatura no es una imagen admitida o supera 8 MB."
                }

                $number = $photos.Count + 1
                $fileName = "foto_{0}{1}" -f $number, $extension
                $relativeFile = ($Place.relativeDirectory -replace "\\", "/") + "/" + $fileName
                $targetPath = Join-Path $placeDirectory $fileName
                Move-Item -LiteralPath $temporaryPath -Destination $targetPath -Force
                $createdFiles.Add($targetPath)

                $photos.Add([ordered]@{
                    archivo = $fileName
                    url = "/img/catalogo/$relativeFile"
                    titulo = Get-PlainText $candidate.title
                    autor = Get-PlainText $metadata.Artist.value
                    licencia = $license
                    licenciaUrl = $metadata.LicenseUrl.value
                    fuente = $info.descriptionurl
                    consulta = $searchTerm
                    representativa = ($Place.kind -eq "sitio" -and
                        $searchTerm.IndexOf($Place.name, [System.StringComparison]::OrdinalIgnoreCase) -lt 0)
                })
                Start-Sleep -Milliseconds 1000
            } catch {
                if (Test-Path -LiteralPath $temporaryPath) {
                    Remove-Item -LiteralPath $temporaryPath -Force
                }
                Write-Warning "Se omite '$($candidate.title)': $($_.Exception.Message)"
            }
        }
    }

    return $photos.ToArray()
}

if (Test-Path -LiteralPath $catalogRoot) {
    throw "La carpeta de destino ya existe; no se sobrescribiran fotos: $catalogRoot"
}
if (Test-Path -LiteralPath $manifestPath) {
    throw "El manifiesto ya existe; no se sobrescribira: $manifestPath"
}

try {
    $apiRoot = $ApiBaseUrl.TrimEnd("/")
    $cities = Invoke-RestMethod -Uri "$apiRoot/ciudades/" -TimeoutSec 30
    $stops = Invoke-RestMethod -Uri "$apiRoot/paradas/" -TimeoutSec 30
    if ($null -eq $cities -or $cities.Count -eq 0) {
        throw "La API no devolvio ciudades."
    }
    if ($null -eq $stops) {
        $stops = @()
    }

    $citySlugCounts = @{}
    foreach ($city in $cities) {
        $baseSlug = ConvertTo-Slug $city.nombre
        $citySlugCounts[$baseSlug] = 1 + [int]$citySlugCounts[$baseSlug]
    }

    $manifestCities = @{}
    $citySlugsById = @{}
    foreach ($city in $cities) {
        $baseSlug = ConvertTo-Slug $city.nombre
        $citySlug = if ($citySlugCounts[$baseSlug] -gt 1) { "$baseSlug-$($city.id)" } else { $baseSlug }
        $cityId = [string]$city.id
        $citySlugsById[$cityId] = $citySlug
        $manifestCities[$cityId] = [ordered]@{
            id = $city.id
            nombre = Repair-Utf8Text ([string]$city.nombre)
            pais = if ($city.pais) { Repair-Utf8Text ([string]$city.pais.nombre) } else { $null }
            slug = $citySlug
            fotos = @()
            sitios = @()
        }
    }

    $places = New-Object "System.Collections.Generic.List[hashtable]"
    foreach ($city in $cities) {
        $cityId = [string]$city.id
        $citySlug = $citySlugsById[$cityId]
        $name = Repair-Utf8Text ([string]$city.nombre)
        $country = if ($city.pais) { Repair-Utf8Text ([string]$city.pais.nombre) } else { "" }
        $alias = Get-EnglishAlias $name
        $searchTerms = @("$name $country", "$name", "$alias $country", "$alias") |
            Where-Object { $_ -and $_.Trim() } |
            Select-Object -Unique
        $place = @{
            kind = "ciudad"
            name = $name
            relativeDirectory = $citySlug
            searchTerms = $searchTerms
            manifest = $manifestCities[$cityId]
        }
        $places.Add($place)
    }

    $siteSlugCounts = @{}
    foreach ($stop in $stops) {
        if (-not $stop.ruta -or -not $stop.ruta.ciudad) {
            throw "La parada $($stop.id) no tiene ciudad asociada en la respuesta de la API."
        }
        $key = "{0}:{1}" -f $stop.ruta.ciudad.id, (ConvertTo-Slug $stop.nombre)
        $siteSlugCounts[$key] = 1 + [int]$siteSlugCounts[$key]
    }

    foreach ($stop in $stops) {
        $city = $stop.ruta.ciudad
        $cityId = [string]$city.id
        if (-not $citySlugsById.ContainsKey($cityId)) {
            throw "La parada $($stop.id) refiere a una ciudad ausente del catalogo."
        }
        $citySlug = $citySlugsById[$cityId]
        $siteSlug = ConvertTo-Slug $stop.nombre
        $key = "{0}:{1}" -f $city.id, $siteSlug
        if ($siteSlugCounts[$key] -gt 1) {
            $siteSlug = "$siteSlug-$($stop.id)"
        }

        $siteName = Repair-Utf8Text ([string]$stop.nombre)
        $cityName = Repair-Utf8Text ([string]$city.nombre)
        $country = if ($city.pais) { Repair-Utf8Text ([string]$city.pais.nombre) } else { "" }
        $siteManifest = [ordered]@{
            id = $stop.id
            nombre = $siteName
            ruta = Repair-Utf8Text ([string]$stop.ruta.nombre)
            slug = $siteSlug
            fotos = @()
        }
        $manifestCities[$cityId].sitios += @($siteManifest)
        $alias = Get-EnglishAlias $siteName
        $place = @{
            kind = "sitio"
            name = $siteName
            relativeDirectory = "$citySlug/$siteSlug"
            searchTerms = @(
                (@($siteName, $cityName, $country) -join " ").Trim(),
                (@($siteName, $cityName) -join " ").Trim(),
                "$alias $cityName $country",
                $siteName,
                $alias,
                (@($cityName, $country) -join " ").Trim(),
                $cityName
            ) | Where-Object { $_ }
            manifest = $siteManifest
        }
        $places.Add($place)
    }

    Write-Host "Se buscaran $minimumPhotos fotos abiertas para $($cities.Count) ciudades y $($stops.Count) sitios."
    $missing = New-Object "System.Collections.Generic.List[string]"
    $completed = 0
    foreach ($place in $places) {
        $place.manifest.fotos = Get-PhotosForPlace -Place $place -Count $minimumPhotos
        $completed++
        Write-Host ("[{0}/{1}] {2}: {3}/{4} fotos" -f `
            $completed, $places.Count, $place.name, $place.manifest.fotos.Count, $minimumPhotos)
        if ($place.manifest.fotos.Count -lt $minimumPhotos) {
            $missing.Add("$($place.kind) '$($place.name)' ($($place.manifest.fotos.Count)/$minimumPhotos)")
        }
    }

    if ($missing.Count -gt 0) {
        throw "No se completo el minimo de fotos en: $($missing -join '; ')"
    }

    $manifest = [ordered]@{
        fuente = "Wikimedia Commons"
        licenciaFiltro = @("CC0", "CC BY", "CC BY-SA", "Public domain")
        fotosMinimasPorCiudadYSitio = $minimumPhotos
        ciudades = @($cities | ForEach-Object { $manifestCities[[string]$_.id] })
    }
    $json = ConvertTo-Json -InputObject $manifest -Depth 12
    $manifestDirectory = Split-Path -Parent $manifestPath
    [System.IO.Directory]::CreateDirectory($manifestDirectory) | Out-Null
    $utf8WithoutBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($manifestPath, $json, $utf8WithoutBom)

    Write-Host "Catalogo generado: $manifestPath"
    Write-Host ("Fotos guardadas: {0}" -f $createdFiles.Count)
} catch {
    foreach ($createdFile in $createdFiles) {
        if (Test-Path -LiteralPath $createdFile) {
            Remove-Item -LiteralPath $createdFile -Force
        }
    }
    throw
}
