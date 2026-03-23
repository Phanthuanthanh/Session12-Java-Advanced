package b1;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import DBContext.connectionMySql;

/**
 * 1. Tại sao PreparedStatement là "tấm khiên"? 
 * - Vì nó tách biệt hoàn toàn giữa "Câu lệnh SQL" và "Dữ liệu người dùng"
 * 2. Cơ chế Pre-compiled (Biên dịch trước):
 * - Hệ thống gửi khung SQL (chứa dấu ?) lên Database để kiểm tra cú pháp và khóa logic lại trước
 * - Khi truyền dữ liệu vào (Parameter Binding), Database chỉ coi đó là các chuỗi ký tự thuần túy
 * - Kẻ tấn công nhập ' OR '1'='1' sẽ không thể thay đổi được cấu trúc lệnh SELECT ban đầu
 */

public class DoctorLoginModule {

    // PHẦN 2 - THỰC THI: Viết lại đoạn code đăng nhập an toàn
    public void login(String doctorCode, String password) {
        Connection conn = connectionMySql.connectionMySql();

        String sql = "SELECT * FROM Doctors WHERE code = ? AND pass = ?";

        if (conn != null) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, doctorCode);
                pstmt.setString(2, password);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Đăng nhập thành công");
                    } else {
                        System.out.println("Thông tin đăng nhập không chính xác");
                    }
                }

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