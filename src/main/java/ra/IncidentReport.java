package ra;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "incident_reports")
@Data
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderCode;
    private String licensePlate;
    private String urgencyLevel; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(length = 1000)
    private String description;

    private LocalDateTime incidentTime;

    @Enumerated(EnumType.STRING)
    private NotificationStatus notificationStatus;

    public enum NotificationStatus {
        PENDING,       // Đang chờ xử lý / mới lưu DB lần 1
        SUCCESS,       // Phát cảnh báo thành công
        FAILED,        // Phát cảnh báo thất bại (do lỗi hệ thống/thiết bị)
        NOT_REQUIRED   // Mức độ thường, không cần phát cảnh báo đỏ
    }
}