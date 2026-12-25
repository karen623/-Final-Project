package Main;

import Main.UserPage.ReportPage;
import Main.MaintenancePage.*;
import javafx.application.Platform;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import Main.StartPage.StartPage;

public class Main {
    public static void main(String[] args) {
        // 初始化 JavaFX Toolkit，只執行一次就好
    	//new Main.UserPage.ReportPage();
    	
        // 返回首頁會關閉原視窗，避免 JavaFX 跟著結束，讓之後開啟的頁面變成空白
        Platform.setImplicitExit(false);
        Platform.startup(() -> {
            // 再用 SwingUtilities 啟動你的 Swing UI
            SwingUtilities.invokeLater(() -> {
                try (Connection conn = Database.getConnection()) {
                    new StartPage();
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "無法連線到資料庫：\n" + e.getMessage(), "連線失敗", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            });
        });
    }
}


