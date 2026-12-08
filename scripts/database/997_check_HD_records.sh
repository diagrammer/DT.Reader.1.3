path=$1:-.

echo "Looking through $path";

for file in $path
do
    echo "$file";
    head -n 1 "$file";
done
