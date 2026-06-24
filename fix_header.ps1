$templateDir = "D:\BTL_Hethongquanlysinhvientaitruongdaihoc_fixed (1)\quanlysinhvien\src\main\resources\templates"
$files = Get-ChildItem -Path $templateDir -Recurse -Filter "*.html"

foreach ($file in $files) {
    $content = Get-Content -Path $file.FullName -Raw -Encoding UTF8
    if ($content -match "layout/header :: header\(") {
        $newContent = $content -replace "layout/header :: header\(", "layout/header :: sidebar("
        Set-Content -Path $file.FullName -Value $newContent -Encoding UTF8 -NoNewline
        Write-Host "Updated: $($file.FullName)"
    }
}
Write-Host "Done!"
