package Main;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 全專案共用的資料庫連線。
 * 連線資訊放在專案根目錄的 db.properties（已列入 .gitignore，請勿提交），
 * 格式請參考 db.properties.example。
 */
public final class Database {
	private static final Path CONFIG = Path.of("db.properties");
	private static Properties config;

	private Database() {
	}

	public static Connection getConnection() throws SQLException {
		Properties p = loadConfig();
		return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.user"),
				p.getProperty("db.password"));
	}

	private static synchronized Properties loadConfig() throws SQLException {
		if (config != null) {
			return config;
		}
		if (!Files.exists(CONFIG)) {
			throw new SQLException("找不到 " + CONFIG.toAbsolutePath() + "，請複製 db.properties.example 並填入連線資訊。");
		}
		Properties p = new Properties();
		try (Reader reader = Files.newBufferedReader(CONFIG, StandardCharsets.UTF_8)) {
			p.load(reader);
		} catch (IOException e) {
			throw new SQLException("無法讀取 db.properties", e);
		}
		for (String key : new String[] { "db.url", "db.user", "db.password" }) {
			if (p.getProperty(key) == null) {
				throw new SQLException("db.properties 缺少設定：" + key);
			}
		}
		config = p;
		return config;
	}
}
