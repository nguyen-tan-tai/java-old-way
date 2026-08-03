import java.time.Duration;
import java.time.Instant;

public class EscapeDemo {
    static int calculate() {
        Point p = new Point(10, 20);
        return p.x + p.y;
    }

    /*
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseSerialGC EscapeDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseParallelGC EscapeDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseG1GC EscapeDemo
     * java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational EscapeDemo
     */
    public static void main(String[] args) {
        Instant start = Instant.now();
        long sum = 0;
        for (int i = 0; i < 100000000; i++) {
            sum += calculate();
        }
        System.out.println(sum);
        Instant end = Instant.now();
        System.out.prinln("Process start = " + start + " and end = " + end + ". Duration = " + Duration.between(start, end));
    }
}

class Point {
    int x;
    int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
