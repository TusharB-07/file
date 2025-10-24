import os
import sys
import shutil

def get_unique_dest_path(dest_path):
    """
    If a file exists at dest_path, returns a new path with a number appended.
    e.g., /path/to/file.txt -> /path/to/file (1).txt
    """
    if not os.path.exists(dest_path):
        return dest_path

    directory, filename = os.path.split(dest_path)
    name, ext = os.path.splitext(filename)
    
    counter = 1
    while True:
        new_name = f"{name} ({counter}){ext}"
        new_dest_path = os.path.join(directory, new_name)
        if not os.path.exists(new_dest_path):
            return new_dest_path
        counter += 1

def organize_files(directory):
    # Define categories and their corresponding file extensions
    CATEGORIES = {
        "Images": [".jpg", ".jpeg", ".png", ".gif", ".bmp", ".svg", ".webp"],
        "Videos": [".mp4", ".mkv", ".avi", ".mov", ".wmv", ".flv"],
        "Music": [".mp3", ".wav", ".aac", ".flac", ".ogg"],
        "Documents": [".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt", ".rtf", ".csv"],
        "Archives": [".zip", ".rar", ".tar", ".gz", ".7z"],
        "Executables": [".exe", ".msi", ".jar"],
        "Disk Images": [".iso"],
    }

    # Create category folders if they don't exist
    for category in list(CATEGORIES.keys()) + ["Others"]:
        category_path = os.path.join(directory, category)
        if not os.path.exists(category_path):
            os.makedirs(category_path)

    # Get list of all files in the directory
    files = [f for f in os.listdir(directory) if os.path.isfile(os.path.join(directory, f))]

    # Organize each file
    for filename in files:
        # Ignore the script itself and other project files
        if filename.lower() in ["organizer.py", "run.bat", "readme.md", ".gitignore"] or filename.lower().endswith(".java") or filename.lower().endswith(".jar"):
            continue

        source_path = os.path.join(directory, filename)
        file_ext = os.path.splitext(filename)[1].lower()

        # Find the correct category for the file
        moved = False
        for category, extensions in CATEGORIES.items():
            if file_ext in extensions:
                dest_folder = os.path.join(directory, category)
                dest_path = os.path.join(dest_folder, filename)
                
                unique_dest_path = get_unique_dest_path(dest_path)
                shutil.move(source_path, unique_dest_path)
                
                new_filename = os.path.basename(unique_dest_path)
                print(f"Moved: {filename} -> {category}/{new_filename}")
                moved = True
                break
        
        # If the file type is not in the defined categories, move it to 'Others'
        if not moved:
            dest_folder = os.path.join(directory, "Others")
            dest_path = os.path.join(dest_folder, filename)

            unique_dest_path = get_unique_dest_path(dest_path)
            shutil.move(source_path, unique_dest_path)

            new_filename = os.path.basename(unique_dest_path)
            print(f"Moved: {filename} -> Others/{new_filename}")

if __name__ == "__main__":
    if len(sys.argv) > 1:
        target_directory = sys.argv[1]
        if os.path.isdir(target_directory):
            organize_files(target_directory)
        else:
            print(f"Error: Directory not found at '{target_directory}'")
    else:
        print("Usage: python organizer.py <directory_path>")