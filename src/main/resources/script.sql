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
    role_id uuid references role,
    user_id uuid references app_user
);


-- Create temp_otp
DROP TABLE IF EXISTS temp_otp CASCADE;
CREATE TABLE IF NOT EXISTS temp_otp
(
    temp_id      uuid default uuid_generate_v4() primary key,
    otp_code     varchar(15),
    expired_date timestamp,
    user_id      uuid references app_user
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
CREATE TABLE IF NOT EXISTS controller
(
    controller_id   uuid default uuid_generate_v4() primary key,
    controller_name varchar(255) not null,
    created_date    timestamp,
    updated_date    timestamp,
    base_route      varchar(255) not null,
    project_id      uuid references project
);

-- Create the favourite table
DROP TABLE IF EXISTS favourite CASCADE;
CREATE TABLE IF NOT EXISTS favourite
(
    user_id    uuid references app_user,
    project_id uuid references project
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
    response_body jsonb       not null,
    request_body  jsonb,
    header        jsonb       not null,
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
values
    ('Product',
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
        , '37fa34c5-b64e-4251-a60a-ceba43e5bdfc'
    );