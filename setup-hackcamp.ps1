[CmdletBinding()]
param(
    [string]$Destination = (Join-Path ([Environment]::GetFolderPath('MyDocuments')) 'GitHub\HackCamp')
)

$ErrorActionPreference = 'Stop'
$repositoryUrl = 'https://github.com/rjb1990/HackCamp.git'

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git was not found. Install Git for Windows and run this script again.'
}

if (-not (Get-Command code -ErrorAction SilentlyContinue)) {
    throw 'The VS Code "code" command was not found. Install VS Code and add its command-line launcher to PATH.'
}

$Destination = [System.IO.Path]::GetFullPath($Destination)

function Normalize-GitRemote {
    param([string]$Url)

    $normalizedUrl = $Url.Trim()
    if ($normalizedUrl.StartsWith('git@github.com:', [System.StringComparison]::OrdinalIgnoreCase)) {
        $normalizedUrl = 'https://github.com/' + $normalizedUrl.Substring('git@github.com:'.Length)
    }

    $normalizedUrl = $normalizedUrl.TrimEnd('/')
    if ($normalizedUrl.EndsWith('.git', [System.StringComparison]::OrdinalIgnoreCase)) {
        $normalizedUrl = $normalizedUrl.Substring(0, $normalizedUrl.Length - 4)
    }

    return $normalizedUrl.ToLowerInvariant()
}

if (Test-Path -LiteralPath $Destination) {
    if (-not (Test-Path -LiteralPath $Destination -PathType Container)) {
        throw "The destination exists but is not a folder: $Destination"
    }

    $repositoryRoot = & git -C $Destination rev-parse --show-toplevel 2>$null
    if ($LASTEXITCODE -eq 0) {
        $actualRoot = [System.IO.Path]::GetFullPath($repositoryRoot.Trim()).TrimEnd('\')
        $expectedRoot = $Destination.TrimEnd('\')
        if (-not [string]::Equals($actualRoot, $expectedRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "The destination is inside another Git repository, not a repository root: $Destination"
        }

        $remoteUrl = & git -C $Destination remote get-url origin 2>$null
        if ($LASTEXITCODE -ne 0) {
            throw 'The existing repository has no origin remote; refusing to sync an unrelated repository.'
        }
        if ((Normalize-GitRemote $remoteUrl) -ne (Normalize-GitRemote $repositoryUrl)) {
            throw "The existing repository's origin does not match $repositoryUrl"
        }

        & git -C $Destination rev-parse --verify HEAD 2>$null | Out-Null
        if ($LASTEXITCODE -eq 0) {
            Write-Host 'Updating the existing HackCamp clone...'
            & git -C $Destination pull --ff-only
            if ($LASTEXITCODE -ne 0) {
                throw 'Git could not fast-forward the local repository. Resolve local changes or divergence, then rerun the script.'
            }
        }
        else {
            $remoteBranches = & git -C $Destination ls-remote --heads origin
            if ($LASTEXITCODE -ne 0) {
                throw 'Could not check the remote repository for branches.'
            }
            if ($remoteBranches) {
                throw 'The local clone has no checked-out commit, but the remote has branches. Clone into a fresh folder instead.'
            }

            Write-Host 'The GitHub repository is empty; there is nothing to pull yet.'
        }
    }
    else {
        $contents = @(Get-ChildItem -LiteralPath $Destination -Force)
        if ($contents.Count -gt 0) {
            throw "The destination folder is not empty and is not a Git repository: $Destination"
        }

        Write-Host "Cloning HackCamp into $Destination..."
        & git clone $repositoryUrl $Destination
        if ($LASTEXITCODE -ne 0) {
            throw 'Git could not clone the HackCamp repository.'
        }
    }
}
else {
    $parentFolder = Split-Path -Parent $Destination
    if (-not (Test-Path -LiteralPath $parentFolder)) {
        New-Item -ItemType Directory -Path $parentFolder -Force | Out-Null
    }

    Write-Host "Cloning HackCamp into $Destination..."
    & git clone $repositoryUrl $Destination
    if ($LASTEXITCODE -ne 0) {
        throw 'Git could not clone the HackCamp repository.'
    }
}

Write-Host 'Opening HackCamp in VS Code...'
& code --new-window $Destination
if ($LASTEXITCODE -ne 0) {
    throw "HackCamp is ready at $Destination, but VS Code could not be opened."
}
