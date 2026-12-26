package edu.unam.springsecurity.passwords;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Muestra en la consola las tablas de db/passwords_demo.sql, sin instalar una base de datos.
 * En IntelliJ: triángulo verde junto a main.
 */
public class VerTablas {
    private static final Path SCRIPT = Path.of("db/passwords_demo.sql");

    public static void main(String[] args) throws Exception {
        String sql = Files.readString(SCRIPT);
        try (Connection base = abrir()) {
            Matcher tabla = Pattern.compile("((?:-- .*\\n)+)?CREATE TABLE (\\w+)").matcher(sql);
            while (tabla.find()) {
                System.out.println("\n" + tabla.group(2));
                if (tabla.group(1) != null) System.out.print(tabla.group(1));
                imprimir(base, tabla.group(2));
            }
        }
    }

    /** Carga el script en una base en memoria, que desaparece al terminar. */
    static Connection abrir() throws SQLException, IOException {
        // Esas tres líneas son para MariaDB; aquí la base ya está creada
        String sql = Files.readString(SCRIPT).replaceAll("(?m)^(DROP DATABASE|CREATE DATABASE|USE) .*$", "");
        Connection base = DriverManager.getConnection("jdbc:h2:mem:;MODE=MariaDB;DATABASE_TO_LOWER=TRUE");
        try (Statement s = base.createStatement()) {
            s.execute(sql);
        }
        return base;
    }

    /** Las contraseñas guardadas en una tabla, en el orden de id: ana, luis, marta y admin. */
    static List<String> contrasenas(Connection base, String tabla) throws SQLException {
        List<String> lista = new ArrayList<>();
        try (Statement s = base.createStatement();
             ResultSet r = s.executeQuery("SELECT contrasena FROM " + tabla + " ORDER BY id")) {
            while (r.next()) lista.add(r.getString(1));
        }
        return lista;
    }

    private static void imprimir(Connection base, String tabla) throws SQLException {
        try (Statement s = base.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM " + tabla)) {
            int columnas = r.getMetaData().getColumnCount();
            while (r.next()) {
                StringBuilder fila = new StringBuilder("  ");
                for (int c = 1; c <= columnas; c++) {
                    fila.append(r.getString(c)).append(c < columnas ? "  |  " : "");
                }
                System.out.println(fila);
            }
        }
    }
}
