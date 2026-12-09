MERGE INTO client (name, rfc, rs) KEY (rfc) VALUES ('Acme Demo', 'AAA010101AAA', 'Acme Demo SA de CV');
MERGE INTO client (name, rfc, rs) KEY (rfc) VALUES ('Beta Demo', 'BBB020202BBB', 'Beta Demo SA de CV');
MERGE INTO product (code, name, description, price) KEY (code) VALUES ('TAL-001', 'Taladro', 'Taladro percutor 1/2"', 1299.00);
MERGE INTO product (code, name, description, price) KEY (code) VALUES ('MAR-001', 'Martillo', 'Martillo de acero 16 oz', 189.50);
