package com.dam.ad.app;

import com.dam.ad.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class PrepararBaseDatos {
    public static void main(String[] args) {
        String crearTablaAutor = """
                CREATE TABLE IF NOT EXISTS autor (
                    id SERIAL PRIMARY KEY,
                    nombre VARCHAR(200) NOT NULL UNIQUE
                );
                """;

        String anadirColumnaAutorId = """
                ALTER TABLE libro
                ADD COLUMN IF NOT EXISTS autor_id INT REFERENCES autor(id);
                """;

        String insertarAutores = """
                INSERT INTO autor (nombre) VALUES (?)
                ON CONFLICT (nombre) DO NOTHING;
                """;

        String relacionarLibro = """
                UPDATE libro
                SET autor_id = (SELECT id FROM autor WHERE nombre = ?)
                WHERE isbn = ?;
                """;

        String[] autores = {
                "J. R. R. Tolkien",
                "J. K. Rowling",
                "Ken Follett"
        };

        String[][] relaciones = {
                {"J. R. R. Tolkien", "9780201633610"}, // El Hobbit
                {"J. K. Rowling", "9780132350884"},    // Harry Potter y la Piedra Filosofal
                {"Ken Follett", "9780134685991"}       // Los Pilares de la Tierra
        };

        try (Connection con = Db.getConnection()) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate(crearTablaAutor);
                st.executeUpdate(anadirColumnaAutorId);
            }

            try (PreparedStatement ps = con.prepareStatement(insertarAutores)) {
                for (String nombre : autores) {
                    ps.setString(1, nombre);
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = con.prepareStatement(relacionarLibro)) {
                for (String[] rel : relaciones) {
                    String nombreAutor = rel[0];
                    String isbn = rel[1];
                    ps.setString(1, nombreAutor);
                    ps.setString(2, isbn);
                    int filas = ps.executeUpdate();
                    if (filas > 0) {
                        System.out.println("ISBN " + isbn + " relacionado con " + nombreAutor + " (filas actualizadas: " + filas + ")");
                    } else {
                        System.out.println("AVISO: No se encontró ningún libro con ISBN " + isbn);
                    }
                }
            }

            System.out.println("Preparación de la base de datos terminada correctamente.");

        } catch (SQLException e) {
            throw new RuntimeException("Error preparando la base de datos", e);
        }
    }
}