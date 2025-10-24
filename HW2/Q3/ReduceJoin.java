//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileReader;
import java.io.IOException;
//import java.net.URI;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.HashMap;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
//import org.apache.hadoop.mapreduce.Mapper.Context;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.MultipleInputs;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;

public class ReduceJoin {

    public static class CapitalsMapper
            extends Mapper<LongWritable, Text, Text, Text> {

        private Text outKey = new Text();
        private Text outValue = new Text();

        public void map(LongWritable key, Text value, Context context)
                throws IOException, InterruptedException {

            String[] line = value.toString().split(",");
            if (line.length < 2 || line[0].toLowerCase().contains("\"country\"")) return;

            String country = line[0].substring(1, line[0].length() - 1).trim();
            String city = line[1].substring(1, line[1].length() - 1).trim();

            outKey.set(city);
            outValue.set("CAP: " + country);
            context.write(outKey, outValue);
        }
    }

    public static class TempsMapper
            extends Mapper<LongWritable, Text, Text, Text> {

        private Text outKey = new Text();
        private Text outValue = new Text();

        public void map(LongWritable key, Text value, Context context)
                throws IOException, InterruptedException {

            String[] line = value.toString().split(",");
            if (line.length < 8 || line[0].toLowerCase().contains("region")) return;


            String city = line[3].trim();
            try {
                Float avgTemp = Float.parseFloat(line[7]);
                outKey.set(city);
                outValue.set("TEMP: " + avgTemp);
                context.write(outKey, outValue);
            } catch (NumberFormatException e) {

            }
        }
    }


    public static class Reduce
            extends Reducer<Text,Text,Text,FloatWritable> {

        public void reduce(Text key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
            String country = null;
            Float sum = Float.valueOf(0);
            int count = 0;

            for (Text val : values) {
                String v = val.toString();
                if (v.startsWith("CAP:")) {
                    country = v.substring(4);
                } else if (v.startsWith("TEMP:")) {
                    Float temp = Float.parseFloat(v.substring(5));
                    sum += temp;
                    count++;
                }
            }

            if (country != null && count > 0) {
                context.write(new Text(country + "\t" + key.toString()), new FloatWritable(sum / count));
            }
        }
    }


    // Driver program
    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] otherArgs = new GenericOptionsParser(conf, args).getRemainingArgs();
        // get all args
        if (otherArgs.length != 3) {
            System.err.println("Usage: ReduceJoin <in capitals> <in temps> <out>");
            System.exit(2);
        }

        // create a job with name "wordcount"
        Job job = Job.getInstance(conf, "ReduceJoin");
        job.setJarByClass(ReduceJoin.class);

        MultipleInputs.addInputPath(job, new Path(otherArgs[0]),
                TextInputFormat.class, CapitalsMapper.class);
        MultipleInputs.addInputPath(job, new Path(otherArgs[1]),
                TextInputFormat.class, TempsMapper.class);
        job.setReducerClass(Reduce.class);

        // uncomment the following line to add the Combiner job.setCombinerClass(Reduce.class);

        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(Text.class);
        // set output key type
        job.setOutputKeyClass(Text.class);
        // set output value type
        job.setOutputValueClass(FloatWritable.class);
        //set the HDFS path of the input data
        FileOutputFormat.setOutputPath(job, new Path(otherArgs[2]));
        //Wait till job completion
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}