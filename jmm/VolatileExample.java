import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Ví dụ minh họa volatile keyword và tính chất Visibility và Happen-Before trong Java Memory Model
 * 
 * volatile keyword đảm bảo:
 * 1. VISIBILITY: Khi một thread ghi dữ liệu vào volatile variable, tất cả thread khác 
 *    sẽ thấy giá trị mới đó ngay lập tức (không bị cache trong CPU register/L1 cache)
 * 2. HAPPEN-BEFORE: Ghi vào volatile variable happen-before các lần đọc tiếp theo
 *    - Mọi lệnh trước khi ghi vào volatile variable sẽ hoàn thành trước khi ghi đó
 *    - Mọi lệnh sau khi đọc volatile variable sẽ chỉ thực thi sau khi đọc hoàn thành
 */
public class VolatileExample {

    /**
     * volatile boolean stop:
     * - Nếu không có volatile: Worker thread có thể cache giá trị stop=false trong register,
     *   dẫn đến infinite loop ngay cả khi main thread đã set stop=true
     * - Với volatile: Memory barrier được thêm, buộc CPU phải ghi trực tiếp vào main memory
     *   và worker thread phải đọc từ main memory mỗi lần kiểm tra
     */
    static volatile boolean stop = false;

    public static void main(String[] args) throws Exception {
        // Worker thread - Đọc giá trị volatile variable stop
        Thread t = new Thread(() -> {
            System.out.println("Worker started");
            // Vòng lặp này phụ thuộc vào việc đọc volatile variable 'stop'
            // Mỗi lần kiểm tra (!stop), thread buộc phải:
            // 1. Tải giá trị mới nhất từ main memory (không dùng cached value)
            // 2. Áp dụng memory barrier để đảm bảo visibility
            while (!stop) {
                // Busy-wait loop - không có tối ưu hóa
                // Trong thực tế, nên sử dụng wait/notify hoặc Lock thay vì busy-wait
            }
            System.out.println("Stopped");
        });
        t.start();
        
        // Main thread chờ 3 giây
        Thread.sleep(3000);
        
        // ===== HAPPEN-BEFORE RELATIONSHIP =====
        // Tại thời điểm này, main thread thực hiện ghi volatile variable
        System.out.println("Stopping...");
        
        // GIAO ĐIỂM QUAN TRỌNG: Ghi vào volatile variable
        // Happen-Before rules:
        // 1. Mọi lệnh TRƯỚC dòng này (println "Stopping...") happen-before ghi vào stop
        // 2. Mọi lệnh SAU lần đọc stop từ worker thread happen-after ghi vào stop
        // 3. Bộ nhớ được flush: main thread ghi stop=true trực tiếp vào main memory
        // 4. Memory barrier tại đây đảm bảo tất cả thread khác nhìn thấy giá trị mới
        stop = true;
        
        // Worker thread sẽ thoát khỏi while loop vì nó sẽ đọc được stop=true
        // từ main memory thay vì giá trị cached
    }
}
