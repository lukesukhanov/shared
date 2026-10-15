--liquibase formatted sql
--changeset lukesukhanov:2026_01_20_22_05

CREATE FUNCTION initialize_new_row()
RETURNS TRIGGER AS
$$
    BEGIN
        NEW.created_date = current_timestamp;
        NEW.modified_date = current_timestamp;
        NEW.version = 1;
        RETURN NEW;
    END
$$
LANGUAGE plpgsql;

COMMENT ON FUNCTION initialize_new_row
    IS 'Устанавливает created_date, modified_date и version для новой записи';

CREATE FUNCTION actualize_updated_row()
RETURNS TRIGGER AS
$$
    BEGIN
        NEW.modified_date = current_timestamp;
        NEW.version = OLD.version + 1;
        RETURN NEW;
    END
$$
LANGUAGE plpgsql;

COMMENT ON FUNCTION actualize_updated_row
    IS 'Устанавливает modified_date и version для обновлённой записи';
