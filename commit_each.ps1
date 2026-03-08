$changedFiles = git status --porcelain
if (-not $changedFiles) {
    Write-Host "No changes to commit."
    exit
}

foreach ($line in $changedFiles) {
    if ([string]::IsNullOrWhiteSpace($line)) { continue }

    # git status --porcelain returns lines like " M path/to/file" or "?? newfile"
    $status = $line.Substring(0, 2)
    $file = $line.Substring(3)

    # Handle renames which look like "R  old -> new"
    if ($file -match '.* -> (.*)') {
        $file = $matches[1]
    }

    # Handle files with spaces that are quoted by git
    if ($file.StartsWith('"') -and $file.EndsWith('"')) {
        $file = $file.Trim('"')
    }

    $action = "Update"
    if ($status -eq '??') {
        $action = "Add"
    } elseif ($status -match 'D') {
        $action = "Remove"
    } elseif ($status -match 'R') {
        $action = "Rename"
    }

    $fileName = Split-Path $file -Leaf

    # Create a nice commit message
    $message = "$action $fileName"
    $description = "Path: $file"

    Write-Host "============================="
    Write-Host "Adding: $file"
    git add $file

    Write-Host "Committing with message: '$message'"
    git commit -m $message -m $description
}

Write-Host "============================="
Write-Host "Done! All files committed individually."
