path=${1:-.}

echo "Looking through $path";

for file in "$path"/*
do
    [[ -f "$file" ]] || continue
    hdline=$(head -n 1 "$file" | cut -b 23-28);
    
    echo "$hdline $file";
done
