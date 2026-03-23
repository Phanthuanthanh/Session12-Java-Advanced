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

            try {
                int choice = Integer.parseInt(sc.nextLine());
                if (choice == 4) break;

                switch (choice) {
                    case 1:
                        try {
                            System.out.print("Giá min: ");
                            double min = Double.parseDouble(sc.nextLine());
                            System.out.print("Giá max: ");
                            double max = Double.parseDouble(sc.nextLine());
                            
                            if (min < 0 || max < 0) {
                                System.out.println("Giá không thể âm");
                                break;
                            }
                            if (min > max) {
                                System.out.println("Giá min phải <= giá max");
                                break;
                            }
                            manager.findMedicinesByPriceRange(min, max);
                        } catch (NumberFormatException e) {
                            System.out.println("Vui lòng nhập số hợp lệ");
                        }
                        break;
                    case 2:
                        try {
                            System.out.print("Nhập ngày (yyyy-mm-dd): ");
                            String date = sc.nextLine();
                            manager.getRevenue(date);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Định dạng ngày không hợp lệ (yyyy-mm-dd)");
                        }
                        break;
                    case 3:
                        try {
                            System.out.print("ID thuốc: ");
                            int id = Integer.parseInt(sc.nextLine());
                            System.out.print("Số lượng thêm: ");
                            int qty = Integer.parseInt(sc.nextLine());
                            
                            if (id <= 0) {
                                System.out.println("ID thuốc phải > 0");
                                break;
                            }
                            if (qty < 0) {
                                System.out.println("Số lượng không thể âm");
                                break;
                            }
                            manager.updateMedicineStock(id, qty);
                        } catch (NumberFormatException e) {
                            System.out.println("Vui lòng nhập số hợp lệ");
                        }
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ (1-4)");
                }
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số hợp lệ cho chức năng");
            }
        }
        sc.close();
    }
}