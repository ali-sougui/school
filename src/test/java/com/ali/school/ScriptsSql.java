package com.ali.school;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

/**
 * Exécute un script de {@code scripts/} comme le ferait psql, en remplaçant les variables
 * {@code :'nom'} (texte) et {@code :nom} (nombre). Permet de tester les vrais scripts d'exploitation.
 */
public final class ScriptsSql {

	private ScriptsSql() {
	}

	public static void executer(DataSource dataSource, String script, Map<String, String> variables) {
		try {
			String sql = Files.readString(Path.of("scripts", script), StandardCharsets.UTF_8);
			for (var variable : variables.entrySet()) {
				String texte = "'" + variable.getValue().replace("'", "''") + "'";
				sql = sql.replace(":'" + variable.getKey() + "'", texte);
				sql = sql.replace(":" + variable.getKey(), variable.getValue());
			}
			try (Connection connexion = dataSource.getConnection()) {
				ScriptUtils.executeSqlScript(connexion, new ByteArrayResource(sql.getBytes(StandardCharsets.UTF_8)));
			}
		}
		catch (IOException | SQLException e) {
			throw new IllegalStateException("Échec du script " + script, e);
		}
	}

}
