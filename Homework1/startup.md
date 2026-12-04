#Download Docker, Docker-Hadoop, and IntelliJ IDEA 
*make sure IntelliJ IDEA is community version

##IntelliJ IDEA Setup:
    - Open IntelliJ IDEA and click New Project
    - on JDK, make sure it's corretto-1.8 for Hadoop (aka JDK 8)
        - if drop down menu does not have 1.8: click Download JDK and scroll through versions to 1.8; it will download it when you create the project
    - enter name for project then click Create
    - to complete the installation of JDK 8, save the project (File -> Save all), close IntelliJ IDEA, then reopen it

    - in project file, write in Main.java or delete the current code and paste java file
    - file and main class should have the same name, so change the file name of Main.java (right click on Main.java file under src folder in Project sidebar -> click Refactor -> Rename File -> rename then click Refactor)
    - add required libraries from Sample Program -> Required libraries:
        - on IntelliJ IDEA, go to File -> Project Structure -> Modules -> Dependencies -> Add (+) -> select Jars or Directories -> navigate to Sample Program required libraries folder, select all of the libraries then click open -> click Apply -> click Ok
    - reopen Project Structure from File -> select Artifacts from sidebar -> Add (++) -> select JAR -> select From modules with dependencies -> click on folder icon in Main Class bar -> click on main class name -> click Ok -> click Ok -> click Ok
    - save project

##Compiling code and generating jar file
    - on top bar go to Build menu -> select Build Artifacts -> in the opened popup click Build under Action
    - if comilation in successful, you will see a new out folder added to the project sidebar with an artifacts folder in it, holding the jar file
    - copy and paste jar file to desktop for execution
  


#After Docker, Docker-Hadoop, and IntelliJ IDEA have been setup

##Running a program:
*before running: have input files and jar file in docker-hadoop folder
*if you have past outputs, remove them from docker-hadoop because they will make a new output not able to be written 
    - open Docker to start it up
    - in terminal, cd Hadoop/docker-hadoop
    - to start Hadoop cluster: docker compose up -d
    - to verify all Hadoop services have started properly: docker compose ps
        - all should be at healthy status
    - copy input file from host to Docker container: docker cp input.txt namenode:/tmp/input.txt
    - create input directory in HDFS: docker exec -it namenode hdfs dfs -mkdir -p /input
    - put file into input directory in HDFS: docker exec -it namenode hdfs dfs -put -f /tmp/input.txt /input/input.txt
    - check if file exists in HDFS: docker exec -it namenode hdfs dfs -ls /input

    - copy JAR file from host to container: docker cp WordCount.jar resourcemanager:/tmp/
        - to delete an old jar file: docker exec resourcemanager rm /tmp/NAME.jar
    - tell Hadoop to execute WordCount application: docker exec -it resourcemanager hadoop jar /tmp/WordCount.jar /input /output
        - if you don't specify file names and write /input it will process all of the files in the input file, so add specific input file name if needed
        - output files need to be unique, rename them or delete the last one using: docker exec -it namenode hdfs dfs -rm -r -f /output
        - check to see that it says "Job job_####....### completed successfully"
    - see list of output files: docker exec -it namenode hdfs dfs -ls /outputname
    - view contents of output file: docker exec -it namenode hdfs dfs -cat /outputname/part-r-00000
    - before downloading the output file, make sure there is no other old output file because it will download that one instead:
        - write docker exec -it namenode rm -f /tmp/part-r-00000
    - download output file; copy from HDFS to container: docker exec -it namenode hdfs dfs -get /outputname/part-r-00000 /tmp/part-r-00000
    - copy from container to host: docker cp namenode:/tmp/part-r-00000 ./part-r-00000
    - it will say successfully copied to the path of where it's saved in
    
##After executing the program:
*stop the cluster to free up the processor and memory
    - in terminal, write: docker compose stop
        - if you want to stop the cluster and delete your container files (HDFS files not included), use: docker compose down
        - to delete the HDFS files as well, write: docker compose down --volumes
