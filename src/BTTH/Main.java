package BTTH;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PharmacyManager manager = new PharmacyManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- QUẢN LÝ DƯỢC PHẨM & DOANH THU ---");
            System.out.println("1. Tìm thuốc theo khoảng giá");
            System.out.println("2. Thống kê doanh thu ngày");
            System.out.println("3. Cập nhật kho thuốc");
            System.out.println("4. Thoát");
            System.out.print("Chọn chức năng: ");

            int choice = Integer.parseInt(sc.nextLine());
            if (choice == 4) break;

            switch (choice) {
                case 1:
                    System.out.print("Giá min: "); double min = Double.parseDouble(sc.nextLine());
                    System.out.print("Giá max: "); double max = Double.parseDouble(sc.nextLine());
                    manager.findMedicinesByPriceRange(min, max);
                    break;
                case 2:
                    System.out.print("Nhập ngày (yyyy-mm-dd): ");
                    String date = sc.nextLine();
                    manager.getRevenue(date);
                    break;
                case 3:
                    System.out.print("ID thuốc: "); int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Số lượng thêm: "); int qty = Integer.parseInt(sc.nextLine());
                    manager.updateMedicineStock(id, qty);
                    break;
            }
        }
    }
}