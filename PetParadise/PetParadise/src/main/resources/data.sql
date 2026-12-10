INSERT INTO customer (name, email, password, role, has_yard, activity_level, has_kids, preferred_species)
VALUES ('Elena Staff', 'staff@petparadise.com', 'staff123', 'STAFF', true, 'HIGH', false, 'DOG');

INSERT INTO customer (name, email, password, role, has_yard, activity_level, has_kids, preferred_species)
VALUES ('Marko Adopter', 'marko@example.com', 'marko123', 'ADOPTER', true, 'HIGH', true, 'DOG');

INSERT INTO customer (name, email, password, role, has_yard, activity_level, has_kids, preferred_species)
VALUES ('Sara Adopter', 'sara@example.com', 'sara123', 'ADOPTER', false, 'LOW', false, 'CAT');

INSERT INTO animal (species, breed, animal_name, age, gender, is_good_with_kids, energy_level, cuddly, friendly, requires_yard, animal_status)
VALUES ('DOG', 'Golden Retriever', 'Max', 2, 'MALE', true, 'HIGH', true, true, true, 'AVAILABLE');

INSERT INTO animal (species, breed, animal_name, age, gender, is_good_with_kids, energy_level, cuddly, friendly, requires_yard, animal_status)
VALUES ('CAT', 'British Shorthair', 'Luna', 3, 'FEMALE', true, 'LOW', true, true, false, 'AVAILABLE');

INSERT INTO animal (species, breed, animal_name, age, gender, is_good_with_kids, energy_level, cuddly, friendly, requires_yard, animal_status)
VALUES ('DOG', 'Beagle', 'Buddy', 1, 'MALE', true, 'HIGH', false, true, false, 'AVAILABLE');

INSERT INTO product (name, description, category, price, quantity, status)
VALUES ('Organic Dry Kibble 5kg', 'Balanced nutrition for active dogs', 'FOOD', 28.50, 15, 'AVAILABLE');

INSERT INTO product (name, description, category, price, quantity, status)
VALUES ('Plush Squeaky Rope Toy', 'Durable tug and chew toy', 'TOY', 12.00, 25, 'AVAILABLE');

INSERT INTO product (name, description, category, price, quantity, status)
VALUES ('Cozy Orthopedic Pet Bed', 'Washable memory foam cushion', 'PET_FURNITURE', 45.00, 8, 'AVAILABLE');

INSERT INTO appointment (time_of_appointment, appointment_type, customer_id)
VALUES ('2026-12-15 10:00:00', 'VET', 2);

INSERT INTO appointment (time_of_appointment, appointment_type, customer_id)
VALUES ('2026-12-15 14:00:00', 'GROOMING', 3);