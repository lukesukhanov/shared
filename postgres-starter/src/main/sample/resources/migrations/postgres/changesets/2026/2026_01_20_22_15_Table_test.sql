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

CREATE TRIGGER test_initialize_new_row_trigger
BEFORE INSERT
ON test
FOR EACH ROW
EXECUTE FUNCTION initialize_new_row();

CREATE TRIGGER test_refresh_updated_row_trigger
BEFORE UPDATE
ON test
FOR EACH ROW
EXECUTE FUNCTION refresh_updated_row();
