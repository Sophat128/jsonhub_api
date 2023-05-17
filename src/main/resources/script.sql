-- For Generate UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create the user_tb table
DROP TABLE IF EXISTS app_user CASCADE;
CREATE TABLE IF NOT EXISTS user_tb (
    user_id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
    full_name varchar(255),
    user_username varchar(255) UNIQUE NOT NULL,
    user_email varchar(255) UNIQUE NOT NULL,
    user_password varchar(255) NOT NULL,
    profile_images varchar(255),
    cover_images varchar(255),
    created_at timestamp,
    updated_at timestamp,
    has_verified boolean DEFAULT false
);

-- Create the user_role table
DROP TABLE IF EXISTS user_role CASCADE;
CREATE TABLE IF NOT EXISTS user_role(
    role_id serial4 primary key,
    user_id uuid references app_user
);

-- Create the role table
DROP TABLE IF EXISTS role CASCADE;
CREATE TABLE IF NOT EXISTS role(
    role_id int4 references user_role,
    role_name varchar(10)
);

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
    project_id serial4 PRIMARY KEY,
    project_name varchar(255),
    api_key varchar(50),
    is_public boolean default true,
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE
);

-- Create the controller table
DROP TABLE IF EXISTS controller CASCADE;
CREATE TABLE IF NOT EXISTS controller(
    controller_id serial4 primary key,
    controller_name varchar(255),
    created_date timestamp,
    updated_date timestamp,
    user_id uuid references app_user,
    project_id int4 references project on delete cascade on update cascade
);

-- Create the favourite table
DROP TABLE IF EXISTS favourite CASCADE;
CREATE TABLE IF NOT EXISTS favourite(
    user_id uuid references app_user,
    project_id int4 references project,
    is_favourite boolean default true
);

-- Create the project_user table
DROP TABLE IF EXISTS project_user CASCADE;
CREATE TABLE IF NOT EXISTS project_user (
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE,
    project_id int REFERENCES project ON DELETE CASCADE ON UPDATE CASCADE,
    group_roles varchar(255),
    sub_roles varchar(255)
);

-- Create the endpoint_tb table
DROP TABLE IF EXISTS endpoint;
CREATE TABLE IF NOT EXISTS endpoint (
    end_point_id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
    end_point uuid NOT NULL,
    end_point_data json,
    method varchar default 'GET',
    created_date timestamp,
    updated_date timestamp,
    mock_identify varchar(255),
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE,
    controller_id int REFERENCES controller ON DELETE CASCADE ON UPDATE CASCADE
);

-- Create the customize_url table
DROP TABLE IF EXISTS customize_url;
CREATE TABLE IF NOT EXISTS customize_url(
    endpoint_data uuid,
    username varchar(255),
    project_name varchar(255),
    version varchar(255),
    data_json varchar(255)
    );

-- Create the token_tb table
DROP TABLE IF EXISTS token_tb;
CREATE TABLE IF NOT EXISTS token_tb(
    bearer_token text,
    user_id uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE
);

drop trigger if exists set_group_roles_trigger ON project CASCADE ;
drop trigger if exists set_group_roles_trigger ON project_user CASCADE;

-- Create the set_group_roles function
CREATE OR REPLACE FUNCTION set_group_roles() RETURNS TRIGGER AS $$
BEGIN
    IF tg_op = 'INSERT' AND TG_TABLE_NAME = 'project' THEN
        INSERT INTO project_user (user_id, project_id, group_roles, sub_roles)
        VALUES (NEW.user_id, NEW.project_id, 'OWNER', 'OWNER');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;


-- Create the set_group_roles_trigger trigger for the projects table
CREATE TRIGGER set_group_roles_trigger
AFTER INSERT ON project
FOR EACH ROW
EXECUTE FUNCTION set_group_roles();


drop trigger if exists set_user_roles_trigger on user_role CASCADE;
drop trigger if exists set_user_roles_trigger on user_role CASCADE;
-- Create the set_user_roles function
CREATE OR REPLACE FUNCTION set_user_roles() RETURNS TRIGGER AS $$
BEGIN
    IF tg_op = 'INSERT' AND TG_TABLE_NAME = 'user_role' THEN
        INSERT INTO role (role_id, role_name)
        VALUES (NEW.role_id,'USER');
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create the set_user_roles_trigger trigger for the user_role table
CREATE TRIGGER set_group_roles_trigger
    AFTER INSERT ON user_role
    FOR EACH ROW
EXECUTE FUNCTION set_user_roles();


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

-- Create the remove_is_not_favourite
CREATE
    OR REPLACE FUNCTION remove_is_not_favourite() RETURNS VOID AS
$$
BEGIN
    PERFORM
        pg_sleep(60);
    DELETE
    FROM favourite
    WHERE is_favourite = false;
END;
$$
    LANGUAGE plpgsql;