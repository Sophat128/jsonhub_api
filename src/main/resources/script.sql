-- For Generate UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create the user_tb table
DROP TABLE IF EXISTS app_user CASCADE;
CREATE TABLE IF NOT EXISTS app_user (
    user_id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
    full_name varchar(255),
    username varchar(255) UNIQUE NOT NULL,
    email varchar(255) UNIQUE NOT NULL,
    password varchar(255) NOT NULL,
    profile_image varchar(255),
    cover_image varchar(255),
    created_at timestamp,
    updated_at timestamp,
    is_verify boolean DEFAULT false
);

-- Create the role table
DROP TABLE IF EXISTS role CASCADE;
CREATE TABLE IF NOT EXISTS role(
    role_id uuid default gen_random_uuid() primary key ,
    role_name varchar(10)
);

INSERT INTO role (role_name)
VALUES ('ROLE_OWNER'),
       ('ROLE_USER');

-- Create the user_role table
DROP TABLE IF EXISTS user_role CASCADE;
CREATE TABLE IF NOT EXISTS user_role(
    role_id uuid references role on delete cascade on update cascade ,
    user_id uuid references app_user on delete cascade on update cascade
);

-- Create the trigger function
CREATE OR REPLACE FUNCTION assign_user_role_trigger()
    RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO user_role(role_id, user_id)
    SELECT role_id, NEW.user_id
    FROM role
    WHERE role_name = 'ROLE_USER';

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

drop trigger if exists register_user_trigger on app_user cascade;
CREATE TRIGGER register_user_trigger
    AFTER INSERT ON app_user
    FOR EACH ROW
EXECUTE FUNCTION assign_user_role_trigger();



-- Create temp_otp
DROP TABLE IF EXISTS temp_otp CASCADE;
CREATE TABLE IF NOT EXISTS temp_otp(
    temp_id serial4 primary key,
    otp_code int4,
    expired_date timestamp,
    user_id uuid references app_user ON DELETE CASCADE ON UPDATE CASCADE
);

--Create the pre-defined table
DROP TABLE IF EXISTS predefined_endpoint CASCADE;
CREATE TABLE IF NOT EXISTS predefined_endpoint(
    predefined_id serial4 primary key,
    predefined_name varchar(100),
    predefined_data json,
    user_id uuid references app_user
);

-- Create the projects table
DROP TABLE IF EXISTS project CASCADE;
CREATE TABLE IF NOT EXISTS project (
    project_id uuid PRIMARY KEY,
    project_name varchar(255),
    api_key varchar(50),
    authentication_method varchar(50),
    is_public boolean default true,
    created_date timestamp,
    updated_date timestamp
);

-- Create the controller table
DROP TABLE IF EXISTS controller CASCADE;
CREATE TABLE IF NOT EXISTS controller(
    controller_id uuid default gen_random_uuid() primary key,
    controller_name varchar(255),
    created_date timestamp,
    updated_date timestamp,
    user_id uuid references app_user,
    project_id uuid references project on delete cascade on update cascade
);

-- Create the favourite table
DROP TABLE IF EXISTS favorite CASCADE;
CREATE TABLE IF NOT EXISTS favorite(
    user_id uuid references app_user,
    project_id uuid references project
);

-- Create the project_user table
DROP TABLE IF EXISTS project_user CASCADE;
CREATE TABLE IF NOT EXISTS project_user (
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE,
    project_id uuid REFERENCES project ON DELETE CASCADE ON UPDATE CASCADE,
    group_role varchar(255),
    sub_role varchar(255)
);

-- Create the endpoint_tb table
DROP TABLE IF EXISTS endpoint;
CREATE TABLE IF NOT EXISTS endpoint (
    endpoint_id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
    endpoint_url uuid NOT NULL,
    request_body json,
    response_body json,
    header json,
    method varchar default 'GET',
    created_date timestamp,
    updated_date timestamp,
    mock_identify varchar(255),
    path varchar(255),
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE,
    controller_id uuid REFERENCES controller ON DELETE CASCADE ON UPDATE CASCADE
);

-- Create the token_tb table
DROP TABLE IF EXISTS token_tb;
CREATE TABLE IF NOT EXISTS token_tb(
    bearer_token text,
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE
);

-- drop trigger if exists set_group_roles_trigger ON project CASCADE ;
-- drop trigger if exists set_group_roles_trigger ON project_user CASCADE;
--
-- -- Create the set_group_roles function
-- CREATE OR REPLACE FUNCTION set_group_roles() RETURNS TRIGGER AS $$
-- BEGIN
--     IF tg_op = 'INSERT' AND TG_TABLE_NAME = 'project' THEN
--         INSERT INTO project_user (user_id, project_id, group_roles, sub_roles)
--         VALUES (NEW.user_id, NEW.project_id, 'OWNER', 'OWNER');
-- END IF;
-- RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;
--
--
-- -- Create the set_group_roles_trigger trigger for the projects table
-- CREATE TRIGGER set_group_roles_trigger
-- AFTER INSERT ON project
-- FOR EACH ROW
-- EXECUTE FUNCTION set_group_roles();
--
--
-- drop trigger if exists set_user_roles_trigger on user_role CASCADE;
-- drop trigger if exists set_user_roles_trigger on user_role CASCADE;
-- -- Create the set_user_roles function
-- CREATE OR REPLACE FUNCTION set_user_roles() RETURNS TRIGGER AS $$
-- BEGIN
--     IF tg_op = 'INSERT' AND TG_TABLE_NAME = 'user_role' THEN
--         INSERT INTO role (role_id, role_name)
--         VALUES (NEW.role_id,'USER');
--     END IF;
--     RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;
--
-- -- Create the set_user_roles_trigger trigger for the user_role table
-- CREATE TRIGGER set_group_roles_trigger
--     AFTER INSERT ON user_role
--     FOR EACH ROW
-- EXECUTE FUNCTION set_user_roles();
--
-- drop trigger set_group_roles_trigger on user_role cascade ;


-- -- Drop the existing triggers if they exist
-- DROP TRIGGER IF EXISTS set_group_roles_trigger ON project;
-- DROP TRIGGER IF EXISTS set_user_roles_trigger ON user_role;
--
-- -- Create the set_group_roles function
-- CREATE OR REPLACE FUNCTION set_group_roles() RETURNS TRIGGER AS $$
-- BEGIN
--     IF TG_OP = 'INSERT' AND TG_TABLE_NAME = 'project' THEN
--         INSERT INTO project_user (user_id, project_id, group_roles, sub_roles)
--         SELECT currentId(), NEW.project_id, 'OWNER', 'OWNER';
--     END IF;
--     RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;
--
-- -- Create the set_user_roles function
-- CREATE OR REPLACE FUNCTION set_user_roles() RETURNS TRIGGER AS $$
-- BEGIN
--     IF TG_OP = 'INSERT' AND TG_TABLE_NAME = 'user_role' THEN
--         INSERT INTO role (role_id, role_name)
--         VALUES (NEW.role_id, 'USER');
--     END IF;
--     RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;
--
-- -- Create the set_group_roles_trigger trigger for the project table
-- CREATE TRIGGER set_group_roles_trigger
--     AFTER INSERT ON project
--     FOR EACH ROW
-- EXECUTE FUNCTION set_group_roles();
--
-- -- Create the set_user_roles_trigger trigger for the user_role table
-- CREATE TRIGGER set_user_roles_trigger
--     AFTER INSERT ON user_role
--     FOR EACH ROW
-- EXECUTE FUNCTION set_user_roles();



-- Create the remove_unverified_user
CREATE
OR REPLACE FUNCTION remove_unverified_user() RETURNS VOID AS
$$
BEGIN
    PERFORM
pg_sleep(604800);
DELETE
FROM app_user
WHERE is_verify = false;
END;
$$
LANGUAGE plpgsql;

-- Create the remove_is_not_favourite
-- CREATE
--     OR REPLACE FUNCTION remove_is_not_favourite() RETURNS VOID AS
-- $$
-- BEGIN
--     PERFORM
--         pg_sleep(60);
--     DELETE
--     FROM favourite
--     WHERE is_favourite = false;
-- END;
-- $$
--     LANGUAGE plpgsql;