package Main.UserPage;

import Main.Database;
import java.sql.*;

import java.awt.BorderLayout;
import java.util.ArrayList;

import javax.swing.JPanel;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Pair;

public class QAPageForUser extends JPanel {
	private JFXPanel jfxPanel;
	private Accordion accordion;
	private ArrayList<String> questions;
	private ArrayList<String> answers;

	public QAPageForUser() {

		setLayout(new BorderLayout());

		// 初始化 JFXPanel
		jfxPanel = new JFXPanel();
		add(jfxPanel, BorderLayout.CENTER);

		// 啟動 JavaFX UI
		Platform.runLater(() -> initFX(jfxPanel));

	}

	private void initFX(JFXPanel fxPanel) {
		VBox contentBox = new VBox(10);
		contentBox.setStyle("-fx-padding: 20;");

		// [1] 標題列 + 新增按鈕
		HBox headerBox = new HBox();
		headerBox.setSpacing(10);
		headerBox.setAlignment(Pos.CENTER_LEFT);

		// 建立標題 Label
		Label titleLabel = new Label("Q&A");
		titleLabel.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 40));

		// 加上彈性空間（把右邊的按鈕推到右邊）
		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);
		
		//重新載入按鈕
		Button reloadBtn = new Button("重載");

		// 加到 HBox（順序很重要）
		headerBox.getChildren().addAll(titleLabel, spacer, reloadBtn);

		contentBox.getChildren().add(headerBox);

		accordion = new Accordion();

		// 示範用
		/*
		 * for (int i = 1; i <= 2; i++) { TitledPane pane = createQuestionPane("問題" + i,
		 * "答案" + i); accordion.getPanes().add(pane); }
		 */

		contentBox.getChildren().add(accordion);

		// [3] 放進 ScrollPane
		ScrollPane scrollPane = new ScrollPane(contentBox);
		scrollPane.setFitToWidth(true);
		scrollPane.setStyle("-fx-background: #ffffff;");

		Scene scene = new Scene(scrollPane, 500, 400);
		fxPanel.setScene(scene);

		// 底部欄位
		HBox bottomBox = new HBox();
		bottomBox.setSpacing(10);
		bottomBox.setAlignment(Pos.CENTER_LEFT);

		// 返回按鈕
		Button returnBtn = new Button("返回");

		bottomBox.getChildren().add(returnBtn);

		contentBox.getChildren().add(bottomBox);

		// 載入資料庫
		load();

		// 返回按鈕的反應
		returnBtn.setOnAction(e -> {
			UserPage.getCardLayout().show(UserPage.getMainPanel(), "使用者頁面");
		});
		
		//
		reloadBtn.setOnAction(e->{
			load();
		});
	}

	// 新增問題和答案以及修改按鈕
	private TitledPane createQuestionPane(String question, String answer) {
		// 問題與答案的 Label
		Label questionLabel = new Label(question);
		Label answerLabel = new Label(answer);
		answerLabel.setWrapText(true);
		answerLabel.setMaxWidth(400);

		// 標題區域（問題 + 修改鈕 + 刪除紐）
		HBox titleBox = new HBox(10, questionLabel);
		titleBox.setStyle("-fx-alignment: center-left;");
		titleBox.setPadding(new Insets(5));

		// 答案區域
		VBox contentBox = new VBox(answerLabel);
		contentBox.setPadding(new Insets(5));

		// TitledPane
		TitledPane pane = new TitledPane();
		pane.setGraphic(titleBox);
		pane.setContent(contentBox);

		return pane;
	}

	private void load() {
		accordion.getPanes().clear();
		
		String sql = "SELECT Question, Answer FROM `Q&A`"; // 請把 your_table_name 換成你的資料表名稱

		try (Connection conn = Database.getConnection()) {
			System.out.println("DB Connected.");

			Statement stat = conn.createStatement();
			ResultSet rs = stat.executeQuery(sql);

			while (rs.next()) {
				String question = rs.getString("Question");
				String answer = rs.getString("Answer");

				// 創造面板
				TitledPane pane = createQuestionPane(question, answer);

				// 加入至面板
				accordion.getPanes().add(pane);
			}

			stat.close();

			System.out.println("Data Loaded.");

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}