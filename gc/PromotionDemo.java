import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PromotionDemo {

    static List<byte[]> cache = new ArrayList<>();

    /*
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseSerialGC PromotionDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseParallelGC PromotionDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseG1GC PromotionDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational PromotionDemo
     */
    public static void main(String[] args) throws Exception {
        Instant start = Instant.now();
        while (true) {
            byte[] data = new byte[1024 * 1024];
            cache.add(data);
            Thread.sleep(50);
        }
        Instant end = Instant.now();
        System.out.prinln("Process start = " + start + " and end = " + end + ". Duration = " + Duration.between(start, end));
    }
}
