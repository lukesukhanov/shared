--liquibase formatted sql
--changeset lukesukhanov:2026_01_20_22_15

CREATE TABLE test (

    id uuid PRIMARY KEY,
    created_date timestamptz NOT NULL,
    modified_date timestamptz NOT NULL,
    version bigint NOT NULL,

    test text NOT NULL
);

COMMENT ON TABLE test
    IS 'test';

COMMENT ON COLUMN test.id
    IS 'ID записи';

COMMENT ON COLUMN test.created_date
    IS 'Дата создания записи';

COMMENT ON COLUMN test.modified_date
    IS 'Дата последнего изменения записи';

COMMENT ON COLUMN test.version
    IS 'Версия данных';

COMMENT ON COLUMN test.test
    IS 'test';

CREATE TRIGGER initialize_new_row
BEFORE INSERT
ON test
FOR EACH ROW
EXECUTE PROCEDURE initialize_new_row();

CREATE TRIGGER actualize_updated_row
BEFORE UPDATE
ON test
FOR EACH ROW
EXECUTE PROCEDURE actualize_updated_row();
