import java.io.BufferedReader;
import java.io.InputStreamReader;
//import java.io.File;
//import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Comparator;
import java.util.HashMap;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
//import org.apache.hadoop.mapreduce.Mapper.Context;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
//import org.apache.hadoop.mapreduce.lib.input.MultipleInputs;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;

public class MapJoin {

    public static class Map
            extends Mapper<LongWritable, Text, Text, FloatWritable>{

        private HashMap<String, String> capitalsMap = new HashMap<>();
        private Text outputKey = new Text();
        private FloatWritable outputValue = new FloatWritable();

        @Override
        public void setup(Context context) throws IOException {
            URI[] cacheFiles = context.getCacheFiles();
            if (cacheFiles == null || cacheFiles.length == 0) {
                throw new IOException("Capital file not found in cache");
            }

            FileSystem fs = FileSystem.get(context.getConfiguration());
            Path path = new Path(cacheFiles[0].toString());
            BufferedReader reader = new BufferedReader(new InputStreamReader(fs.open(path)));

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && !parts[0].contains("\"country\"")) {
                    String country = parts[0].substring(1, parts[0].length() -1);
                    String city = parts[1].substring(1, parts[1].length() -1);
                    capitalsMap.put(city, country);
                }
            }
            reader.close();
        }

        @Override
        public void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
            String[] data = value.toString().split(",");

            if (data.length != 8 || data[0].compareTo("Region") == 0) return; //skip header row

            String city = data[3];
            Float avgTemp;
            try {
                avgTemp = Float.parseFloat(data[7]);
            } catch (NumberFormatException e) {
                return;
            }
            if (capitalsMap.containsKey(city)) {
                String country = capitalsMap.get(city);
                outputKey.set(country + "\t" + city);
                outputValue.set(avgTemp);
                context.write(outputKey, outputValue);
            }
        }
    }

    public static class Reduce
            extends Reducer<Text,FloatWritable,Text,FloatWritable> {

        private Text outputKey = new Text();
        private FloatWritable outputValue = new FloatWritable();

        public void reduce(Text key, Iterable<FloatWritable> values, Context context) throws IOException, InterruptedException {
            Float sum = Float.valueOf(0);// initialize the sum for each keyword
            int count = 0;

            for (FloatWritable val : values) {
                sum += val.get();
                count++;
            }

            if (count > 0) {
                outputKey.set(key.toString());
                outputValue.set(sum / count);
                context.write(outputKey, outputValue); // create a pair <keyword, number of occurences>
            }
        }
    }


    // Driver program
    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] otherArgs = new GenericOptionsParser(conf, args).getRemainingArgs();
        // get all args
        if (otherArgs.length != 3) {
            System.err.println("Usage: MapJoin <in capitals> <in temps> <out>");
            System.exit(2);
        }

        // create a job with name "wordcount"
        Job job = Job.getInstance(conf, "MapJoin");

        job.setJarByClass(MapJoin.class);
        job.setMapperClass(Map.class);
        job.setReducerClass(Reduce.class);

        // uncomment the following line to add the Combiner job.setCombinerClass(Reduce.class);

        // set output key type
        job.setOutputKeyClass(Text.class);
        // set output value type
        job.setOutputValueClass(FloatWritable.class);
        //set the HDFS path of the input data
        //FileInputFormat.addInputPath(job, new Path(otherArgs[0]));
        job.addCacheFile(new URI(otherArgs[0]));
        // set the HDFS path for the output
        FileInputFormat.addInputPath(job, new Path(otherArgs[1]));
        FileOutputFormat.setOutputPath(job, new Path(otherArgs[2]));
        //Wait till job completion
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}