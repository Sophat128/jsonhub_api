-- For Generate UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create the user_tb table
drop TABLE app_user CASCADE;

CREATE TABLE IF NOT EXISTS app_user
(
    user_id        uuid    DEFAULT uuid_generate_v1() PRIMARY KEY,
    full_name      varchar(255),
    username  varchar(255) UNIQUE NOT NULL,
    email     varchar(255) UNIQUE NOT NULL,
    password  varchar(255)        NOT NULL,
    profile_image varchar(255),
    cover_image   varchar(255),
    created_at     timestamp,
    updated_at     timestamp,
    has_verified   boolean DEFAULT false
);

-- Create the role table
truncate TABLE  role CASCADE;
CREATE TABLE IF NOT EXISTS role
(
    role_id   uuid default uuid_generate_v1() primary key ,
    role_name varchar(10)
);

-- Create the user_role table
truncate TABLE  user_role CASCADE;
CREATE TABLE IF NOT EXISTS user_role
(
    role_id uuid references role,
    user_id uuid references app_user
);


-- Create temp_otp
DROP TABLE IF EXISTS temp_otp CASCADE;
CREATE TABLE IF NOT EXISTS temp_otp
(
    temp_id      uuid default uuid_generate_v1() primary key,
    otp_code     int4,
    expired_date timestamp,
    user_id      uuid references app_user
);

--Create the pre-defined table
DROP TABLE IF EXISTS predefined_endpoint CASCADE;
CREATE TABLE IF NOT EXISTS predefined_endpoint
(
    predefined_id   uuid default uuid_generate_v1() primary key,
    predefined_name varchar(100) not null ,
    predefined_data jsonb not null ,
    user_id         uuid references app_user
);

-- Create the projects table
drop TABLE  project CASCADE;
CREATE TABLE IF NOT EXISTS project
(
    project_id   uuid default uuid_generate_v1() PRIMARY KEY,
    project_name varchar(255) not null ,
    api_key      varchar(50),
    is_public    boolean default true,
    authentication_method varchar(10) ,
    created_date timestamp,
    updated_date timestamp
);


-- Create the controller table
DROP TABLE IF EXISTS controller CASCADE;
CREATE TABLE IF NOT EXISTS controller
(
    controller_id   uuid default uuid_generate_v1() primary key,
    controller_name varchar(255) not null ,
    created_date    timestamp,
    updated_date    timestamp,
    base_route varchar(255) not null ,
    project_id      uuid references project
);

-- Create the favourite table
DROP TABLE IF EXISTS favourite CASCADE;
CREATE TABLE IF NOT EXISTS favourite
(
    user_id      uuid references app_user,
    project_id   uuid references project
);

-- Create the project_user table
DROP TABLE IF EXISTS project_user CASCADE;
CREATE TABLE IF NOT EXISTS project_user
(
    group_role varchar(50) not null ,
    sub_role   varchar(255)  ,
    accepted_date timestamp,
    user_id     uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE,
    project_id  uuid REFERENCES project ON DELETE CASCADE ON UPDATE CASCADE
);

-- Create the endpoint_tb table
DROP TABLE IF EXISTS endpoint;
CREATE TABLE IF NOT EXISTS endpoint
(
    endpoint_id   uuid DEFAULT uuid_generate_v1() PRIMARY KEY,
    endpoint_url      uuid NOT NULL,
    method varchar(10) not null ,
    response_body jsonb not null ,
    request_body jsonb,
    header jsonb not null ,
    mock_identify  varchar(255),
    path varchar(255),
    created_date timestamp,
    updated_date timestamp,
    controller_id uuid REFERENCES controller ON DELETE CASCADE ON UPDATE CASCADE,
    created_by        uuid REFERENCES app_user(user_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Create the customize_url table
DROP TABLE IF EXISTS customize_url;
-- CREATE TABLE IF NOT EXISTS customize_url
-- (
--     endpoint_data uuid,
--     username      varchar(255),
--     project_name  varchar(255),
--     version       varchar(255),
--     data_json     varchar(255)
-- );

-- Create the token_tb table
DROP TABLE IF EXISTS token_tb;
-- CREATE TABLE IF NOT EXISTS token_tb
-- (
--     bearer_token text,
--     user_id      uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE
-- );

drop trigger if exists set_group_roles_trigger ON project CASCADE;
drop trigger if exists set_group_roles_trigger ON project_user CASCADE;

-- -- Create the set_group_roles function
-- CREATE OR REPLACE FUNCTION set_group_roles() RETURNS TRIGGER AS
-- $$
-- BEGIN
--     IF tg_op = 'INSERT' AND TG_TABLE_NAME = 'project' THEN
--         INSERT INTO project_user (user_id, project_id, group_role, sub_role)
--         VALUES ('user_id', NEW.project_id, 'OWNER', 'OWNER');
--     END IF;
--     RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;
--
--
-- -- Create the set_group_roles_trigger trigger for the projects table
-- CREATE TRIGGER set_group_roles_trigger
--     AFTER INSERT
--     ON project
--     FOR EACH ROW
-- EXECUTE FUNCTION set_group_roles();


-- -- Create the set_project_user_roles function

drop trigger if exists set_project_role_trigger ON project CASCADE;
drop trigger if exists set_project_user_roles ON project_user CASCADE;



-- CREATE OR REPLACE FUNCTION set_project_user_roles()
--     RETURNS TRIGGER AS $$
-- BEGIN
--     INSERT INTO project_user (user_id, project_id, group_role, sub_role)
--     SELECT user_id, NEW.project_id, 'Owner', 'Owner'
--     FROM project_user
--     WHERE project_user.user_id = NEW.user_id;
--
--     RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;

-- Create the set_project_roles_trigger trigger for the projects table

-- CREATE TRIGGER set_project_role_trigger
--     AFTER INSERT
--     ON project
--     FOR EACH ROW
-- EXECUTE FUNCTION set_project_user_roles();



-- Create set_user_role function

drop trigger if exists set_user_role_trigger on app_user CASCADE;
drop trigger if exists set_user_role_trigger on role CASCADE;


CREATE OR REPLACE FUNCTION set_user_role()
    RETURNS TRIGGER AS $$
DECLARE
    var_role_id uuid;
BEGIN
    SELECT role_id INTO var_role_id
    FROM role
    WHERE role_name = 'ROLE_USER';

    INSERT INTO user_role (role_id, user_id)
    VALUES (var_role_id, NEW.user_id);

    RETURN NEW;
END
$$ LANGUAGE plpgsql;



-- Create the set_user_roles_trigger trigger for the app_user table
CREATE TRIGGER set_user_role_trigger
    AFTER INSERT
    ON app_user
    FOR EACH ROW
EXECUTE FUNCTION set_user_role();



-- Create the remove_unverified_user
CREATE
    OR REPLACE FUNCTION remove_unverified_user() RETURNS VOID AS
$$
BEGIN
    PERFORM
        pg_sleep(604800);
    DELETE
    FROM app_user
    WHERE has_verified = false;
END;
$$
    LANGUAGE plpgsql;