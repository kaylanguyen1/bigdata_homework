#To run:
##1. Put entire "HW2" folder into Hadoop/docker-hadoop folder on computer
##2. Have Docker Desktop open in background when running programs
##3. Using Terminal/Command Prompt, change directory to the appropriate question to run ex. Q1 = question 1, etc.
##4. Each folder (Q1, Q2, Q3) will have its own shell script named run_Q# and jar file
##5. How to run scripts:
    1) add permissions to run script: chmod +x run_Q1.sh
    2) run script: ./run_Q1.sh
    3) write the last output line from script: docker exec -it resourcemanager hadoop jar /tmp/EuropeAvg.jar /input/city_temperature.csv /output
    4) To read output file: docker exec -it namenode hdfs dfs -cat /output/part-r-00000
    5) To download output file: 
        1) docker exec -it namenode hdfs dfs -get /output/part-r-00000 /tmp/part-r-00000
        2) docker cp namenode:/tmp/part-r-00000 ./part-r-00000
    6) If running another question, delete previous output folder and file after reading/downloading it
        1) docker exec -it namenode hdfs dfs -rm -r -f /output
        2) docker exec -it namenode rm -f /tmp/part-r-00000

#If can't run shell scripts:
##Run Q1 through command line:
    1) Have Docker Desktop running in background, whole folder in Hadoop/docker-hadoop
    2) Open Terminal/command prompt and change directory to appropriate question folder ex. cd /kan210004-Kayla-Nguyen/Q1 for question 1, then cd ../Q2 for question 2, etc.
    3)  start Hadoop cluster: docker compose up -d
    4)  verify all Hadoop services have started properly: docker compose ps
    5) copy all input files: 
        1) docker cp city_temperature.csv namenode:/tmp/city_temperature.csv
        2) docker cp country-list.csv namenode:/tmp/country-list.csv
    6) create input directory in HDFS: docker exec -it namenode hdfs dfs -mkdir -p /input
    7) put file into input directory in HDFS: 
        1) docker exec -it namenode hdfs dfs -put -f /tmp/city_temperature.csv /input/city_temperature.csv
        2) docker exec -it namenode hdfs dfs -put -f /tmp/country-list.csv /input/country-list.csv
    8) check if files exist in HDFS: docker exec -it namenode hdfs dfs -ls /input
    9) copy JAR file from host to container: docker cp EuropeAvg.jar resourcemanager:/tmp/
    10) tell Hadoop to execute application: docker exec -it resourcemanager hadoop jar /tmp/EuropeAvg.jar /input/city_temperature.csv /output
    11) view contents of output file: docker exec -it namenode hdfs dfs -cat /output/part-r-00000
    12) download output file: 
        1) docker exec -it namenode hdfs dfs -get /output/part-r-00000 /tmp/part-r-00000
        2) docker cp namenode:/tmp/part-r-00000 ./part-r-00000
    13) Delete old part-r-00000 and output folder
        1) docker exec -it namenode hdfs dfs -rm -r -f /output
        2) docker exec -it namenode rm -f /tmp/part-r-00000

##Run Q2 through command line:
    1) Do same steps as above from step 1-8
    9) copy JAR file from host to container: docker cp MapJoin.jar resourcemanager:/tmp/
    10) tell Hadoop to execute application: docker exec -it resourcemanager hadoop jar /tmp/MapJoin.jar /input/country-list.csv /input/city_temperature.csv /output
    11) Do same steps as above from step 11-13

##Run Q3 through command line:
    1) Do same steps as above from step 1-8
    9) copy JAR file from host to container: docker cp ReduceJoin.jar resourcemanager:/tmp/
    10) tell Hadoop to execute application: docker exec -it resourcemanager hadoop jar /tmp/ReduceJoin.jar /input/country-list.csv /input/city_temperature.csv /output
    11) Do same steps as above from step 11-13
    
    
    


