package ra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ConsoleAlertService {

    private static final Logger log = LoggerFactory.getLogger(ConsoleAlertService.class);

    public void sendConsoleAlert(String orderCode, String licensePlate, String urgencyLevel, String description) {
        // Giả lập lỗi nếu đơn hàng có mã đặc biệt để test trường hợp FAILED
        if ("ERR_TEST_FAIL".equalsIgnoreCase(orderCode)) {
            throw new RuntimeException("Thiết bị phát tín hiệu / Console Log đang bận hoặc gặp sự cố phần cứng!");
        }

        // In khung thông báo nổi bật ra Console Log
        System.err.println("==================================================================");
        System.err.println(" [CẢNH BÁO ĐỎ KHẨN CẤP] - TỔNG KHO ĐIỀU HÀNH ");
        System.err.println("==================================================================");
        System.err.println("• Mức độ khẩn cấp : " + urgencyLevel);
        System.err.println("• Mã đơn hàng     : " + orderCode);
        System.err.println("• Biển số xe      : " + licensePlate);
        System.err.println("• Mô tả sự cố     : " + description);
        System.err.println("==================================================================");

        log.info("Đã phát cảnh báo Console thành công cho đơn hàng: {}", orderCode);
    }
}