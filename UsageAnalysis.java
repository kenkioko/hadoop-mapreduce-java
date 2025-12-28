import java.io.IOException;

import javax.naming.Context;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;


public class UsageAnalysis {

    /**
     * Mapper Class
     * Input:  <Object, Text>   (line offset, "year usage")
     * Output: <Text, IntWritable> (year, usage)
     */
    public static class UsageMapper
            extends Mapper<Object, Text, Text, IntWritable> {

        private final Text year = new Text();
        private final IntWritable usage = new IntWritable();

        @Override
        public void map(Object key, Text value, Context context)
                throws IOException, InterruptedException {

            String[] parts = value.toString().trim().split("\\s+");
            if (parts.length == 2) {
                year.set(parts[0]);
                usage.set(Integer.parseInt(parts[1]));
                context.write(year, usage);
            }
        }
    }

    /**
     * Reducer Class
     * Computes global minimum and maximum usage.
     * Output ONLY:
     *   min    year:value
     *   max    year:value
     */
    public static class UsageReducer
            extends Reducer<Text, IntWritable, Text, Text> {

        private int globalMin = Integer.MAX_VALUE;
        private int globalMax = Integer.MIN_VALUE;
        private String minYear = "";
        private String maxYear = "";

        @Override
        public void reduce(Text key, Iterable<IntWritable> values, Context context)
                throws IOException, InterruptedException {

            int sum = 0;
            for (IntWritable val : values) {
                sum += val.get();
            }

            if (sum < globalMin) {
                globalMin = sum;
                minYear = key.toString();
            }

            if (sum > globalMax) {
                globalMax = sum;
                maxYear = key.toString();
            }
        }

        @Override
        protected void cleanup(Context context)
                throws IOException, InterruptedException {

            context.write(new Text("min"),
                    new Text(minYear + ":" + globalMin));

            context.write(new Text("max"),
                    new Text(maxYear + ":" + globalMax));
        }
    }

    /**
     * Driver Method
     */
    public static void main(String[] args) throws Exception {

        if (args.length != 2) {
            System.err.println("Usage: UsageAnalysis <input path> <output path>");
            System.exit(-1);
        }

        Configuration conf = new Configuration();
        Job job = Job.getInstance(conf, "Usage Analysis - Min and Max");

        job.setJarByClass(UsageAnalysis.class);
        job.setMapperClass(UsageMapper.class);
        job.setReducerClass(UsageReducer.class);

        /* Mapper output types */
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(IntWritable.class);

        /* Reducer (final) output types */
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);

        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));

        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
