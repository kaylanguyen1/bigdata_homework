#!/bin/bash
#run Q3 of HW2: find the average temperature of capital cities using Reduce-side Join
#This script will start Docker and add all input/JAR files
#make sure Docker desktop is running and the folder containing this script and all files is in /Hadoop/docker-hadoop folder already

#1. Directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR" || exit
echo "Using script directory: $SCRIPT_DIR"

#2. Start Docker containers and check status
echo "Starting Hadoop Docker containers..."
docker compose up -d

echo "Checking container status..."
docker compose ps

#2a. Wait until namenode is healthy status
echo "Waiting for NameNode to be ready..."
until [ "$(docker inspect -f '{{.State.Health.Status}}' namenode)" == "healthy" ]; do
    echo "NameNode not ready yet. Sleeping 5 seconds..."
    sleep 5
done
echo "NameNode is ready!"

#3. Copy input files from host to namenode container
INPUT_FILES=("city_temperature.csv" "country-list.csv")
echo "Copying "../city_temperature.csv" to namenode:/tmp/city_temperature.csv..."
docker cp "../city_temperature.csv" namenode:/tmp/"city_temperature.csv"
echo "Copying "../country-list.csv" to namenode:/tmp/country-list.csv"
docker cp "../country-list.csv" namenode:/tmp/"country-list.csv"


#4. Create input directory in HDFS and upload files
HDFS_DIR="/input"
for file in "${INPUT_FILES[@]}"; do
    echo "Creating $HDFS_DIR in HDFS if it doesn't exist..."
    docker exec -i namenode hdfs dfs -mkdir -p "$HDFS_DIR"

    echo "Putting "$file" into HDFS..."
    docker exec -i namenode hdfs dfs -put -f "/tmp/$file" "$HDFS_DIR/$file"
done

#5. Copy JAR file from host to resourcemanager container
JAR_FILE="ReduceJoin.jar"
echo "Copying $JAR_FILE to resourcemanager:/tmp/$JAR_FILE..."
docker cp "$JAR_FILE" resourcemanager:/tmp/

echo "Setup complete. You can now run:"
echo "docker exec -it resourcemanager hadoop jar /tmp/$JAR_FILE /input/country-list.csv /input/city_temperature.csv /output"


