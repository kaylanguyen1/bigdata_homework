import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;

public class questiontwo {

    public static class InvertedIndexMap extends Mapper<LongWritable, Text, Text, IntWritable> {

        private IntWritable lineNumber = new IntWritable();
        private Text word = new Text();

        @Override
        public void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
            String line = value.toString();
            String[] fields = line.split(",");
            if (fields.length <= 1) return;

            int num;
            try {
                num = Integer.parseInt(fields[0]);
            } catch (NumberFormatException e) {
                return;
            }
            lineNumber.set(num);

            for (int i = 1; i < fields.length; i++) {
                String text = fields[i].replaceAll("[^a-zA-Z']", " ").toLowerCase();
                String[] words = text.split("\\s+");
                for (String w : words) {
                    if (!w.isEmpty()) {
                        word.set(w);
                        context.write(word, lineNumber);
                    }
                }
            }
        }
    }

    public static class Reduce extends Reducer<Text, IntWritable, Text, Text> {

        private Text result = new Text();

        @Override
        public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
            Set<Integer> lines = new HashSet<>();
            for (IntWritable val : values) {
                lines.add(val.get());
            }
            List<Integer> sorted = new ArrayList<>(lines);
            Collections.sort(sorted);

            String listString = sorted.stream().map(Object::toString).collect(Collectors.joining(","));
            result.set(listString);
            context.write(key, result);
        }
    }

    public static class MaxOccurrenceMap extends Mapper<LongWritable, Text, Text, IntWritable> {

        private Text word = new Text();
        private IntWritable count = new IntWritable();

        @Override
        public void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
            String[] parts = value.toString().split("\t", 2);
            if (parts.length != 2) return;

            word.set(parts[0].trim());
            String[] nums = parts[1].trim().split(",");
            count.set(nums.length);
            context.write(word, count);
        }
    }

    public static class CountCombiner extends Reducer<Text, IntWritable, Text, IntWritable> {

        private IntWritable sumWritable = new IntWritable();

        @Override
        public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
            int total = 0;
            for (IntWritable val : values) {
                total += val.get();
            }
            sumWritable.set(total);
            context.write(key, sumWritable);
        }
    }

    public static class MaxOccurrenceReduce extends Reducer<Text, IntWritable, Text, IntWritable> {

        private Text maxWord = new Text();
        private int maxCount = 0;

        @Override
        public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
            int sum = 0;
            for (IntWritable val : values) {
                sum += val.get();
            }
            if (sum > maxCount) {
                maxCount = sum;
                maxWord.set(key);
            }
        }

        @Override
        protected void cleanup(Context context) throws IOException, InterruptedException {
            context.write(maxWord, new IntWritable(maxCount));
        }
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] otherArgs = new GenericOptionsParser(conf, args).getRemainingArgs();

        if (otherArgs.length != 3) {
            System.err.println("Usage: Question2 <in> <out> <part>");
            System.err.println("Parts: A (InvertedIndex), B (MaxOccurrences)");
            System.exit(2);
        }

        String input = otherArgs[0];
        String output = otherArgs[1];
        String part = otherArgs[2];

        Job job = Job.getInstance(conf, "Question2");
        job.setJarByClass(questiontwo.class);

        if (part.equalsIgnoreCase("A")) {
            job.setMapperClass(InvertedIndexMap.class);
            job.setReducerClass(Reduce.class);
            job.setOutputKeyClass(Text.class);
            job.setOutputValueClass(Text.class);
        } else if (part.equalsIgnoreCase("B")) {
            job.setMapperClass(MaxOccurrenceMap.class);
            job.setCombinerClass(CountCombiner.class);
            job.setReducerClass(MaxOccurrenceReduce.class);
            job.setMapOutputKeyClass(Text.class);
            job.setMapOutputValueClass(IntWritable.class);
            job.setOutputKeyClass(Text.class);
            job.setOutputValueClass(IntWritable.class);
        } else {
            System.err.println("Invalid part: " + part);
            System.exit(2);
        }

        FileInputFormat.addInputPath(job, new Path(input));
        FileOutputFormat.setOutputPath(job, new Path(output));

        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
