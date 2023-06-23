-- For Generate UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create the user_tb table
DROP TABLE app_user CASCADE;
CREATE TABLE IF NOT EXISTS app_user
(
    user_id       uuid    DEFAULT uuid_generate_v4() PRIMARY KEY,
    full_name     varchar(255),
    username      varchar(255) UNIQUE NOT NULL,
    email         varchar(255) UNIQUE NOT NULL,
    password      varchar(255)        NOT NULL,
    profile_image varchar(255),
    cover_image   varchar(255),
    created_date  timestamp,
    updated_date  timestamp,
    is_verify     boolean DEFAULT false
);
-- Create the role table
DROP TABLE IF EXISTS role CASCADE;
CREATE TABLE IF NOT EXISTS role
(
    role_id   uuid default uuid_generate_v4() primary key,
    role_name varchar(10)
);

INSERT INTO role(role_name)
VALUES ('ROLE_USER'),
       ('ROLE_ADMIN');

-- Create the user_role table
DROP TABLE IF EXISTS user_role CASCADE;
CREATE TABLE IF NOT EXISTS user_role
(
    role_id uuid references role on update cascade on delete cascade,
    user_id uuid references app_user on update cascade on delete cascade
);

    WITH new_user AS (
        INSERT INTO app_user (full_name, username, email, password, profile_image, cover_image, created_date, updated_date, is_verify)
            VALUES ('ADMIN', 'admin', 'jsonhub.info@gmail.com', '$2a$12$BAUofQ7OCrpEb5hQaO9.gOQZFRYbtSROW97Muh.SflH2gbDfgtGBq', 'https://firebasestorage.googleapis.com/v0/b/jsonhub-52e30.appspot.com/o/logo_JSONHub.png?alt=media&token=6ee18b79-535b-457f-a173-a2bc04465cd4', 'https://firebasestorage.googleapis.com/v0/b/jsonhub-52e30.appspot.com/o/logo_JSONHub.png?alt=media&token=6ee18b79-535b-457f-a173-a2bc04465cd4', NOW(), NOW(), true)
            RETURNING user_id
    )
INSERT INTO user_role (role_id, user_id)
SELECT role_id, user_id
FROM new_user
         CROSS JOIN role
WHERE role_name = 'ROLE_ADMIN';


-- Create temp_otp
DROP TABLE IF EXISTS temp_otp CASCADE;
CREATE TABLE IF NOT EXISTS temp_otp
(
    temp_id      uuid default uuid_generate_v4() primary key,
    otp_code     varchar(15),
    expired_date timestamp,
    user_id      uuid references app_user on delete cascade on update cascade
);

--Create the pre-defined table
DROP TABLE IF EXISTS predefined_endpoint CASCADE;
CREATE TABLE IF NOT EXISTS predefined_endpoint
(
    predefined_id   uuid default uuid_generate_v4() primary key,
    predefined_name varchar(100) not null,
    predefined_data jsonb        not null,
    user_id         uuid references app_user
);

-- Create the projects table
DROP TABLE IF EXISTS project CASCADE;
CREATE TABLE IF NOT EXISTS project
(
    project_id            uuid    default uuid_generate_v4() PRIMARY KEY,
    project_name          varchar(255) not null,
    api_key               varchar(50),
    is_public             boolean default true,
    authentication_method varchar(10),
    created_date          timestamp,
    updated_date          timestamp
);

-- Create the controller table
DROP TABLE IF EXISTS controller CASCADE;
CREATE TABLE IF NOT EXISTS controller(
        controller_id uuid default uuid_generate_v4() primary key,
        controller_name varchar(255),
        created_date timestamp,
        updated_date timestamp,
        base_route varchar(255) not null,
        user_id uuid references app_user on delete cascade on update cascade ,
        project_id uuid references project on delete cascade on update cascade
);

-- Create the favourite table
DROP TABLE IF EXISTS favourite CASCADE;
CREATE TABLE IF NOT EXISTS favourite
(
    user_id    uuid references app_user on delete cascade on update cascade,
    project_id uuid references project on delete cascade on update cascade
);

-- Create the project_user table
DROP TABLE IF EXISTS project_user CASCADE;
CREATE TABLE IF NOT EXISTS project_user
(
    group_role    varchar(50) not null,
    sub_role      varchar(255),
    accepted_date timestamp,
    user_id       uuid REFERENCES app_user ON DELETE CASCADE ON UPDATE CASCADE,
    project_id    uuid REFERENCES project ON DELETE CASCADE ON UPDATE CASCADE
);

-- Create the endpoint_tb table
DROP TABLE IF EXISTS endpoint;
CREATE TABLE IF NOT EXISTS endpoint
(
    endpoint_id   uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    endpoint_url  uuid        NOT NULL,
    method        varchar(10) not null,
    response_body jsonb,
    request_body  jsonb,
    header        jsonb,
    mock_identify varchar(255),
    path          varchar(255),
    created_date  timestamp,
    updated_date  timestamp,
    controller_id uuid REFERENCES controller ON DELETE CASCADE ON UPDATE CASCADE,
    created_by    uuid REFERENCES app_user (user_id) ON DELETE CASCADE ON UPDATE CASCADE
);

drop trigger if exists set_user_role_trigger on app_user CASCADE;
drop trigger if exists set_user_role_trigger on role CASCADE;


CREATE OR REPLACE FUNCTION set_user_role()
    RETURNS TRIGGER AS
$$
DECLARE
    var_role_id uuid;
BEGIN
    SELECT role_id
    INTO var_role_id
    FROM role
    WHERE role_name = 'ROLE_USER';

    INSERT INTO user_role (role_id, user_id)
    VALUES (var_role_id, NEW.user_id);

    RETURN NEW;
END
$$ LANGUAGE plpgsql;


DELETE FROM user_role
WHERE user_id IN (
    SELECT user_id
    FROM user_role
    GROUP BY user_id
    HAVING COUNT(*) > 1
)
  AND role_id = (
    SELECT role_id
    FROM role
    WHERE role_name = 'ROLE_USER'
);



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
    WHERE is_verify = false;
END;
$$
    LANGUAGE plpgsql;



-- Predefine data

-- All the data

insert into predefined_endpoint(predefined_name, predefined_data, user_id)
values ('Product',
        '[
          {
            "id": 2,
            "name": "HP Pavilion 15 Laptop",
            "price": 799.99,
            "category": "Electronics",
            "description": "The HP Pavilion 15 Laptop is a powerful and versatile device that is perfect for both work and play. With an 11th Gen Intel Core processor, 16GB of RAM, and a 512GB SSD, this laptop is capable of handling any task you throw at it. It also features a 15.6-inch Full HD display, a backlit keyboard, and a long-lasting battery that will keep you going all day long.",
            "currency": "USD",
            "manufacture": "HP",
            "stock": 50,
            "features": {
              "Display": "15.6 inches",
              "RAM": "16 GB",
              "Storage": "512 GB SSD",
              "Processor": "Intel Core i7"
            },
            "reviews": [
              {
                "user": "David",
                "rating": 4,
                "comment": "Great laptop, but the battery life could be better."
              },
              {
                "user": "Lisa",
                "rating": 5,
                "comment": "I love this laptop! It`s fast, lightweight, and has a great display."
              }
            ]
          },
          {
            "id": 3,
            "name": "Sony WH-1000XM4 Wireless Headphones",
            "price": 349.99,
            "category": "Electronics",
            "description": "The Sony WH-1000XM4 Wireless Headphones are the ultimate in sound quality and comfort. With industry-leading noise cancellation, you can enjoy your music or phone calls without any distractions. The headphones are also designed with a comfortable, over-ear fit and long-lasting battery life that will keep you connected all day long.",
            "currency": "USD",
            "manufacture": "Sony",
            "stock": 200,
            "features": {
              "Noise Cancellation": "Yes",
              "Battery Life": "30 hours",
              "Wireless Connectivity": "Bluetooth",
              "Microphone": "Built-in"
            },
            "reviews": [
              {
                "user": "Sarah",
                "rating": 5,
                "comment": "These headphones are amazing! The noise cancellation is incredible."
              },
              {
                "user": "Mike",
                "rating": 4,
                "comment": "Great headphones, but they could be more comfortable."
              }
            ]
          },
          {
            "id": 1,
            "name": "Samsung Galaxy S21 Ultra",
            "price": 1199.99,
            "category": "Electronics",
            "description": "The Samsung Galaxy S21 Ultra is the ultimate smartphone experience. With a stunning 6.8-inch display, 5G connectivity, and a powerful processor, this phone is designed to do everything you need it to. Capture stunning photos and videos with the 108MP camera, and enjoy long-lasting battery life that keeps you connected all day long.",
            "currency": "USD",
            "manufacture": "Samsung",
            "stock": 100,
            "features": {
              "Display": "6.8 inches",
              "RAM": "12 GB",
              "Storage": "128 GB",
              "Camera": "108 MP"
            },
            "reviews": [
              {
                "user": "John",
                "rating": 4,
                "comment": "Great phone, but the camera could be better."
              },
              {
                "user": "Mary",
                "rating": 5,
                "comment": "This phone is amazing! The camera is the best I`ve ever used."
              }
            ]
          },
          {
            "id": 5,
            "name": "Sony WH-1000XM4 Wireless Headphones",
            "price": 349.99,
            "category": "Electronics",
            "description": "Industry-leading noise canceling with Dual Noise Sensor technology, Up to 30-hour battery life, touch controls, Bluetooth 5.0, Alexa and Google Assistant voice assistant support, Adaptive Sound Control automatically adjusts ambient sound settings to suit your location and behavior, Quick Attention feature allows you to pause music and let in ambient sound without removing the headphones",
            "currency": "USD",
            "manufacture": "Sony",
            "stock": 50
          },
          {
            "id": 4,
            "name": "MacBook Pro 16-inch",
            "price": 2399.99,
            "category": "Electronics",
            "description": "16 inch Retina display, 9th Gen 8-core Intel Core i9 processor, AMD Radeon Pro 5500M graphics, 16GB RAM, 1TB SSD, Touch Bar and Touch ID, Force Touch trackpad, Four Thunderbolt 3 ports, Backlit Magic Keyboard",
            "currency": "USD",
            "manufacture": "Apple",
            "stock": 50
          },
          {
            "id": 6,
            "name": "Apple iPhone X",
            "price": 9890000,
            "category": "Smartphones",
            "description": "5.8 inch Super Retina display (OLED) with HDR. Dual 12MP camera with portrait mode, 4K video, and optical image stabilization. Face ID for secure authentication and Apple Pay.",
            "currency": "USD",
            "manufacture": "Apple Inc.",
            "stock": 15
          },
          {
            "id": 7,
            "name": "Samsung Galaxy S21 Ultra",
            "price": 15599000,
            "category": "Smartphones",
            "description": "6.8 inch Dynamic AMOLED 2X display with HDR10+. Quad camera setup with 108MP main camera, 8K video recording and 100x Space Zoom. 5G capable.",
            "currency": "USD",
            "manufacture": "Samsung Electronics",
            "stock": 10
          },
          {
            "id": 8,
            "name": "OnePlus 9 Pro",
            "price": 12999000,
            "category": "Smartphones",
            "description": "6.7 inch Fluid AMOLED display with 120Hz refresh rate. Hasselblad quad camera setup with 48MP main camera and 8K video recording. 5G capable.",
            "currency": "USD",
            "manufacture": "OnePlus Technology (Shenzhen) Co., Ltd.",
            "stock": 8
          },
          {
            "id": 9,
            "name": "Sony PlayStation 5",
            "price": 11999000,
            "category": "Gaming Consoles",
            "description": "AMD Ryzen Zen 2 8-core CPU and AMD RDNA 2 GPU. 16GB GDDR6 memory and 825GB SSD storage. 4K gaming and 120fps support.",
            "currency": "USD",
            "manufacture": "Sony Interactive Entertainment Inc.",
            "stock": 5
          },
          {
            "id": 10,
            "name": "Microsoft Xbox Series X",
            "price": 9699000,
            "category": "Gaming Consoles",
            "description": "AMD Ryzen Zen 2 8-core CPU and AMD RDNA 2 GPU. 16GB GDDR6 memory and 1TB SSD storage. 4K gaming and 120fps support.",
            "currency": "USD",
            "manufacture": "Microsoft Corporation",
            "stock": 6
          },
          {
            "id": 11,
            "name": "Nintendo Switch",
            "price": 5299000,
            "category": "Gaming Consoles",
            "description": "6.2 inch LCD screen with 720p resolution. Can be docked for TV gaming. Includes detachable Joy-Con controllers for multiplayer gaming.",
            "currency": "USD",
            "manufacture": "Nintendo Co., Ltd.",
            "stock": 12
          },
          {
            "id": 12,
            "name": "Dell XPS 13",
            "price": 18999000,
            "category": "Laptops",
            "description": "13.4 inch FHD+ display with InfinityEdge. 11th Gen Intel Core i7 processor with Intel Iris Xe graphics. 16GB LPDDR4x memory and 512GB SSD storage.",
            "currency": "USD",
            "manufacture": "Dell Technologies Inc.",
            "stock": 4
          },
          {
            "id": 13,
            "name": "Samsung Galaxy A21s",
            "price": 199.99,
            "category": "Electronics",
            "description": "6.5-inch display, 3GB RAM, 32GB storage, 48MP quad camera system",
            "currency": "USD",
            "manufacture": "Samsung",
            "stock": 50
          },
          {
            "id": 14,
            "name": "Apple Watch Series 7",
            "price": 399.99,
            "category": "Electronics",
            "description": "Smartwatch with Always-On Retina display, Heart Rate Monitoring, Sleep Tracking",
            "currency": "USD",
            "manufacture": "Apple",
            "stock": 25
          },
          {
            "id": 15,
            "name": "Microsoft Surface Laptop 4",
            "price": 1099.99,
            "category": "Electronics",
            "description": "13.5-inch touchscreen, AMD Ryzen 5 processor, 8GB RAM, 256GB SSD",
            "currency": "USD",
            "manufacture": "Microsoft",
            "stock": 10
          },
          {
            "id": 16,
            "name": "Canon EOS M50 Mark II",
            "price": 649.99,
            "category": "Electronics",
            "description": "24.1 Megapixel APS-C CMOS sensor, 4K UHD 24p and HD 120p for slow motion, Vari-angle Touchscreen LCD, Built-in Wi-Fi",
            "currency": "USD",
            "manufacture": "Canon",
            "stock": 5
          },
          {
            "id": 17,
            "name": "Sony PlayStation 5",
            "price": 499.99,
            "category": "Electronics",
            "description": "Ultra-High Speed SSD, Ray Tracing, 4K-TV Gaming, Up to 120fps with 120Hz output, HDR Technology",
            "currency": "USD",
            "manufacture": "Sony",
            "stock": 15
          },
          {
            "id": 18,
            "name": "Samsung Galaxy Tab S7 FE",
            "price": 529.99,
            "category": "Electronics",
            "description": "12.4-inch display, 64GB storage, 5G, S Pen included, 10,090mAh battery",
            "currency": "USD",
            "manufacture": "Samsung",
            "stock": 20
          },
          {
            "id": 19,
            "name": "Dell XPS 13 9310",
            "price": 1199.99,
            "category": "Electronics",
            "description": "13.4-inch FHD+ (1920 x 1200) InfinityEdge Non-Touch Anti-Glare 500-Nit Display, 11th Generation Intel Core i7-1165G7 Processor, 16GB RAM, 512GB SSD",
            "currency": "USD",
            "manufacture": "Dell",
            "stock": 10
          },
          {
            "id": 20,
            "name": "Nikon D780",
            "price": 1999.99,
            "category": "Electronics",
            "description": "24.5 MP Full Frame DSLR, 4K UHD video, 51-point AF system, 7 fps continuous shooting, Wi-Fi and Bluetooth connectivity",
            "currency": "USD",
            "manufacture": "Nikon",
            "stock": 5
          },
          {
            "id": 21,
            "name": "Samsung Galaxy S21 Ultra",
            "price": 1199,
            "category": "Electronics",
            "description": "The Samsung Galaxy S21 Ultra is a top-of-the-line Android smartphone with an impressive camera system, 5G connectivity, and a stunning AMOLED display.",
            "currency": "USD",
            "manufacture": "Samsung",
            "stock": 50
          },
          {
            "id": 22,
            "name": "Apple MacBook Pro 16-inch",
            "price": 2399,
            "category": "Computers",
            "description": "The Apple MacBook Pro 16-inch is a powerful laptop with a stunning Retina display, Touch Bar, and up to 64GB of RAM.",
            "currency": "USD",
            "manufacture": "Apple",
            "stock": 20
          },
          {
            "id": 23,
            "name": "Sony WH-1000XM4 Wireless Headphones",
            "price": 349,
            "category": "Electronics",
            "description": "The Sony WH-1000XM4 wireless headphones offer industry-leading noise cancellation, a comfortable design, and up to 30 hours of battery life.",
            "currency": "USD",
            "manufacture": "Sony",
            "stock": 30
          },
          {
            "id": 24,
            "name": "Nike Air Force 107 LV8 Utility Shoes",
            "price": 130,
            "category": "Fashion",
            "description": "The Nike Air Force 107 LV8 Utility Shoes offer a unique take on a classic sneaker with bold colors, materials, and design elements.",
            "currency": "USD",
            "manufacture": "Nike",
            "stock": 15
          },
          {
            "id": 25,
            "name": "Fitbit Versa 3 Smartwatch",
            "price": 229,
            "category": "Electronics",
            "description": "The Fitbit Versa 3 smartwatch offers advanced fitness tracking, GPS, voice control, and up to 6 days of battery life.",
            "currency": "USD",
            "manufacture": "Fitbit",
            "stock": 40
          },
          {
            "id": 26,
            "name": "Samsung 65-inch Q80A Series QLED 4K Smart TV",
            "price": 1699,
            "category": "Electronics",
            "description": "The Samsung 65-inch Q80A Series QLED 4K Smart TV offers a stunning picture quality, a sleek design, and easy-to-use smart TV features.",
            "currency": "USD",
            "manufacture": "Samsung",
            "stock": 10
          },
          {
            "id": 27,
            "name": "Bose SoundLink Revolve+ Portable Bluetooth Speaker",
            "price": 299,
            "category": "Electronics",
            "description": "The Bose SoundLink Revolve+ is a portable Bluetooth speaker with 360-degree sound, up to 16 hours of battery life, and a water-resistant design.",
            "currency": "USD",
            "manufacture": "Bose",
            "stock": 25
          },
          {
            "id": 28,
            "name": "LG Gram 17-inch Ultra-Lightweight Laptop",
            "price": 1699,
            "category": "Computers",
            "description": "The LG Gram 17-inch ultra-lightweight laptop offers a large display, a long battery life, and a durable yet lightweight design.",
            "currency": "USD",
            "manufacture": "LG",
            "stock": 10
          },
          {
            "id": 29,
            "name": "Wireless Earbuds",
            "price": 79.99,
            "category": "Electronics",
            "description": "Noise-cancelling wireless earbuds with a charging case",
            "currency": "USD",
            "manufacture": "Sony",
            "stock": true
          },
          {
            "id": 30,
            "name": "Smart Watch",
            "price": 199.99,
            "category": "Electronics",
            "description": "Fitness and activity tracker smartwatch with heart rate monitor and GPS",
            "currency": "USD",
            "manufacture": "Fitbit",
            "stock": true
          },
          {
            "id": 31,
            "name": "Graphic Tee",
            "price": 24.99,
            "category": "Clothing",
            "description": "Cotton graphic tee with a cool design",
            "currency": "USD",
            "manufacture": "H&M",
            "stock": true
          },
          {
            "id": 32,
            "name": "Sneakers",
            "price": 89.99,
            "category": "Footwear",
            "description": "Stylish sneakers with a comfortable fit",
            "currency": "USD",
            "manufacture": "Adidas",
            "stock": true
          },
          {
            "id": 33,
            "name": "Magnetic Phone Mount",
            "price": 19.99,
            "category": "Electronics",
            "description": "Magnetic phone mount for your car",
            "currency": "USD",
            "manufacture": "Belkin",
            "stock": true
          },
          {
            "id": 34,
            "name": "Resistance Bands",
            "price": 29.99,
            "category": "Fitness",
            "description": "Set of 5 resistance bands for strength training",
            "currency": "USD",
            "manufacture": "Fitness Gear",
            "stock": true
          },
          {
            "id": 35,
            "name": "Yoga Mat",
            "price": 49.99,
            "category": "Fitness",
            "description": "Eco-friendly yoga mat with a non-slip surface",
            "currency": "USD",
            "manufacture": "Lululemon",
            "stock": true
          },
          {
            "id": 36,
            "name": "Wireless Charger",
            "price": 39.99,
            "category": "Electronics",
            "description": "Wireless charging pad for smartphones and other devices",
            "currency": "USD",
            "manufacture": "Anker",
            "stock": true
          },
          {
            "id": 37,
            "name": "Digital Camera",
            "price": 599.99,
            "category": "Electronics",
            "description": "Mirrorless digital camera with interchangeable lenses",
            "currency": "USD",
            "manufacture": "Canon",
            "stock": true
          },
          {
            "id": 38,
            "name": "Leather Jacket",
            "price": 199.99,
            "category": "Clothing",
            "description": "Genuine leather jacket with a classic design",
            "currency": "USD",
            "manufacture": "Zara",
            "stock": true
          },
          {
            "id": 39,
            "name": "Running Shoes",
            "price": 129.99,
            "category": "Footwear",
            "description": "High-performance running shoes with excellent cushioning",
            "currency": "USD",
            "manufacture": "Nike",
            "stock": true
          },
          {
            "id": 40,
            "name": "Smart Thermostat",
            "price": 249.99,
            "category": "Home",
            "description": "Programmable thermostat with energy-saving features",
            "currency": "USD",
            "manufacture": "Nest",
            "stock": true
          },
          {
            "id": 41,
            "name": "Gaming Mouse",
            "price": 45.99,
            "category": "Electronics",
            "description": "A high-precision gaming mouse with customizable RGB lighting and 10 programmable buttons.",
            "currency": "USD",
            "manufacture": "Logitech",
            "stock": 50
          },
          {
            "id": 42,
            "name": "Wireless Headphones",
            "price": 119.99,
            "category": "Electronics",
            "description": "Over-ear wireless headphones with active noise cancellation, up to 30 hours of battery life, and built-in microphone.",
            "currency": "USD",
            "manufacture": "Sony",
            "stock": 20
          },
          {
            "id": 43,
            "name": "Organic Coffee Beans",
            "price": 12.99,
            "category": "Food & Beverage",
            "description": "Organic Arabica coffee beans sourced from South America, with notes of chocolate and nuts. Roasted in small batches for maximum freshness.",
            "currency": "USD",
            "manufacture": "Café Don Pablo",
            "stock": 100
          },
          {
            "id": 44,
            "name": "Portable Charger",
            "price": 29.99,
            "category": "Electronics",
            "description": "A compact and lightweight power bank with a 10,000mAh capacity. Can charge two devices simultaneously and includes a built-in LED flashlight.",
            "currency": "USD",
            "manufacture": "Anker",
            "stock": 30
          },
          {
            "id": 45,
            "name": "Smart LED Light Bulbs",
            "price": 19.99,
            "category": "Home & Kitchen",
            "description": "Set of 4 smart LED light bulbs that can be controlled with a smartphone app or voice commands. Can be set to different colors and brightness levels.",
            "currency": "USD",
            "manufacture": "Philips",
            "stock": 25
          },
          {
            "id": 46,
            "name": "Digital Drawing Tablet",
            "price": 79.99,
            "category": "Electronics",
            "description": "A digital drawing tablet with a pressure-sensitive stylus, 10x6 inch drawing area, and 8 customizable shortcut keys. Compatible with Windows, Mac, and Android.",
            "currency": "USD",
            "manufacture": "Huion",
            "stock": 15
          },
          {
            "id": 47,
            "name": "Organic Dark Chocolate",
            "price": 4.99,
            "category": "Food & Beverage",
            "description": "Organic dark chocolate made with 70% cocoa beans sourced from Africa. Vegan, gluten-free, and dairy-free.",
            "currency": "USD",
            "manufacture": "Alter Eco",
            "stock": 50
          },
          {
            "id": 48,
            "name": "Bluetooth Speaker",
            "price": 69.99,
            "category": "Electronics",
            "description": "A portable Bluetooth speaker with 24W stereo sound, 15 hours of battery life, and IPX7 waterproof rating. Can be paired with another speaker for true stereo sound.",
            "currency": "USD",
            "manufacture": "JBL",
            "stock": 10
          },
          {
            "id": 49,
            "name": "Tea Sampler Set",
            "price": 24.99,
            "category": "Food & Beverage",
            "description": "Set of 6 organic tea blends in sampler size, including green tea, black tea, white tea, oolong tea, herbal tea, and fruit tea. Comes with a reusable mesh tea infuser.",
            "currency": "USD",
            "manufacture": "Teavana",
            "stock": 40
          },
          {
            "id": 50,
            "name": "Apple iPhone 12 Pro Max",
            "price": 1099.99,
            "category": "Electronics",
            "description": "6.7 inch Super Retina XDR display, Ceramic Shield with 4x better drop performance, A14 Bionic chip, 5G capable, Pro camera system with 12MP Ultra Wide, Wide and Telephoto cameras; Night mode, Deep Fusion, Smart HDR 3, Apple ProRAW, 4K Dolby Vision HDR recording",
            "currency": "USD",
            "manufacture": "Apple",
            "stock": 50
          },
          {
            "id": 51,
            "name": "Samsung Galaxy S21 Ultra 5G",
            "price": 1199.99,
            "category": "Electronics",
            "description": "6.8 inch Dynamic AMOLED 2X display, Corning Gorilla Glass Victus, Exynos 2100 chipset, 5G capable, Quad camera system with 108MP primary camera, 10MP periscope telephoto, 10MP telephoto and 12MP ultra-wide cameras; 8K video recording, 40MP front camera, 5000mAh battery",
            "currency": "USD",
            "manufacture": "Samsung",
            "stock": 50
          },
          {
            "id": 52,
            "name": "Dell XPS 13",
            "price": 1299.99,
            "category": "Electronics",
            "description": "13.4 inch FHD+ display, 11th Gen Intel Core i7-1165G7 processor, Intel Iris Xe graphics, 16GB RAM, 512GB SSD, Killer Wi-Fi 6 AX1650 (2x2) and Bluetooth 5.1, Fingerprint reader, Backlit keyboard, 52Whr battery",
            "currency": "USD",
            "manufacture": "Dell",
            "stock": 50
          }
        ]'
           , (SELECT user_id
              FROM user_role
              WHERE role_id = (SELECT role_id FROM public.role WHERE role_name = 'ROLE_ADMIN'))),
       ('Sport',
        '
        [
          {
            "id": 1,
            "name": "Lionel Messi",
            "username": "Messi",
            "height": "1.70 m",
            "born": {
              "month": "June",
              "day": "24",
              "year": "1987",
              "place": {
                "city": "Rosario",
                "country": "Argentina"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "30",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Jorge Messi",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Celia María Cuccittini",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 2,
            "name": "Cristiano Ronaldo",
            "username": "Ronaldo",
            "height": "1.89 m",
            "born": {
              "month": "February",
              "day": "5",
              "year": "1985",
              "place": {
                "city": "Funchal",
                "country": "Portugal"
              }
            },
            "team": "Al-Nassr FC",
            "shirt": "7",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "José Dinis Aveiro",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Maria Dolores dos Santos Aveiro",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 3,
            "name": "Neymar da Silva Santos Júnior",
            "username": "Neymar",
            "height": "1.75 m",
            "born": {
              "month": "February",
              "day": "5",
              "year": "1992",
              "place": {
                "city": "State of São Paulo",
                "country": "Brazil"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "10",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Neymar Santos Sr.",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Nadine Gonçalves",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 4,
            "name": "Kylian Mbappé Lottin",
            "username": "Mbappé",
            "height": "1.78 m",
            "born": {
              "month": "December",
              "day": "20",
              "year": "1998",
              "place": {
                "city": "Paris",
                "country": "France"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "7",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Wilfried Mbappé",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Fayza Lamari",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 5,
            "name": "Erling Braut Haaland",
            "username": "Haaland",
            "height": "1.94 m",
            "born": {
              "month": "July",
              "day": "21",
              "year": "2000",
              "place": {
                "city": "Leeds",
                "country": "United Kingdom"
              }
            },
            "team": "Manchester City FC",
            "shirt": "9",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Alfie Haaland",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Gry Marita Braut",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 6,
            "name": "Karim Mostafa Benzema",
            "username": "Benzema",
            "height": "1.85 m",
            "born": {
              "month": "December",
              "day": "19",
              "year": "1987",
              "place": {
                "city": "Lyon",
                "country": "France"
              }
            },
            "team": "Real Madrid CF",
            "shirt": "9",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Hafid Benzema",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Wahida Djebbara",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 7,
            "name": "Sergio Ramos García",
            "username": "Ramos",
            "height": "1.84 m",
            "born": {
              "month": "March",
              "day": "30",
              "year": "1986",
              "place": {
                "city": "Camas",
                "country": "Spain"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "4",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Jose María Ramos",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Paqui Ramos",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 8,
            "name": "Robert Lewandowski",
            "username": "Lewandowski",
            "height": "1.85 m",
            "born": {
              "month": "August",
              "day": "21",
              "year": "1988",
              "place": {
                "city": "Warsaw",
                "country": "Poland"
              }
            },
            "team": "FC Barcelona",
            "shirt": "9",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Krzysztof Lewandowski",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Iwona Lewandowska",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 9,
            "name": "Jude Victor William Bellingham",
            "username": "Bellingham",
            "height": "1.86 m",
            "born": {
              "month": "June",
              "day": "29",
              "year": "2003",
              "place": {
                "city": "Stourbridge",
                "country": "United Kingdom"
              }
            },
            "team": "Borussia Dortmund",
            "shirt": "22",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Mark Bellingham",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Denise Bellingham",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 10,
            "name": "Pablo Martín Páez Gavira",
            "username": "Gavi",
            "height": "1.73 m",
            "born": {
              "month": "August",
              "day": "5",
              "year": "2004",
              "place": {
                "city": "Los Palacios y Villafranca",
                "country": "Spain"
              }
            },
            "team": "FC Barcelona",
            "shirt": "6",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Pablo Páez",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Gavinin Anasi",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 11,
            "name": "Kevin De Bruyne",
            "username": "Bruyne",
            "height": "1.81 m",
            "born": {
              "month": "June",
              "day": "28",
              "year": "1991",
              "place": {
                "city": "Ghent",
                "country": "Belgium"
              }
            },
            "team": "Manchester City FC",
            "shirt": "17",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Herwig De Bruyne",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Anna De Bruyne",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 12,
            "name": "Achraf Hakimi",
            "username": "Hakimi",
            "height": "1.81 m",
            "born": {
              "month": "November",
              "day": "4",
              "year": "1998",
              "place": {
                "city": "Madrid",
                "country": "Spain"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "2",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Hassan Hakimi",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Saida Mouh",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 13,
            "name": "Sofyan Amrabat",
            "username": "Amrabat",
            "height": "1.85 m",
            "born": {
              "month": "August",
              "day": "21",
              "year": "1996",
              "place": {
                "city": "Huizen",
                "country": "Netherlands"
              }
            },
            "team": "ACF Fiorentina",
            "shirt": "34",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Mohammed Amrabat",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Unclear",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 14,
            "name": "Gianluigi Donnarumma Cavaliere OMRI",
            "username": "Donnarumma",
            "height": "1.96 m",
            "born": {
              "month": "February",
              "day": "25",
              "year": "1999",
              "place": {
                "city": " Castellammare di Stabia",
                "country": "Italy"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "99",
            "position": "Goalkeeper",
            "parents": [
              {
                "id": 1,
                "name": "Alfonso Donnarumma",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Marinella Donnarumma",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 15,
            "name": "Marco Verratti Cavaliere OMRI",
            "username": "Verratti",
            "height": "1.65 m",
            "born": {
              "month": "November",
              "day": "5",
              "year": "1992",
              "place": {
                "city": "Pescara",
                "country": "Italy"
              }
            },
            "team": "Paris Saint-Germain FC",
            "shirt": "6",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Fabrizio Verratti",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Lidia Cremonese",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 16,
            "name": "Daniel Alves da Silva",
            "username": "Alves",
            "height": "1.72 m",
            "born": {
              "month": "May",
              "day": "6",
              "year": "1983",
              "place": {
                "city": "State of Bahia",
                "country": "Brazil"
              }
            },
            "team": "Brazil national football team",
            "shirt": "13",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Domingos Alves Da Silva",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Dona Lucia",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 17,
            "name": "Andrés Iniesta Luján",
            "username": "Iniesta",
            "height": "1.71 m",
            "born": {
              "month": "May",
              "day": "11",
              "year": "1984",
              "place": {
                "city": "Fuentealbilla",
                "country": "Spain"
              }
            },
            "team": "Vissel Kobe",
            "shirt": "8",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "José Antonio Iniesta",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "María Luján",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 18,
            "name": "Thiago Emiliano da Silva",
            "username": "Silva",
            "height": "1.81 m",
            "born": {
              "month": "September",
              "day": "22",
              "year": "1984",
              "place": {
                "city": "State of Rio de Janeiro",
                "country": "Brazil"
              }
            },
            "team": "Chelsea FC",
            "shirt": "6",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Geraldo Emiliano da Silva",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Angela Maria da Silva",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 19,
            "name": "Philippe Coutinho Correia",
            "username": "Coutinho",
            "height": "1.72 m",
            "born": {
              "month": "June",
              "day": "12",
              "year": "1992",
              "place": {
                "city": "State of Rio de Janeiro",
                "country": "Brazil"
              }
            },
            "team": "Aston Villa FC",
            "shirt": "23",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Ze Carlos Coutinho",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Dona Esmeralda Coutinho",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 20,
            "name": "Pierre-Emerick Emiliano François Aubameyang ONM",
            "username": "Aubameyang",
            "height": "1.87 m",
            "born": {
              "month": "June",
              "day": "18",
              "year": "1989",
              "place": {
                "city": "Laval",
                "country": "France"
              }
            },
            "team": "Chelsea FC",
            "shirt": "9",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Pierre François Aubameyang",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Margarita Crespo Aubameyang",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 21,
            "name": "Ángel Fabián Di María",
            "username": "Di María",
            "height": "1.80 m",
            "born": {
              "month": "February",
              "day": "14",
              "year": "1988",
              "place": {
                "city": "Rosario",
                "country": "Argentina"
              }
            },
            "team": "Juventus FC",
            "shirt": "22",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Miguel Di María",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Diana Hernández",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 22,
            "name": "Thibaut Nicolas Marc Courtois",
            "username": "Courtois",
            "height": "2.00 m",
            "born": {
              "month": "May",
              "day": "11",
              "year": "1992",
              "place": {
                "city": "Bree",
                "country": "Belgium"
              }
            },
            "team": "Real Madrid CF",
            "shirt": "1",
            "position": "Goalkeeper",
            "parents": [
              {
                "id": 1,
                "name": "Thierry Courtois",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Gitte Courtois",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 23,
            "name": "Oliver George Arthur Watkins",
            "username": "Watkins",
            "height": "1.80 m",
            "born": {
              "month": "December",
              "day": "30",
              "year": "1995",
              "place": {
                "city": "Torquay",
                "country": "United Kingdom"
              }
            },
            "team": "Aston Villa FC",
            "shirt":"11",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Steven Watkins",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Delsi-May",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 24,
            "name": "James David Rodríguez Rubio",
            "username": "James",
            "height": "1.80 m",
            "born": {
              "month": "July",
              "day": "12",
              "year": "1991",
              "place": {
                "city": "Cúcuta",
                "country": "Colombia"
              }
            },
            "team": "Olympiacos FC",
            "shirt": "10",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Wilson James Rodriguez Bedolla",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Maria Del Pilar Rubio",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 25,
            "name": "Francisco Román Alarcón Suárez",
            "username": "Isco",
            "height": "1.76 m",
            "born": {
              "month": "April",
              "day": "21",
              "year": "1992",
              "place": {
                "city": "Benalmádena",
                "country": "Spain"
              }
            },
            "team": "Seviila CF",
            "shirt": "22",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Paco Alarcón",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Jenny Suárez",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 26,
            "name": "Paulo Exequiel Dybala",
            "username": "Dybala",
            "height": "1.77 m",
            "born": {
              "month": "November",
              "day": "15",
              "year": "1993",
              "place": {
                "city": "Laguna Larga",
                "country": "Argentina"
              }
            },
            "team": "A.S Roma",
            "shirt": "21",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Adolfo Dybala",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Alicia de Dybala",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 27,
            "name": "Juan Guillermo Cuadrado Bello",
            "username": "Cuadrado",
            "height": "1.76 m",
            "born": {
              "month": "May",
              "day": "26",
              "year": "1988",
              "place": {
              "city": "Necoclí",
              "country": "Colombia"
            }
          },
          "team": "Juventus FC",
          "shirt": "11",
          "position": "Midfielder",
          "parents": [
          {
            "id": 1,
            "name": "Guillermo Cuadrado",
            "relation": "Father"
          },
          {
            "id": 2,
            "name": "Marcela Bello Guerrero",
            "relation": "Mother"
          }
        ]
        }
        ,
          {
            "id": 28,
            "name": "Julián Álvarez",
            "username": "Álvarez",
            "height": "1.70 m",
            "born": {
              "month": "January",
              "day": "31",
              "year": "2000",
              "place": {
                "city": "Calchín",
                "country": "Argentina"
              }
            },
            "team": "Manchester City FC",
            "shirt": "19",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Gustavo Álvarez",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Mariana Álvarez",
                "relation":"Mother"
              }
            ]
          }
        ,
          {
            "id": 29,
            "name": "Paul Labile Pogba",
            "username": "Pogba",
            "height": "1.91 m",
            "born": {
              "month": "March",
              "day": "15",
              "year": "1993",
              "place": {
                "city": "Lagny-sur-Marne",
                "country": "France"
              }
            },
            "team": "Juventus FC",
            "shirt": "10",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Fassou Antoine Pogba",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Yeo Pogba",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 30,
            "name": "David de Gea Quintana",
            "username": "De Gea",
            "height": "1.92 m",
            "born": {
              "month": "November",
              "day": "7",
              "year": "1990",
              "place": {
                "city": "Madrid",
                "country": "Spain"
              }
            },
            "team": "Man United FC",
            "shirt": "1",
            "position": "Goalkeeper",
            "parents": [
              {
                "id": 1,
                "name": "Jose De Gea",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Marivi Quintana",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 31,
            "name": "Marcus Rashford",
            "username": "Rashford",
            "height": "1.80 m",
            "born": {
              "month": "October",
              "day": "31",
              "year": "1997",
              "place": {
                "city": "Manchester",
                "country": "United Kingdom"
              }
            },
            "team": "Man United FC",
            "shirt": "10",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Robert Rashford",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Melanie Rashford",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 32,
            "name": "Zlatan Ibrahimović",
            "username": "Ibrahimović",
            "height": "1.95 m",
            "born": {
              "month": "October",
              "day": "3",
              "year": "1981",
              "place": {
                "city": "Malmö",
                "country": "Sweden"
              }
            },
            "team": "A.C Milan",
            "shirt": "11",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Šefik Ibrahimović",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Jurka Gravić",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 33,
            "name": "Dušan Vlahović",
            "username": "Vlahović",
            "height": "1.90 m",
            "born": {
              "month": "January",
              "day": "28",
              "year": "2000",
              "place": {
                "city": "Belgrade",
                "country": "Serbia"
              }
            },
            "team": "Juventus FC",
            "shirt": "9",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Miloš Vlahović",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Sladjana Vlahović",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 34,
            "name": "Adrien Thibault Marie Rabiot",
            "username": "Rabiot",
            "height": "1.88 m",
            "born": {
              "month": "April",
              "day": "3",
              "year": "1995",
              "place": {
                "city": "Saint-Maurice",
                "country": "France"
              }
            },
            "team": "Juventus FC",
            "shirt": "25",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Michel Provost",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Veronique Rabiot",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 35,
            "name": "NGolo Kanté",
            "username": "Kanté",
            "height": "1.71 m",
            "born": {
              "month": "March",
              "day": "29",
              "year": "1991",
              "place": {
                "city": "Paris",
                "country": "France"
              }
            },
            "team": "Chelsea FC",
            "shirt": "7",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "unclear",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "unclear",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 36,
            "name": "Federico Chiesa Cavaliere",
            "username": "Chiesa",
            "height": "1.75 m",
            "born": {
              "month": "October",
              "day": "25",
              "year": "1997",
              "place": {
                "city": "Genoa",
                "country": "Italy"
              }
            },
            "team": "Juventus FC",
            "shirt": "7",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Enrico Chiesa",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Francesca Chiesa",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 37,
            "name": "Nicolò Barella",
            "username": "Barella",
            "height": "1.72 m",
            "born": {
              "month": "February",
              "day": "7",
              "year": "1997",
              "place": {
                "city": "Cagliari",
                "country": "Italy"
              }
            },
            "team": "Inter Milan",
            "shirt": "23",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Luca Barella",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Rita Barella",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 38,
            "name": "Pedro González López",
            "username": "Pedri",
            "height": "1.74 m",
            "born": {
              "month": "November",
              "day": "25",
              "year": "2002",
              "place": {
                "city": "Bajamar",
                "country": "Spain"
              }
            },
            "team": "FC Barcelona",
            "shirt": "8",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Fernando",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Maria Rosario",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 39,
            "name": "Matthijs de Ligt",
            "username": "De Ligt",
            "height": "1.89 m",
            "born": {
              "month": "August",
              "day": "12",
              "year": "1999",
              "place": {
                "city": "Leiderdorp",
                "country": "Netherlands"
              }
            },
            "team": "FC Bayern Munich",
            "shirt": "4",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Frank de Ligt",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Vivian de Ligt",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 40,
            "name": "Virgil van Dijk",
            "username": "Virgil",
            "height": "1.95 m",
            "born": {
              "month": "July",
              "day": "8",
              "year": "1991",
              "place": {
                "city": "Breda",
                "country": "Netherlands"
              }
            },
            "team": "Liverpool FC",
            "shirt": "4",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Ron van Dijk",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Hellen Fo Sieeuw",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 41,
            "name": "Nathan Benjamin Aké",
            "username": "Aké",
            "height": "1.80 m",
            "born": {
              "month": "February",
              "day": "18",
              "year": "1995",
              "place": {
                "city": "The Hague",
                "country": "Netherlands"
              }
            },
            "team": "Manchester City FC",
            "shirt": "6",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "Moise Aké",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Ineke Telder",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 42,
            "name": "Jamal Musiala",
            "username": "Musiala",
            "height": "1.83 m",
            "born": {
              "month": "February",
              "day": "26",
              "year": "2003",
              "place": {
                "city": "Stuttgart",
                "country": "Germany"
              }
            },
            "team": "FC Bayern Munich",
            "shirt": "42",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Daniel Richard",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Carolin Musiala",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 43,
            "name": "João Pedro Cavaco Cancelo",
            "username": "Cancelo",
            "height": "1.82 m",
            "born": {
              "month": "May",
              "day": "27",
              "year": "1994",
              "place": {
                "city": "Barreiro",
                "country": "Portugal"
              }
            },
            "team": "FC Bayern Munich",
            "shirt": "22",
            "position": "Defender",
            "parents": [
              {
                "id": 1,
                "name": "unclear",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Filomena Cancelo",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 44,
            "name": "Bernardo Mota Veiga de Carvalho e Silva",
            "username": "Bernardo Silva",
            "height": "1.73 m",
            "born": {
              "month": "August",
              "day": "10",
              "year": "1994",
              "place": {
                "city": "Lisbon",
                "country": "Portugal"
              }
            },
            "team": "Manchester City FC",
            "shirt": "20",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "unclear",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Maria João Mota Veiga",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 45,
            "name": "Riyad Karim Mahrez",
            "username": "Mahrez",
            "height": "1.79 m",
            "born": {
              "month": "February",
              "day": "21",
              "year": "1991",
              "place": {
                "city": "Sarcelles",
                "country": "France"
              }
            },
            "team": "Manchester City FC",
            "shirt": "26",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Ahmed Mahrez",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Halima Mahrez",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 46,
            "name": "Sadio Mané",
            "username": "Mané",
            "height": "1.74 m",
            "born": {
              "month": "April",
              "day": "10",
              "year": "1992",
              "place": {
                "city": "Bambali",
                "country": "Senegal"
              }
            },
            "team": "FC Bayern Munich",
            "shirt": "17",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "unclear",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Satou Toure",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 47,
            "name": "Victor James Osimhen",
            "username": "Osimhen",
            "height": "1.85 m",
            "born": {
              "month": "December",
              "day": "29",
              "year": "1998",
              "place": {
                "city": "Lagos",
                "country": "Nigeria"
              }
            },
            "team": "S.S.C. Napoli",
            "shirt": "9",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Patrick Osimhen",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "unclear",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 48,
            "name": "Aurélien Djani Tchouaméni",
            "username": "Tchouaméni",
            "height": "1.87 m",
            "born": {
              "month": "January",
              "day": "27",
              "year": "2000",
              "place": {
                "city": "Rouen",
                "country": "France"
              }
            },
            "team": "Real Madrid CF",
            "shirt": "18",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Fernand Tchouameni",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "unclear",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 49,
            "name": "Khvicha Kvaratskhelia",
            "username": "Kvaratskhelia",
            "height": "1.83 m",
            "born": {
              "month": "February",
              "day": "12",
              "year": "2001",
              "place": {
                "city": "Tbilisi",
                "country": "Georgia"
              }
            },
            "team": "S.S.C. Napoli",
            "shirt": "77",
            "position": "Forward",
            "parents": [
              {
                "id": 1,
                "name": "Badri Kvaratskhelia",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "Maka Lukava",
                "relation": "Mother"
              }
            ]
          }
        ,
          {
            "id": 50,
            "name": "Enzo Jeremías Fernández",
            "username": "Fernández",
            "height": "1.78 m",
            "born": {
              "month": "January",
              "day": "17",
              "year": "2001",
              "place": {
                "city": "San Martín",
                "country": "Argentina"
              }
            },
            "team": "Chelsea FC",
            "shirt": "5",
            "position": "Midfielder",
            "parents": [
              {
                "id": 1,
                "name": "Raúl and Marta",
                "relation": "Father"
              },
              {
                "id": 2,
                "name": "unclear",
                "relation": "Mother"
              }
            ]
          }
        ]',
        (SELECT user_id
         FROM user_role
         WHERE role_id = (SELECT role_id FROM public.role WHERE role_name = 'ROLE_ADMIN'))

       ),

       ('Trip',

        '
        [
          {
            "id": 1,
            "name": "Angkor wat",
            "hotel": {
              "name": "Sokha hotel",
              "price": "20",
              "place": {
                "city": "Krong Siem Reap",
                "country": "Cambodia"
              }
            },
            "description": "Angkor is a standout amongst the most imperative archeological destinations in South-East Asia. With noteworthy landmarks, a few diverse old urban arrangements and vast water stores, the site is an extraordinary grouping of components vouching for an excellent progress. Temples for example, Angkor Wat, the Bayon, Preah Khan and Ta Prohm, models of Khmer engineering, are firmly connected to their land setting and in addition being permeated with typical essentialness."
          },
          {
            "id": 2,
            "name": "Kratie",
            "hotel": {
              "name": "various restaurants",
              "price": "25",
              "place": {
                "city": "Kratie",
                "country": "Cambodia"
              }
            },
            "description": "Kratie is often associated with Irrawaddy dolphins or Mekong Dolphins. There is an exotic range of seafood items and baskets of fruits and vegetables in the Kratie Central Market. Another tourist attraction in Kratie is Mekong Turtle Conservation Centre. You can hire a boat and go looking for Irrawaddy dolphins, take a look at a few local pagodas, or grab a few beers and watch the sunset at the Mekong river."
          },
          {
            "id": 2,
            "name": "Kratie",
            "hotel": {
              "name": "various restaurants",
              "price": "25",
              "place": {
                "city": "Kratie",
                "country": "Cambodia"
              }
            },
            "description": "Kratie is often associated with Irrawaddy dolphins or Mekong Dolphins. There is an exotic range of seafood items and baskets of fruits and vegetables in the Kratie Central Market. Another tourist attraction in Kratie is Mekong Turtle Conservation Centre. You can hire a boat and go looking for Irrawaddy dolphins, take a look at a few local pagodas, or grab a few beers and watch the sunset at the Mekong river."
          },
          {
            "id": 3,
            "name": "Koh Rong Samloem",
            "hotel": {
              "name": "numerous hostels",
              "price": "25",
              "place": {
                "location": "South-west Coast",
                "country": "Cambodia"
              }
            },
            "description": "Another place to Cambodian itinerary is Koh Rong Samloem, which is a popular choice for divers. The main attraction of this beautiful place is the beaches along the sea coast. You can enjoy various water sport activities like diving and snorkeling along the beach There are numerous hostels, hotels, and resorts where you can stay with your friends and family to enjoy along the sea coast. It still stands aloof from the eyes of lots of visitors. Hence, you can experience the purity of the island. If you are thinking of traveling to Southeast Asia, this island deserves a top spot on your list."
          },
          {
            "id": 4,
            "name": "Sihanoukville",
            "hotel": {
              "name": " sufficient hotels",
              "price": "30",
              "place": {
                "location": "Sihanoukville Province",
                "country": "Cambodia"
              }
            },
            "description": "Well known by the other name Kampong Som, Sihanoukville is a coastal city in Cambodia. It has several beaches and small islands. This tourist attraction is famous for sufficient hotels, restaurants, casinos, and bars. It is a great place to spend a vacation with your family in a peaceful environment."
          },
          {
            "id": 5,
            "name": "Tonlé Sap Lake",
            "hotel": {
              "name": " sufficient hotels",
              "price": "30",
              "place": {
                "location": "Sihanoukville Province",
                "country": "Cambodia"
              }
            },
            "description": "Located in Siem Reap, Tonlé Sap Lake is the largest inundated freshwater lake in Cambodia. The massive lake is about 250 km long and 100 km wide which makes it impossible to see the opposite shore from the ground level."
          },
          {
            "id": 6,
            "name": "Koh pen beach",
            "hotel": {
              "name": "pka chhuk hotel",
              "price": "30",
              "place": {
                "location": "Kampong Cham Province",
                "country": "Cambodia"
              }
            },
            "description": "Located in Kampong Cham, Koh pen beach is the largest inundated freshwater beach in Cambodia. The massive lake is about 250 km long and 100 km wide which makes it impossible to see the opposite shore from the ground level."
          },
          {
            "id": 7,
            "name": "Koh pen beach",
            "hotel": {
              "name": "pka chhuk hotel",
              "price": "30",
              "place": {
                "location": "Kampong Cham Province",
                "country": "Cambodia"
              }
            },
            "description": "Located in Kampong Cham, Koh pen beach is the largest inundated freshwater beach in Cambodia. The massive lake is about 250 km long and 100 km wide which makes it impossible to see the opposite shore from the ground level."
          },
          {
            "id": 8,
            "name": "kong rey mountin",
            "hotel": {
              "name": "kong rey hotel",
              "price": "30",
              "place": {
                "location": "Kraties Province",
                "country": "Cambodia"
              }
            },
            "description": "Located in Kraties Province, kong rey mountin is the largest inundated freshwater mountin in Cambodia. The massive lake is about 250 km long and 100 km wide which makes it impossible to see the opposite shore from the ground level."
          },
          {
            "id": 9,
            "name": "smov tonle restaurants",
            "hotel": {
              "name": "pka chhuk hotel",
              "price": "30",
              "place": {
                "location": "Kampong Cham Province",
                "country": "Cambodia"
              }
            },
            "description": "Located in Kampong Cham, smov tonle restaurants is the largest inundated freshwater restaurants in Cambodia. The massive restaurants is about 250 km long and 100 km wide which makes it impossible to see the opposite shore from the ground level."
          },
          {
            "id": 10,
            "name": "Kampot Salt Fields",
            "hotel": {
              "name": "Nary Garden,Kampit Riverfront, Candy Pepper, Banyan Tree Hostel, Maya Bunglows",
              "price": "40",
              "place": {
                "location": "Kampot Province",
                "country": "Cambodia"
              }
            },
            "description": "View ancient ruins at the Kampot Kampong Trach caves, go boating on the river and watch glistening waterfalls in this idyllic location."
          },
          {
            "id": 11,
            "name": "Kaoh Trong",
            "hotel": {
              "name": "Sorya Guest House, Balcony Kratie, Rajbori Vilas Resort, Star Backpeckers Guesthouse, River Dolphin Hotel, Arun Mekong Guest House",
              "price": "40",
              "place": {
                "location": "Phnom Sombok",
                "country": "Cambodia"
              }
            },
            "description": "Enjoy a magical sunset at the Mekong River here and also watch the rare Irrawaddy dolphins in action. The French buildings here are definitely among the top places to visit in Cambodia."
          },
          {
            "id": 12,
            "name": "Otres Beach, Ochheuteal Beach",
            "hotel": {
              "name": "Naia Resort, Sok Sabay Resort, Sea Breeze Resort, RedHouse, Bake and Bake GuestHouse, Lakshmi Bunglow",
              "price": "40",
              "place": {
                "location": "Sihanoukville",
                "country": "Cambodia"
              }
            },
            "description": "Spend the day at a beach shack on any one of these pristine six beaches here to enjoy a fun holiday. There are a lot of things to do in Sihanoukville like exploring the marine life, relaxing at the beaches, swimming and more."
          },
          {
            "id": 13,
            "name": " Street Food In Siem Reap: Relish The Distinct Flavors Of Cambodian Cuisine!",
            "hotel": {
              "name": "Xing Angkor Hotel, Ta Prohm Hotel, Chronicle Angkor Hotel, The Privilege Boutique, The Privilege Boutique",
              "price": "40",
              "place": {
                "location": "Siem Reap",
                "country": "Cambodia"
              }
            },
            "description": " This should definitely be on your list of the top 30 places to visit in Cambodia. Angkor Wat temples, Bayon and Angkor Thom are some of the best places to visit in Siem"
          },
          {
            "id": 14,
            "name": "Koh Ker",
            "hotel": {
              "name": "Xing Angkor Hotel, Ta Prohm Hotel, Chronicle Angkor Hotel, The Privilege Boutique, The Privilege Boutique",
              "price": "40",
              "place": {
                "location": "Siem Reap",
                "country": "Cambodia"
              }
            },
            "description": "The temples in Koh Ker are one of the famous Cambodia tourist spots. The temple complex here is around 3 km long and consists of a number of temples and is considered one of the places to see in Cambodia."
          },
          {
            "id": 15,
            "name": "The City Of The Brahma’s Faces",
            "hotel": {
              "name": "Christian Homestay, VS Sweet Home, Family Homestay, Meas Family Homestay, Christian Garden House",
              "price": "40",
              "place": {
                "location": "Phnom Penh",
                "country": "Cambodia"
              }
            },
            "description": "Phnom Penh still retains its charm as the leafy capital city of Cambodia with its palaces and wats. Located at the conjunction of three grand rivers- the Tonle Sap, the Mekong and the Bassac river, this city now houses a number of hots"
          },
          {
            "id": 16,
            "name": "Krong Ta Khmau",
            "hotel": {
              "name": "prah hotel",
              "price": "40",
              "place": {
                "location": "Kandal province",
                "country": "Cambodia"
              }
            },
            "description": " Just 11 km away from the Cambodian capital, Krong Ta Khmau is one of the best places to see in Cambodia if you are on a leisure trip. You will find a variety of temples, pagodas, including the famous Wat Kropeu overlooking the peaceful of Wat S’ang by the side of lake Boeng Cheung Loung. "
          },
          {
            "id": 17,
            "name": "Bou Sra Waterfall, Phnom Prich Wildlife.",
            "hotel": {
              "name": "Route 76 Guest House, Gibbon Lodge",
              "price": "40",
              "place": {
                "location": "Mondulkiri",
                "country": "Cambodia"
              }
            },
            "description": "Located in the eastern part of Cambodia, Mondulkiri is an interesting place to visit in Cambodia due to its abundant wildlife and natural beauty. As you step foot into this province, you will be greeted by rolling lush hills, thick forests, flora and fauna, and one of the best waterfalls in Cambodia."
          },
          {
            "id": 18,
            "name": " Temple of Preah Vihear, Koh Ker",
            "hotel": {
              "name": " Koh Ker Temples Garden Hotel and Restaurant",
              "price": "40",
              "place": {
                "location": "Preah Vihear",
                "country": "Cambodia"
              }
            },
            "description": "The Preah Vihear province is known for its tropical hardwood forests and lush countryscapes but its main alluring factor is the Prasat Preah Vihear complex. Pay a visit to this large Hindu temple complex that is situated atop a cliff in the Dangrek Mountains. "
          },
          {
            "id": 19,
            "name": "Malis Restaurant, Phnom Penh",
            "hotel": {
              "name": "Malis Restaurant, Phnom Penh",
              "price": "40",
              "place": {
                "location": "Phnom Penh",
                "country": "Cambodia"
              }
            },
            "description": "Malis Restaurant, Phnom Penh: Malis is a renowned restaurant in Phnom Penh that offers authentic Cambodian cuisine. It is known for its elegant ambiance, attentive service, and delicious Khmer dishes made with fresh, local ingredients. Malis is a great place to experience traditional Cambodian flavors and culinary traditions."
          },
          {
            "id": 20,
            "name": "Tonle Sap Lake",
            "hotel": {
              "name": " Prek Toal Home Stay, Chamkachuk Home",
              "price": "40",
              "place": {
                "location": "Seim Reab",
                "country": "Cambodia"
              }
            },
            "description": "The Tonle Sap Lake – one of popular places to go in Cambodia – is also among Cambodia’s best freshwater bodies. It stretches across the northwest of Cambodia and is surrounded by a number of floating villages, where you can witness a myriad of migratory birds, 200 species of fish, crocodiles, macaques."
          },
          {
            "id": 21,
            "name": "Kep National Park",
            "hotel": {
              "name": "Sea Lovers Guesthouse, Khmer House Hostel",
              "price": "40",
              "place": {
                "location": "Kep",
                "country": "Cambodia"
              }
            },
            "description": "Charming locations, quiet beaches and friendly people make Kep one of the cool places to visit for Cambodia sightseeing. Take a lazy stroll along the shiny white shores of the Kep Beach, view the bottomless statue and enjoy some delicious fare from the seafood vendors here. "
          },
          {
            "id": 22,
            "name": "The Land Of Casinos",
            "hotel": {
              "name": "Hak Huot Hotel, Hao Lai Deng Hotel, Holiday Poipet ",
              "price": "40",
              "place": {
                "location": "Poipet",
                "country": "Cambodia"
              }
            },
            "description": "Poipet is the land of casinos and karaoke bars where the locals join in with the tourists to enjoy a fun time. Explore the beer gardens here or enjoy some Khmer coffee at the local shops here. "
          },
          {
            "id": 23,
            "name": "Sugar Palm Restaurant, Siem Reap",
            "hotel": {
              "name": "Sugar Palm Restaurant",
              "price": "40",
              "place": {
                "location": "Siem Reap",
                "country": "Cambodia"
              }
            },
            "description": "Sugar Palm Restaurant, Siem Reap: Sugar Palm is a popular restaurant located in Siem Reap, near the famous Angkor Wat temple complex. It is known for its traditional Khmer dishes prepared with a modern twist. The restaurant offers a relaxed and cozy atmosphere, with indoor and outdoor seating options. Sugar Palm is a favorite among both locals and tourists visiting Siem Reap."
          },
          {
            "id": 24,
            "name": "The Lush Countryside",
            "hotel": {
              "name": "Pomme Hostel , Sangker Villa, Battambang Resort",
              "price": "40",
              "place": {
                "location": " Battambang",
                "country": "Cambodia"
              }
            },
            "description": "The lush countryside and the quirky cafes at Battambang make it one of the tourist places in Cambodia. Enjoy a bike ride along the rice paddy fields that are lined by lakes and streams and learn the art of rice wine cultivation as well as weaving beautiful traditional clothing."
          },
          {
            "id": 25,
            "name": "Tuol Sleng Genocide Museum",
            "hotel": {
              "name": "V Boutique Hotel, Rambutan Resort – Phnom Penh",
              "price": "25",
              "place": {
                "location": "The Dark Tales",
                "country": "Cambodia"
              }
            },
            "description": "The Tuol Sleng Genocide Museum holds one of the darkest history and secrets and is one of the oddest best places to visit in Cambodia. The museum serves as a reminder of the heinous crimes of the Khmer Rouge back in the 1970s. The leaders were very much involved in cruel practices in their genocidal behavior and the museum attempted to reflect the same. "
          },
          {
            "id": 26,
            "name": "The Royal Sword",
            "hotel": {
              "name": "Pomme Hostel",
              "price": "40",
              "place": {
                "location": "Preah Khan",
                "country": "Cambodia"
              }
            },
            "description": " Preah Khan is one of the most popular tourist attractions around in Cambodia. It is located northeast of the Angkor Archaeological Park and is an infamous imprint of the rich history of Cambodia."
          },
          {
            "id": 27,
            "name": "The Shopping Paradise",
            "hotel": {
              "name": "Yeak Loam Hotel, Coffee Tanam Resort",
              "price": "20",
              "place": {
                "location": "Banlung",
                "country": "Cambodia"
              }
            },
            "description": "Next on the list of the amazing spots around Cambodia is Banlung. This is an amazing change of scenery from the traditional beaches and seaside. This is a part of the town that caters to all your shopping needs. It is a commercial and urban marketplace to help you take back souvenirs for your loved ones. "
          },
          {
            "id": 28,
            "name": "National Museum of Cambodia",
            "hotel": {
              "name": "Sokha hotel",
              "price": "40",
              "place": {
                "location": "phnom penh",
                "country": "Cambodia"
              }
            },
            "description": "Home to one of the finest Khmer sculpture collections, it is one of the top museums in Phnom Penh, the capital. Considered as the best places to visit in Cambodia, if you are a history enthusiast or looking to explore the culture of this beautiful Asian country to its fullest. One of the first things to see in the museum includes a bronze reclining Vishnu statue. "
          },
          {
            "id": 29,
            "name": "War Museum",
            "hotel": {
              "name": "Sokha hotel",
              "price": "40",
              "place": {
                "location": "phnom penh",
                "country": "Cambodia"
              }
            },
            "description": "If history and the varying happenstances dating back is something that tickles your senses, you would definitely want to visit the War Museum. The museum is like a perfect time machine to take you back to the days of the war that the place witnessed. From jet fighter planes to artillery guns, the varying range of rich history is what one needs to witness around."
          },
          {
            "id": 30,
            "name": "Koh Russei",
            "hotel": {
              "name": "Koh Russei restuarant",
              "price": "40",
              "place": {
                "location": "Koh Russei",
                "country": "Cambodia"
              }
            },
            "description": "The Bamboo Island is one of the most popular sightseeing spots around in Cambodia. Also known as Koh Russei, this is one of the busiest islands in the entirety of Thailand and Cambodia with tourists infiltrating the place. Even though the island is quite quaint, the tourism around is beyond amazing for you to look into."
          },
          {
            "id": 31,
            "name": "Bayon Temple",
            "hotel": {
              "name": "sokha hotel",
              "price": "40",
              "place": {
                "location": "Seim Reab",
                "country": "Cambodia"
              }
            },
            "description": "The Bayon temple is one of the most beautiful renditions of the intricate art and architecture around in Cambodia. It is located in the popular site of Angkor Thom, the capital of the Khmer empire. This ancient temple is part of the rich history of the place and holds a significant place in the tourism of Cambodia."
          },
          {
            "id": 32,
            "name": "Bokor Hill Station",
            "hotel": {
              "name": "Bokor hotel",
              "price": "80",
              "place": {
                "location": "Bokor, Kampot",
                "country": "Cambodia"
              }
            },
            "description": "The best thing about the place is the eerie feeling around because of the dense blanket of fog that covers the environment."
          },
          {
            "id": 33,
            "name": "Phnom Tamao Wildlife Rescue Center",
            "hotel": {
              "name": "Eco Garden Residences, Eco Garden Residences",
              "price": "40",
              "place": {
                "location": "Takeo Province",
                "country": "Cambodai"
              }
            },
            "description": "For the wildlife lovers the Phnom Tamao Wildlife Rescue will be a perfect place to head to in Cambodia. Spread across an area of 6,000 acres, this reserve is considered as the largest zoo in the country which is managed by the administration of Cambodian forestry."
          },
          {
            "id": 34,
            "name": " Battambang Bat Caves",
            "hotel": {
              "name": "Battambang hotel",
              "price": "40",
              "place": {
                "location": "Battambang",
                "country": "Cambodia"
              }
            },
            "description": "It might be a freaking out location, but the Battambang Bat Caves is a must visit. Situated at Mount Sampeou, this place is one of the top most tourist attractions where people come to take a glimpse of the bats. The best time to visit this place is in the evening when all the bats fly out from the caves. "
          },
          {
            "id": 35,
            "name": "Paris",
            "hotel": {
              "name": "La Reserve Paris - Hotel and Spa",
              "price": "40",
              "place": {
                "location": "Paris",
                "country": "France"
              }
            },
            "description": "The City of Light draws millions of visitors every year with its unforgettable ambiance. Of course, the divine cuisine and vast art collections deserve some of the credit as well."
          },
          {
            "id": 36,
            "name": "Bora Bora",
            "hotel": {
              "name": "Four Seasons Resort Bora Bora",
              "price": "40",
              "place": {
                "location": "Motu Tehotu",
                "country": "Bora Bora"
              }
            },
            "description": "The resort''s wave-shaped infinity pool overlooks the ocean. A full-service spa is nestled at the lagoon''s edge. The inner Lagoon Sanctuary teems with tropical marine life and is ideal for snorkeling."
          },
          {
            "id": 37,
            "name": "The Great Barrier Reef",
            "hotel": {
              "name": "flora hotel",
              "price": "40",
              "place": {
                "location": " Australia",
                "country": " Australia"
              }
            },
            "description": "The Great Barrier Reef is one of the undisputed best vacation spots for anyone who wants the opportunity to glimpse one of the most incredible marvels of nature."
          },
          {
            "id": 38,
            "name": "Plitvice Lakes",
            "hotel": {
              "name": "Zagreb hotel",
              "price": "40",
              "place": {
                "location": "Zagreb",
                "country": "Croatia"
              }
            },
            "description": "These lakes consist of 16 bodies of water that are all joined together by a variety of cascading waterfalls and fascinating bridges, flanked by age-old emerald forests that hold wildlife aplenty: birds, wolves, bears, and more!"
          },
          {
            "id": 39,
            "name": "Zagreb",
            "hotel": {
              "name": "Zaru hotel",
              "price": "40",
              "place": {
                "location": "Adriatic Sea",
                "country": "Italy"
              }
            },
            "description": "tretching from the heart of the Apennines to the Adriatic Sea on the peninsula''s southeastern side, Abruzzo, Italy has long been one of the country''s most overlooked destinations despite its unspoiled villages, picturesque Trabocchi Coast, and stunning natural escapes."
          },
          {
            "id": 40,
            "name": "Bali",
            "hotel": {
              "name": "Bali hotel",
              "price": "40",
              "place": {
                "location": "Bali Island",
                "country": "Indonesia"
              }
            },
            "description": "You’ll find beaches, volcanoes, Komodo dragons and jungles sheltering elephants, orangutans and tigers. Basically, it’s paradise."
          },
          {
            "id": 41,
            "name": "New York",
            "hotel": {
              "name": "Rose hotel",
              "price": "40",
              "place": {
                "location": "New York",
                "country": "New York"
              }
            },
            "description": "New York is one of America’s most exciting states. With charming upstate scenery, world-class cuisine and culture and more things to do than you could fit in one lifetime. The city’s five boroughs all have special features; it’s almost impossible to narrow it down"
          },
          {
            "id": 42,
            "name": "Rome",
            "hotel": {
              "name": "Raem Hotel",
              "price": "40",
              "place": {
                "location": "Rome",
                "country": "Italy"
              }
            },
            "description": "Whether it’s your first time in Rome or your 50th, the best thing about this city is that you’ll always discover something new each time you stroll the scenic streets."
          },
          {
            "id": 43,
            "name": "Tokyo",
            "hotel": {
              "name": "ConRad Tokyo",
              "price": "40",
              "place": {
                "location": "Tokyo",
                "country": "Japan"
              }
            },
            "description": "Visiting Tokyo is like visiting the future—flashing neon lights, incredible technology—yet there’s still a rich sense of culture and history."
          },
          {
            "id": 44,
            "name": "Petra",
            "hotel": {
              "name": "Tra Boutique hotel",
              "price": "40",
              "place": {
                "location": "Petra",
                "country": "Jordan"
              }
            },
            "description": "The ancient Nabatean city of Petra in southern Jordan is surrounded by beautiful red rocks and steep gorges. The world wonder is without a doubt Jordan’s most valuable treasure and greatest tourist attraction."
          },
          {
            "id": 45,
            "name": "Rio de Janeiro",
            "hotel": {
              "name": "Rio Hotel",
              "price": "40",
              "place": {
                "location": "Rio de Janeiro",
                "country": "Brazil"
              }
            },
            "description": "Rio de Janeiro has always been one of the most iconic cities in the world with instantly recognizable landscapes and landmarks"
          },
          {
            "id": 46,
            "name": "London",
            "hotel": {
              "name": "The Clermont charing cross",
              "price": "40",
              "place": {
                "location": "London",
                "country": "England"
              }
            },
            "description": "Pretty pink restaurants, futuristic space-age toilets and jungle skyline views are just some of our favorite things about London. And of course, all the classics: Big Ben, red phone boxes and world-class museums and galleries"
          },
          {
            "id": 47,
            "name": "Santiago",
            "hotel": {
              "name": "Solace hotel",
              "price": "40",
              "place": {
                "location": "Santiago",
                "country": "Chile"
              }
            },
            "description": "Santiago is a cosmopolitan city with the very best of Chilean culture; art galleries, design shops and handicraft markets, as well as lively Latino nightlife. You’ll stroll through historic neighborhoods with pretty winding streets and charming bars and cafes"
          },
          {
            "id": 48,
            "name": "Cairo",
            "hotel": {
              "name": "King Hotel",
              "price": "40",
              "place": {
                "location": "Cairo",
                "country": "Egypt"
              }
            },
            "description": "Cairo is one of the most ancient cities in the world. Sitting on the Nile river with wonderful museums, vibrant culture and friendly locals, it makes for a great holiday"
          },
          {
            "id": 49,
            "name": "Copenhagen",
            "hotel": {
              "name": "Osterport hotel",
              "price": "40",
              "place": {
                "location": "Copenhagen",
                "country": "Denmark"
              }
            },
            "description": "Copenhagen’s rustic fishing ports, modern graffiti and winding red brick streets are just some of what makes it such a beautiful bucket list destination. It oozes Scandi cool from every corner, with top-notch food, stylish design and an always hip atmosphere."
          },
          {
            "id": 50,
            "name": "Seoul",
            "hotel": {
              "name": "Shilla stay",
              "price": "40",
              "place": {
                "location": "Seoul",
                "country": "Korea"
              }
            },
            "description": "Seoul is a vibrant metropolis where old-meets-new, with pop culture (K-Pop!) alongside Buddhist temples"
          }
        ]
        ',(SELECT user_id
        FROM user_role
        WHERE role_id = (SELECT role_id FROM public.role WHERE role_name = 'ROLE_ADMIN'))

       );