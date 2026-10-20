--liquibase formatted sql
--changeset lukesukhanov:2026_01_20_22_05 splitStatements:false

CREATE FUNCTION initialize_new_row()
RETURNS TRIGGER AS
$$
    BEGIN
        NEW.created_date := current_timestamp;
        NEW.modified_date := current_timestamp;
        NEW.version := 1;
        RETURN NEW;
    END;
$$
LANGUAGE plpgsql;

COMMENT ON FUNCTION initialize_new_row()
    IS 'Устанавливает created_date, modified_date и version для новой записи';

CREATE FUNCTION refresh_updated_row()
RETURNS TRIGGER AS
$$
    BEGIN
        IF NEW.id IS DISTINCT FROM OLD.id THEN
            RAISE EXCEPTION 'Changing id is not allowed';
        END IF;
        NEW.created_date := OLD.created_date;
        NEW.modified_date := current_timestamp;
        NEW.version := OLD.version + 1;
        RETURN NEW;
    END;
$$
LANGUAGE plpgsql;

COMMENT ON FUNCTION refresh_updated_row()
    IS 'Запрещает изменение id, сохраняет created_date, устанавливает modified_date и version для обновлённой записи';
