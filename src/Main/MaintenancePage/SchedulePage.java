package Main.MaintenancePage;

import Main.Database;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SchedulePage extends JPanel{
	
	private JPanel calendarPanel;
    private JLabel monthLabel;
    private LocalDate currentDate;
    

	public SchedulePage() {
		
		 setLayout(new BorderLayout());
		 
		 	//抓現在的日期
	        currentDate = LocalDate.now();

	        //上面(目前月份 + 上下個月按鈕)
	        JPanel headerPanel = new JPanel(new BorderLayout());
	        JButton preButton = new JButton("<");
	        JButton nextButton = new JButton(">");
	        monthLabel = new JLabel("", SwingConstants.CENTER); //讓字可以置中，這個很重要、、、
	        
	        //按上個月按鈕後更新月曆
	        preButton.addActionListener(e -> {
	            currentDate = currentDate.minusMonths(1);
	            updateCalendar();
	        });
	        
	        //按下個月按鈕後更新月曆
	        nextButton.addActionListener(e -> {
	            currentDate = currentDate.plusMonths(1);
	            updateCalendar();
	        });

	        headerPanel.add(preButton, BorderLayout.WEST);
	        headerPanel.add(monthLabel, BorderLayout.CENTER);
	        headerPanel.add(nextButton, BorderLayout.EAST);

	        add(headerPanel, BorderLayout.NORTH);

	        //月曆設定
	        calendarPanel = new JPanel(new GridLayout(0, 7));
	        add(calendarPanel, BorderLayout.CENTER);
	        
	        updateCalendar();
	        
	        //回上一頁的按鈕(右下角)
	        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
	        JButton backButton = new JButton("返回");
	        backButton.addActionListener(e -> {
	            MaintenancePage.getCardLayout().show(MaintenancePage.getMainPanel(), "MaintenancePage");
	        });
	        bottomPanel.add(backButton);
	        add(bottomPanel, BorderLayout.SOUTH); 
		}

		private void updateCalendar() {
			//先清空
		    calendarPanel.removeAll();
		    
		    //更新月份
		    String monthName = currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault());
	        monthLabel.setText(monthName + " " + currentDate.getYear());

		    YearMonth yearMonth = YearMonth.from(currentDate);	//得年跟月
		    LocalDate firstOfMonth = yearMonth.atDay(1);	//找到第一天
		    int daysInMonth = yearMonth.lengthOfMonth();	//這個月有幾天
		    int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue();	//這個月第一天是星期幾

		    //最上面加入星期
		    String[] weekDays = {"日","一", "二", "三", "四", "五", "六"};
		    for (String dayName : weekDays) {
		        JLabel label = new JLabel(dayName, SwingConstants.CENTER);
		        label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 12));
		        calendarPanel.add(label);
		    }

		    //加空白對齊第一天，對齊真的真的很重要、、
		    int offset = (firstDayOfWeek % 7);
		    for (int i = 0; i < offset; i++) {
		        calendarPanel.add(new JLabel(""));
		    }

		    //加入那個月每一天的按鈕
		    for (int day = 1; day <= daysInMonth; day++) {
		        LocalDate date = yearMonth.atDay(day);
		        JButton dayButton = new JButton(String.valueOf(day));
		        dayButton.addActionListener(e -> showCaseDetail(date));
		        calendarPanel.add(dayButton);
		    }
		    
		    //更新整個月曆
		    calendarPanel.revalidate();
		    calendarPanel.repaint();
		}

		//一天可能有好幾個案件，先選案件再看內容
		private record DayCase(int id, String category, String location, String place, String situation, String status) {
			@Override
			public String toString() {	//選單上顯示的文字
				return "編號 " + id + "：" + location + " " + place + "（" + category + "）";
			}
		}

		private List<DayCase> loadCases(LocalDate date) throws SQLException {
		    String sql = """
		        SELECT reports.id, reports.description_place, reports.description_situation, reports.status,
		               location.name AS location_name, categories.name AS category_name
		        FROM accepted_cases
		        JOIN reports ON accepted_cases.report_id = reports.id
		        JOIN location ON reports.location_id = location.id
		        JOIN categories ON reports.category_id = categories.id
		        WHERE DATE(accepted_cases.accepted_at) = ?
		        ORDER BY accepted_cases.accepted_at, reports.id
		    """;

		    List<DayCase> cases = new ArrayList<>();
		    try (Connection conn = Database.getConnection();
		         PreparedStatement stmt = conn.prepareStatement(sql)) {
		        stmt.setDate(1, java.sql.Date.valueOf(date));
		        try (ResultSet rs = stmt.executeQuery()) {
		            while (rs.next()) {
		                cases.add(new DayCase(rs.getInt("id"), rs.getString("category_name"), rs.getString("location_name"),
		                        rs.getString("description_place"), rs.getString("description_situation"), rs.getString("status")));
		            }
		        }
		    }
		    return cases;
		}

		//案件的詳細內容
		private void showCaseDetail(LocalDate date) {
		    try {
		        List<DayCase> cases = loadCases(date);
		        if (cases.isEmpty()) {	//沒找到案件的話
		            JOptionPane.showMessageDialog(this, "這天沒有案件資料！", "查無資料", JOptionPane.INFORMATION_MESSAGE);
		            return;
		        }

		        DayCase selected = cases.get(0);
		        if (cases.size() > 1) {
		            selected = (DayCase) JOptionPane.showInputDialog(this, date + " 共有 " + cases.size() + " 個案件，請選擇：",
		                    "選擇案件", JOptionPane.QUESTION_MESSAGE, null, cases.toArray(), selected);
		            if (selected == null) {	//按取消
		                return;
		            }
		        }

		        String message = "日期: " + date
		                + "\n案件編號: " + selected.id()
		                + "\n報修類別: " + selected.category()
		                + "\n地點: " + selected.location() + " - " + selected.place()
		                + "\n狀況描述: " + selected.situation()
		                + "\n維修進度: " + selected.status();

		        int option = JOptionPane.showConfirmDialog(this, message + "\n\n是否要回報進度？", "案件資訊", JOptionPane.YES_NO_OPTION);
		        if (option == JOptionPane.YES_OPTION) {
		            showStatusUpdateDialog(selected);	//用來改維修進度
		        }
		    } catch (SQLException e) {
		        e.printStackTrace();
		        JOptionPane.showMessageDialog(this, "資料庫錯誤：" + e.getMessage());
		    }
		}

		//更新維修進度
		private void showStatusUpdateDialog(DayCase selected) {
		    JComboBox<String> statusBox = new JComboBox<>(new String[] { "尚未維修", "維修中", "維修完成" });
		    statusBox.setSelectedItem(selected.status());

		    JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
		    panel.add(new JLabel("請選擇案件 " + selected.id() + " 的維修狀態："));
		    panel.add(statusBox);

		    int result = JOptionPane.showConfirmDialog(this, panel, "回報進度", JOptionPane.OK_CANCEL_OPTION);
		    if (result != JOptionPane.OK_OPTION) {
		        return;
		    }

		    String status = (String) statusBox.getSelectedItem();
		    try (Connection conn = Database.getConnection();
		         PreparedStatement stmt = conn.prepareStatement("UPDATE reports SET status = ? WHERE id = ?")) {
		        stmt.setString(1, status);
		        stmt.setInt(2, selected.id());	//用案件編號更新，同一天有多筆也不會改錯

		        if (stmt.executeUpdate() > 0) {
		            JOptionPane.showMessageDialog(this, "進度已更新為：" + status);
		        } else {
		            JOptionPane.showMessageDialog(this, "找不到案件或更新失敗。");
		        }
		    } catch (SQLException e) {
		        e.printStackTrace();
		        JOptionPane.showMessageDialog(this, "資料庫錯誤：" + e.getMessage());
		    }
		}
	}
