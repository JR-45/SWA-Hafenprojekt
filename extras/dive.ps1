# Copyright (C) 2022 -  Juergen Zimmermann, Hochschule Karlsruhe
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.

# PowerShell Script to run Docker Dive for Jeton45/hafen image

# Check if Docker is installed
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "Docker is not installed or not found in PATH. Please install Docker."
    exit
}

# Set the image parameters
$imagePrefix = 'jeton45/'
$imageBase = 'hafen'
$imageTag = '2025.4.1'
$image = "${imagePrefix}${imageBase}:${imageTag}"

# Dive version
$diveVersion = 'v0.12.0'

# Run Dive on the Docker image
Write-Host "Running Dive on image: $image"
docker run --rm --interactive --tty `
  --hostname dive --name dive `
  --read-only --cap-drop ALL `
  wagoodman/dive:$diveVersion $image
