package com.ues.parcial3.repository;

import com.ues.parcial3.domain.FileRecord;
import com.ues.parcial3.domain.FileStatus;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcFileRepository implements FileRepository {

    private static final String SELECT_COLUMNS = """
            id, nombre_original, s3_key_entrada, s3_key_salida, tamano_bytes,
            tipo_mime, fecha_subida, estado, ancho, alto, num_paginas, num_palabras,
            hash_sha256, hash_azure, mensaje_error, fecha_actualizacion
            """;

    private static final RowMapper<FileRecord> FILE_ROW_MAPPER = (resultSet, rowNumber) ->
            new FileRecord(
                    resultSet.getInt("id"),
                    resultSet.getString("nombre_original"),
                    resultSet.getString("s3_key_entrada"),
                    resultSet.getString("s3_key_salida"),
                    resultSet.getLong("tamano_bytes"),
                    resultSet.getString("tipo_mime"),
                    toLocalDateTime(resultSet.getTimestamp("fecha_subida")),
                    FileStatus.valueOf(resultSet.getString("estado")),
                    (Integer) resultSet.getObject("ancho"),
                    (Integer) resultSet.getObject("alto"),
                    (Integer) resultSet.getObject("num_paginas"),
                    (Integer) resultSet.getObject("num_palabras"),
                    resultSet.getString("hash_sha256"),
                    resultSet.getString("hash_azure"),
                    resultSet.getString("mensaje_error"),
                    toLocalDateTime(resultSet.getTimestamp("fecha_actualizacion")));

    private final JdbcTemplate jdbcTemplate;

    public JdbcFileRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<FileRecord> findAll() {
        return jdbcTemplate.query(
                "SELECT " + SELECT_COLUMNS + " FROM archivos ORDER BY fecha_subida DESC, id DESC",
                FILE_ROW_MAPPER);
    }

    @Override
    public Optional<FileRecord> findById(Integer id) {
        return jdbcTemplate.query(
                        "SELECT " + SELECT_COLUMNS + " FROM archivos WHERE id = ?",
                        FILE_ROW_MAPPER,
                        id)
                .stream()
                .findFirst();
    }

    @Override
    public FileRecord insert(FileRecord file) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO archivos
                    (nombre_original, s3_key_entrada, tamano_bytes, tipo_mime, estado)
                    VALUES (?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, file.originalName());
            statement.setString(2, file.inputS3Key());
            statement.setLong(3, file.sizeBytes());
            statement.setString(4, file.mimeType());
            statement.setString(5, file.status().name());
            return statement;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("La base de datos no devolvió el id del archivo creado.");
        }
        return findById(generatedId.intValue())
                .orElseThrow(() -> new IllegalStateException("No se pudo recuperar el archivo recién creado."));
    }

    private static java.time.LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
