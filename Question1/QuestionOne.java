//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileReader;
import java.io.IOException;
//import java.net.URI;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.HashMap;
import java.util.*;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
//import org.apache.hadoop.mapreduce.Mapper.Context;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
//import org.apache.hadoop.mapreduce.lib.input.MultipleInputs;
//import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;

public class QuestionOne {

    public static class WordCountMap
            extends Mapper<LongWritable, Text, Text, IntWritable>{ //Question 1 part A mapper

        private final static IntWritable one = new IntWritable(1);
        private Text word = new Text(); // type of output key

        public void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
            String[] mydata = value.toString().toLowerCase().split(" "); //only do lower case
            for (String data : mydata) {
                data = data.replaceAll("[^a-z]", ""); //strip anything other than internal punctuation and letters

                if (!data.isEmpty()) {
                    word.set(data); // set word as each input keyword
                    context.write(word, one); // create a pair <keyword, 1>
                }
            }
        }
    }

    public static class TargetWordsMap
            extends Mapper<LongWritable, Text, Text, IntWritable>{ //Question 1 part B Mapper

        private final static IntWritable one = new IntWritable(1);
        private Text word = new Text(); // type of output key
        private final static Set<String> targetWords = new HashSet<>(Arrays.asList("whale", "sea", "ship"));


        public void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
            String[] mydata = value.toString().toLowerCase().split(" ");
            for (String data : mydata) {
                data = data.replaceAll("[^a-z]", "");

                if (targetWords.contains(data)) {
                    word.set(data); // set word as each input keyword
                    context.write(word, one); // create a pair <keyword, 1>
                }
            }
        }
    }

    public static class PatternMap
            extends Mapper<LongWritable, Text, Text, IntWritable>{

        private final static IntWritable one = new IntWritable(1);
        private Text word = new Text(); // type of output key

        public void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
            String[] mydata = value.toString().toLowerCase().split(" ");
            for (String data : mydata) {
                data = data.replaceAll("[^a-z]", "");
                int length = data.length();

                if (!data.isEmpty()) {
                    String key1 = length + "," + String.valueOf(data.charAt(0));
                    word.set(key1); // set length + char as each input keyword
                    context.write(word, one); // create a pair <keyword, 1>
                }
            }
        }
    }

    public static class Reduce
            extends Reducer<Text,IntWritable,Text,IntWritable> {

        private IntWritable result = new IntWritable();

        public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
            int sum = 0; // initialize the sum for each keyword
            for (IntWritable val : values) {
                sum += val.get();
            }
            result.set(sum);
            context.write(key, result); // create a pair <keyword, number of occurrences>
        }
    }


    // Driver program
    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] otherArgs = new GenericOptionsParser(conf, args).getRemainingArgs();
        // get all args
        if (otherArgs.length != 3) {
            System.err.println("Usage: Question1 <in> <out> <part>");
            System.err.println("Part: A (WordCount), B (TargetWords), C (Pattern)");
            System.exit(2);
        }

        String input = otherArgs[0];
        String output = otherArgs[1];
        String part = otherArgs[2];

        //Job job = null;
        Job job = Job.getInstance(conf, "Question1");
        job.setJarByClass(QuestionOne.class);

        if (part.equalsIgnoreCase("A")) {
            job.setMapperClass(WordCountMap.class);
        } else if (part.equalsIgnoreCase("B")){
            job.setMapperClass(TargetWordsMap.class);
        } else if (part.equalsIgnoreCase("C")) {
            job.setMapperClass(PatternMap.class);
        } else {
            System.err.println("Invalid part: " + part);
            System.exit(2);
        }

        job.setReducerClass(Reduce.class);

        // uncomment the following line to add the Combiner job.setCombinerClass(Reduce.class);

        // set output key type
        job.setOutputKeyClass(Text.class);
        // set output value type
        job.setOutputValueClass(IntWritable.class);
        //set the HDFS path of the input data
        FileInputFormat.addInputPath(job, new Path(otherArgs[0]));
        // set the HDFS path for the output
        FileOutputFormat.setOutputPath(job, new Path(otherArgs[1]));
        //Wait till job completion
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}