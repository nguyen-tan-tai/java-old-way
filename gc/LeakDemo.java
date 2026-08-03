import java.time.Duration;
import java.time.Instant;
import java.util.*;

public class LeakDemo {

    private static final Map<String, byte[]> map = new HashMap<>();

    /*
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseSerialGC LeakDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseParallelGC LeakDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseG1GC LeakDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational LeakDemo
     */
    public static void main(String[] args) throws Exception {
        Instant start = Instant.now();
        int i = 0;
        while (true) {
            map.put("key-" + i, new byte[1024 * 1024]);
            i++;
            Thread.sleep(50);
        }
        Instant end = Instant.now();
        System.out.prinln("Process start = " + start + " and end = " + end + ". Duration = " + Duration.between(start, end));
    }
}
