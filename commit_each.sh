#!/bin/bash

# Get porcelain status to parse machine-readable git status
git status --porcelain | while read -r line; do
  # Extract status (first two characters) and file path
  status="${line:0:2}"
  file="${line:3}"

  # Handle renames (e.g., "R  old -> new")
  if [[ "$file" == *" -> "* ]]; then
    file="${file#* -> }"
  fi

  # Remove quotes if git quoted the filename (happens with spaces)
  file="${file%\"}"
  file="${file#\"}"

  # Determine the action for the commit message
  action="Update"
  if [[ "$status" == "??" ]]; then
    action="Add"
  elif [[ "$status" == *"D"* ]]; then
    action="Remove"
  elif [[ "$status" == *"R"* ]]; then
    action="Rename"
  fi

  # Get the base filename without the path
  filename=$(basename "$file")

  echo "============================="
  echo "Adding: $file"
  git add "$file"

  echo "Committing with message: '$action $filename'"
  git commit -m "$action $filename" -m "Path: $file"
done

echo "============================="
echo "Done! All files committed individually."
