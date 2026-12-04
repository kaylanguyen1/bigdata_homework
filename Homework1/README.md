1. Put all input and jar files into docker-hadoop folder

Question1:
Part a)
    - cd Hadoop/docker-hadoop
    - docker compose up -d
    - docker compose ps
    - docker cp q1_dataset.txt namenode:/tmp/q1_dataset.txt
    - docker exec -it namenode hdfs dfs -mkdir -p /input
    - docker exec -it namenode hdfs dfs -put -f /tmp/q1_dataset.txt /input/q1_dataset.txt
    - docker cp QuestionOne.jar resourcemanager:/tmp
    - docker exec -it resourcemanager hadoop jar /tmp/QuestionOne.jar /input /output A

Part b)
    - docker exec -it resourcemanager hadoop jar /tmp/QuestionOne.jar /input /output1 B

Part c)
    - docker exec -it resourcemanager hadoop jar /tmp/QuestionOne.jar /input /output2 C

Question2:
Part a) 
    - docker cp q2_dataset.txt namenode:/tmp/q2_dataset.txt
    - docker exec -it namenode hdfs dfs -put -f /tmp/q2_dataset.txt /input/q2_dataset.txt
    - docker cp question2.jar resourcemanager:/tmp
    - docker exec -it resourcemanager hadoop jar /tmp/questiontwo.jar /input/q2_dataset.txt /output3 A

Part b)
    - docker cp partA_output.txt namenode:/tmp/partA_output.txt
    - docker exec -it namenode hdfs dfs -put -f /tmp/partA_output.txt /input/partA_output.txt
    - docker cp questiontwo.jar resourcemanager:/tmp
    - docker exec -it resourcemanager hadoop jar /tmp/questiontwo.jar /input/partA_output.txt /output4 B
