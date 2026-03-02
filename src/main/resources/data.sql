-- =============================================================
-- Seed Data for B2B E-Commerce Shipping Charge Estimator
-- =============================================================

-- ─── Customers (Kirana Stores) ──────────────────────────────
INSERT INTO customers (id, name, phone_number, email, address, pincode, gst_number, latitude, longitude) VALUES
(1, 'Shree Kirana Store',  '9847012345', 'shree@example.com',   '12 MG Road, Bangalore',    '560001', 'GST29ABCDE1234F1Z5', 11.232,  23.445495),
(2, 'Andheri Mini Mart',   '9101098765', 'andheri@example.com',  '45 Andheri West, Mumbai',  '400053', 'GST27FGHIJ5678K2Y3', 17.232,  33.445495),
(3, 'Rajesh General Store','9876501234', 'rajesh@example.com',   '78 Park Street, Kolkata',  '700016', 'GST19KLMNO9012P3Q4', 22.5726, 88.3639),
(4, 'Lakshmi Provisions',  '9988776655', 'lakshmi@example.com',  '23 Anna Nagar, Chennai',   '600040', 'GST33PQRST3456R5S6', 13.0827, 80.2707);

-- ─── Sellers ────────────────────────────────────────────────
INSERT INTO sellers (id, name, email, phone_number, address, rating, latitude, longitude) VALUES
(1, 'Nestle Seller',  'nestle@example.com',  '9876543210', 'Industrial Area, Delhi NCR',    4.5, 13.5, 35.0),
(2, 'Rice Seller',    'rice@example.com',    '9876543211', 'Grain Market, Hyderabad',       4.2, 15.0, 30.0),
(3, 'Sugar Seller',   'sugar@example.com',   '9876543212', 'Commodity Hub, Chennai',        4.8, 18.0, 28.0),
(4, 'Spice Seller',   'spice@example.com',   '9876543213', 'Spice Lane, Kochi',             4.6, 9.9312, 76.2673);

-- ─── Products ───────────────────────────────────────────────
INSERT INTO products (id, name, description, category, selling_price, weight_kg, length_cm, width_cm, height_cm, stock_quantity, seller_id) VALUES
(1, 'Maggie 500g Packet',  'Maggie instant noodles 500g pack',    'Noodles',  10.0,    0.5,   10.0,  10.0,  10.0,  1000, 1),
(2, 'Rice Bag 10Kg',       'Premium basmati rice 10kg bag',       'Rice',     500.0,  10.0,  100.0,  80.0,  50.0,   500, 2),
(3, 'Sugar Bag 25kg',      'White granulated sugar 25kg bag',     'Sugar',    700.0,  25.0,  100.0,  90.0,  60.0,   300, 3),
(4, 'Turmeric Powder 1Kg', 'Organic turmeric powder 1kg pack',   'Spices',    80.0,   1.0,   15.0,  10.0,  10.0,   800, 4),
(5, 'Maggie 200g Packet',  'Maggie instant noodles 200g pack',    'Noodles',   5.0,    0.2,    8.0,   8.0,   5.0,  2000, 1);

-- ─── Warehouses ─────────────────────────────────────────────
INSERT INTO warehouses (id, name, latitude, longitude, capacity_tons, current_occupancy_tons, is_active) VALUES
(1, 'BLR_Warehouse',   12.99999, 37.923273, 5000.0, 1200.0, TRUE),
(2, 'MUMB_Warehouse',  11.99999, 27.923273, 8000.0, 3500.0, TRUE),
(3, 'DEL_Warehouse',   28.70410, 77.102500, 6000.0, 2000.0, TRUE);
