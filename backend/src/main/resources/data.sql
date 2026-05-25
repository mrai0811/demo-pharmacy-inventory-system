INSERT IGNORE INTO category (name, description) VALUES
('Antibiotics',       'Medicines that fight bacterial infections'),
('Analgesics',        'Pain relievers and fever reducers'),
('Vitamins',          'Dietary supplements and vitamins'),
('Antihypertensives', 'Blood pressure medications'),
('Antidiabetics',     'Diabetes management medicines');

INSERT IGNORE INTO supplier (name, contact_email, phone, address) VALUES
('MediCorp',   'orders@medicorp.com',   '555-1000', '123 Health Ave, Dallas TX'),
('PharmaDist', 'supply@pharmadist.com', '555-2000', '456 Medical Blvd, Houston TX'),
('GlobalMed',  'info@globalmed.com',    '555-3000', '789 Pharma St, Austin TX');

INSERT IGNORE INTO medicine (name, generic_name, manufacturer, price, stock_quantity, expiry_date, category_id, supplier_id) VALUES
('Amoxil',        'Amoxicillin',             'GSK',    12.50, 200, '2026-12-01', 1, 1),
('Panadol',       'Paracetamol',             'GSK',     5.00, 500, '2027-06-01', 2, 1),
('Brufen',        'Ibuprofen',               'Abbott',  8.75,  40, '2026-03-15', 2, 2),
('Vitamin C',     'Ascorbic Acid',           'Bayer',   3.25,  18, '2025-08-01', 3, 2),
('Augmentin',     'Amoxicillin/Clavulanate', 'GSK',    22.00,  88, '2027-01-20', 1, 1),
('Amlodipine',    'Amlodipine Besylate',     'Pfizer', 15.75, 120, '2027-03-10', 4, 3),
('Aspirin',       'Acetylsalicylic Acid',    'Bayer',   4.50,  45, '2026-09-01', 2, 2),
('Vitamin D3',    'Cholecalciferol',         'Solgar',  9.00,  15, '2026-05-01', 3, 3),
('Ciprofloxacin', 'Ciprofloxacin HCl',       'Bayer',  18.00,  75, '2026-11-15', 1, 1),
('Metformin',     'Metformin HCl',           'Merck',  11.00, 160, '2027-04-01', 5, 3);