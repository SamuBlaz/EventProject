-- Corrige la tabla user_events para permitir varios participantes por evento.
-- La restricción UKncvma95ijat3rundum6i70vq6 puede estar solo sobre event_id,
-- permitiendo solo 1 fila por evento (creador + 1 participante). Se elimina aquí.
-- Ejecutar en la base EventProject (MySQL o phpMyAdmin).

ALTER TABLE user_events DROP INDEX UKncvma95ijat3rundum6i70vq6;

-- Si la tabla no tiene clave primaria, añádela (opcional; si falla, ya existía):
-- ALTER TABLE user_events ADD PRIMARY KEY (event_id, user_id);
