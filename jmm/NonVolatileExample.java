import java.time.Duration;
import java.time.Instant;
import java.util.*;

class NonVolatileExample {
    static boolean stop = false;

    public static void main(String[] args) throws Exception {
        new Thread(() -> {
            while (!stop) {
            }
            System.out.println("Stopped");
        }).start();

        Thread.sleep(1000);
        System.out.println("stop=" + stop);
        stop = true;
    }
}
