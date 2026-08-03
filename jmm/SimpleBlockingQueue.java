import java.time.Duration;
import java.time.Instant;
import java.util.*;

import java.util.LinkedList;
import java.util.Queue;

class OrderQueue {
    private final Queue<String> orders = new LinkedList<>();
    private final int CAPACITY = 5;

    public synchronized void submitOrder(String order) throws InterruptedException {
        while (orders.size() == CAPACITY) {
            System.out.println("Queue đầy, producer chờ...");
            wait(); // release lock, chờ consumer lấy bớt
        }
        orders.add(order);
        System.out.println("Đã nhận đơn: " + order);
        notifyAll(); // báo cho consumer đang chờ (queue rỗng) biết có hàng
    }

    public synchronized String processOrder() throws InterruptedException {
        while (orders.isEmpty()) {
            System.out.println("Queue rỗng, consumer chờ...");
            wait(); // release lock, chờ producer thêm đơn
        }
        String order = orders.poll();
        notifyAll(); // báo cho producer đang chờ (queue đầy) biết có chỗ trống
        return order;
    }
}

public class OrderSystemDemo {
    public static void main(String[] args) {
        OrderQueue queue = new OrderQueue();

        // Producer: nhận đơn hàng liên tục
        Runnable producer = () -> {
            for (int i = 1; i <= 10; i++) {
                try {
                    queue.submitOrder("Order-" + i);
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };

        // Consumer: xử lý đơn hàng (giả lập gọi API thanh toán chậm)
        Runnable consumer = () -> {
            for (int i = 1; i <= 10; i++) {
                try {
                    String order = queue.processOrder();
                    System.out.println("   -> Đang xử lý " + order);
                    Thread.sleep(300); // xử lý chậm hơn producer
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };

        new Thread(producer, "Producer").start();
        new Thread(consumer, "Consumer").start();
    }
}
