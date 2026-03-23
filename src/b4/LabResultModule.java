package b4;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import DBContext.connectionMySql;

/**
 * 1. Sự lãng phí tài nguyên của Statement trong vòng lặp:
 * - Với Statement (nối chuỗi), mỗi lần vòng lặp chạy, Database Server phải thực hiện lại
 * toàn bộ quy trình: Kiểm tra cú pháp -> Phân tích (Parse) -> Lập kế hoạch thực thi (Execution Plan)
 * - Nếu có 1.000 kết quả, Database phải "vắt óc" suy nghĩ 1.000 lần cho cùng một công việc giống hệt nhau
 * 2. Tối ưu hóa với PreparedStatement:
 * - PreparedStatement giúp Database chỉ cần phân tích và lập kế hoạch thực thi DUY NHẤT một lần
 * - Các lần sau, Database chỉ việc lấy dữ liệu mới và áp vào kế hoạch đã có sẵn, giúp giảm tải CPU
 * và tăng tốc độ xử lý lên gấp nhiều lần
 */

public class LabResultModule {
    public void insertTestResults(List<String> dataList) {
        Connection conn = connectionMySql.connectionMySql();
        String sql = "INSERT INTO Results(data) VALUES(?)";

        if (conn != null) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                for (String data : dataList) {
                    pstmt.setString(1, data);
                    pstmt.executeUpdate();
                }

                System.out.println("Đã nạp thành công " + dataList.size() + " kết quả xét nghiệm");

            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}