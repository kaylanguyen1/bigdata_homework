#!/bin/bash
#run Q1 of HW2: find the average temperature of all countries in Europe by year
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

#2a. Wait until namenode is healhy status
echo "Waiting for NameNode to be ready..."
until [ "$(docker inspect -f '{{.State.Health.Status}}' namenode)" == "healthy" ]; do
    echo "NameNode not ready yet. Sleeping 5 seconds..."
    sleep 5
done
echo "NameNode is ready!"

#3. Copy input files from host to namenode container
INPUT_FILE=("../city_temperature.csv")
for file in "${INPUT_FILE[@]}"; do
    echo "Copying $file to namenode:/tmp/city_temperature.csv..."
    docker cp "$file" namenode:/tmp/"city_temperature.csv"
done

#4. Create input directory in HDFS and upload files
HDFS_DIR="/input"
for file in "${INPUT_FILE[@]}"; do
    echo "Creating $HDFS_DIR in HDFS if it doesn't exist..."
    docker exec -i namenode hdfs dfs -mkdir -p "$HDFS_DIR"

    echo "Putting city_temperature.csv into HDFS..."
    docker exec -i namenode hdfs dfs -put -f "/tmp/city_temperature.csv" "$HDFS_DIR/city_temperature.csv"
done

#5. Copy JAR file from host to resourcemanager container
JAR_FILE="EuropeAvg.jar"
echo "Copying $JAR_FILE to resourcemanager:/tmp/$JAR_FILE..."
docker cp "$JAR_FILE" resourcemanager:/tmp/

echo "Setup complete. You can now run:"
echo "docker exec -it resourcemanager hadoop jar /tmp/$JAR_FILE /input/city_temperature.csv /output"
