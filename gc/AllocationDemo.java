import java.time.Duration;
import java.time.Instant;

public class AllocationDemo {
    /**
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseSerialGC AllocationDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseParallelGC AllocationDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseG1GC AllocationDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational
     * AllocationDemo
     */
    public static void main(String[] args) throws Exception {
        Instant start = Instant.now();
        while (true) {
            byte[] data = new byte[1024 * 1024];
            Thread.sleep(10);
        }
        Instant end = Instant.now();
        System.out.prinln("Process start = " + start + " and end = " + end + ". Duration = " + Duration.between(start, end));
    }
}
