package ra;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidentETLService {

    private static final Logger log = LoggerFactory.getLogger(IncidentETLService.class);

    private final IncidentRepository incidentRepository;
    private final ConsoleAlertService consoleAlertService;

    public IncidentETLService(IncidentRepository incidentRepository, ConsoleAlertService consoleAlertService) {
        this.incidentRepository = incidentRepository;
        this.consoleAlertService = consoleAlertService;
    }

    /**
     * Xử lý luồng End-to-End từ tin nhắn thô
     */
    public IncidentReport processIncidentMessage(IncidentReport rawIncident) {
        // Pha 1: Lưu thông tin sự cố vào DB với trạng thái PENDING
        rawIncident.setNotificationStatus(IncidentReport.NotificationStatus.PENDING);
        IncidentReport savedReport = incidentRepository.save(rawIncident);
        log.info("Phase 1: Đã lưu thành công sự cố vào DB với ID: {}", savedReport.getId());

        // Kiểm tra mức độ khẩn cấp
        String urgency = savedReport.getUrgencyLevel();
        if ("HIGH".equalsIgnoreCase(urgency) || "CRITICAL".equalsIgnoreCase(urgency)) {
            try {
                // Kích hoạt tiến trình phát cảnh báo ra Console
                consoleAlertService.sendConsoleAlert(
                        savedReport.getOrderCode(),
                        savedReport.getLicensePlate(),
                        savedReport.getUrgencyLevel(),
                        savedReport.getDescription()
                );

                // Nếu thành công, cập nhật trạng thái SUCCESS
                savedReport.setNotificationStatus(IncidentReport.NotificationStatus.SUCCESS);
                log.info("Phase 2: Trạng thái thông báo cập nhật thành công: SUCCESS");

            } catch (Exception e) {
                // Cô lập lỗi: Bắt ngoại lệ để không làm rollback dữ liệu ở DB
                log.error("Phase 2 LỖI: Không thể phát cảnh báo ra console cho đơn hàng {}. Lý do: {}",
                        savedReport.getOrderCode(), e.getMessage());

                // Đánh dấu trạng thái thông báo là FAILED để kỹ thuật viên xử lý thủ công
                savedReport.setNotificationStatus(IncidentReport.NotificationStatus.FAILED);
            }
        } else {
            // Mức độ thường (LOW, MEDIUM), không cần cảnh báo đỏ
            savedReport.setNotificationStatus(IncidentReport.NotificationStatus.NOT_REQUIRED);
            log.info("Sự cố mức độ thấp, không yêu cầu phát cảnh báo đỏ.");
        }

        // Lưu cập nhật trạng thái cuối cùng (SUCCESS / FAILED / NOT_REQUIRED) vào DB
        return incidentRepository.save(savedReport);
    }
}