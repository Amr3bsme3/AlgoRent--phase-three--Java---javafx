USE CollegeApartmentBooking;
GO

-- Insert Admin users
INSERT INTO Admin (name, email, password_hash) VALUES 
('Admin User', 'admin@college.edu', 'hashed_password_here'),
('System Admin', 'sysadmin@college.edu', 'hashed_password_here');

-- Insert Users with different user types
INSERT INTO Users (name, email, password_hash, usertype, Fixertype, gov, makan) VALUES
-- Students
('John Smith', 'john.smith@student.edu', 'hashed_password', 'Studend', NULL, 'Cairo', 'Downtown'),
('Sarah Johnson', 'sarah.j@student.edu', 'hashed_password', 'Studend', NULL, 'Giza', 'Dokki'),
('Mohammed Ali', 'mohammed.a@student.edu', 'hashed_password', 'Studend', NULL, 'Alexandria', 'Montazah'),
-- Fixers
('Ahmed Hassan', 'ahmed.h@fixers.com', 'hashed_password', 'Fixer', 'Plumber', 'Cairo', 'Nasr City'),
('Omar Mahmoud', 'omar.m@fixers.com', 'hashed_password', 'Fixer', 'Electrician', 'Cairo', 'Maadi'),
('Khaled Samy', 'khaled.s@fixers.com', 'hashed_password', 'Fixer', 'Hand Man', 'Giza', 'Haram'),
-- Shop Owners
('Layla Adel', 'layla.adel@shops.com', 'hashed_password', 'ShopOwner', NULL, 'Cairo', 'October'),
('Hassan Mostafa', 'hassan.m@shops.com', 'hashed_password', 'ShopOwner', NULL, 'Alexandria', 'Smouha'),
-- Apartment Owners
('Nour Ibrahim', 'nour.i@apartments.com', 'hashed_password', 'ApartmentOwner', NULL, 'Cairo', 'Garden City'),
('Amr Youssef', 'amr.y@apartments.com', 'hashed_password', 'ApartmentOwner', NULL, 'Giza', '6th October'),
('Fatma Hussein', 'fatma.h@apartments.com', 'hashed_password', 'ApartmentOwner', NULL, 'Alexandria', 'Miami');

-- Insert Apartments
INSERT INTO Apartment (description, location, capacity, price, gender, time_of_availability, bedrooms, bathrooms, users_id, created_at) VALUES
('Modern Studio Apartment Near University', 'Cairo University Road, Giza', 1, 2500.00, 'Male', 'Available Immediately', 1, 1, 9, GETDATE()),
('Spacious 2-Bedroom with Balcony', 'Nasr City, Cairo', 3, 5000.00, 'Female', 'Available from July 2023', 2, 2, 9, DATEADD(day, -10, GETDATE())),
('Luxury 3-Bedroom with River View', 'Garden City, Cairo', 4, 7500.00, NULL, 'Available from August 2023', 3, 2, 10, DATEADD(day, -15, GETDATE())),
('Economic Single Room', 'Downtown, Cairo', 1, 1800.00, 'Male', 'Available Immediately', 1, 1, 10, DATEADD(day, -5, GETDATE())),
('Family Apartment with Garden Access', '6th October, Giza', 5, 6000.00, NULL, 'Available from September 2023', 3, 2, 11, DATEADD(day, -20, GETDATE()));

-- Insert Shop data
INSERT INTO Shop (shopName, description, location, users_id, created_at) VALUES
('Student Supplies', 'Stationery and educational supplies for students', 'Cairo University Campus, Giza', 7, DATEADD(day, -30, GETDATE())),
('Campus Cafe', 'Food and beverages for students and faculty', 'Engineering Faculty, Cairo University', 7, DATEADD(day, -45, GETDATE())),
('Tech Corner', 'Electronics and computer accessories', 'Nasr City, Cairo', 8, DATEADD(day, -60, GETDATE()));

-- Insert Offers
INSERT INTO Offer (title, description, Discount_percentage, start_date, end_date, shopID) VALUES
('Back to School Sale', '20% off on all stationery items', 20, GETDATE(), DATEADD(month, 1, GETDATE()), 1),
('Coffee Happy Hour', 'Buy one get one free on all hot drinks', 50, GETDATE(), DATEADD(week, 2, GETDATE()), 2),
('Tech Week', '15% discount on all accessories', 15, DATEADD(day, 7, GETDATE()), DATEADD(day, 14, GETDATE()), 3);

-- Insert Gift Cards
INSERT INTO GiftCard (balance, start_date, end_date, users_id, shopID) VALUES
(500, GETDATE(), DATEADD(year, 1, GETDATE()), 1, 1),
(250, GETDATE(), DATEADD(month, 6, GETDATE()), 2, 2),
(1000, GETDATE(), DATEADD(year, 1, GETDATE()), 3, 3);

-- Insert Booked Apartments
INSERT INTO Booked_Appart (apartment_id, user_id, NumOfbookedSlots, price, start_date, end_date) VALUES
(1, 1, 1, 2500.00, GETDATE(), DATEADD(month, 6, GETDATE())),
(2, 2, 2, 5000.00, DATEADD(day, 30, GETDATE()), DATEADD(month, 4, DATEADD(day, 30, GETDATE()))),
(3, 3, 3, 7500.00, DATEADD(day, 60, GETDATE()), DATEADD(month, 10, DATEADD(day, 60, GETDATE())));

-- Insert Favorite Apartments
INSERT INTO Fav_Apartment (apartment_id, user_id, date_added) VALUES
(2, 1, GETDATE()),
(3, 1, DATEADD(day, -2, GETDATE())),
(4, 2, DATEADD(day, -5, GETDATE())),
(5, 3, DATEADD(day, -1, GETDATE()));

-- Insert Ratings
INSERT INTO Rate (rate, sum_of_customers, apartment_id, comment, users_id) VALUES
(4.5, 10, 1, 'Great apartment, clean and comfortable', 1),
(3.8, 5, 2, 'Good location but noisy neighborhood', 2),
(5.0, 8, 3, 'Excellent facilities and view', 3),
(4.0, 3, 4, 'Decent for the price', 1);

-- Insert Complaints
INSERT INTO Complins (Priority, ProblemType, Description, users_id, status) VALUES
(1, 'Plumbing', 'Water leak in bathroom', 1, 'Open'),
(2, 'Electrical', 'Power outage in kitchen', 2, 'In Progress'),
(3, 'Maintenance', 'Broken window in bedroom', 3, 'Resolved');

-- Insert Notifications
INSERT INTO Notifications (priority, admin_id, message, userType) VALUES
(1, 1, 'Important system maintenance scheduled for tomorrow night', 'ALL'),
(2, 1, 'New apartments available near the engineering faculty', 'Studend'),
(3, 2, 'Update your profile information for better recommendations', 'ALL'),
(1, 2, 'Please verify your apartment listings', 'ApartmentOwner');

-- Insert Chat Messages
INSERT INTO Chat (sender_id, receiver_id, message, is_read) VALUES
(1, 9, 'Is the apartment still available?', 0),
(9, 1, 'Yes, it is available. When would you like to view it?', 0),
(2, 10, 'Does the apartment have Internet connection?', 1),
(10, 2, 'Yes, high-speed fiber optic Internet is included in the rent.', 1);

-- Insert Requests
INSERT INTO Requests (sender_id, receiver_id, RequestsType, priority, RequestsStatis, message) VALUES
(1, 4, 'Repair', 2, 'pending', 'Need help fixing a leaking faucet in the bathroom'),
(2, 5, 'Repair', 1, 'Accepted', 'Power outlet not working in the kitchen'),
(3, 6, 'Maintenance', 3, 'pending', 'Need help installing a new shelf');

-- Insert Recommendations
INSERT INTO Recommendations (user_id, shopID, frequency, last_visit) VALUES
(1, 1, 5, DATEADD(day, -2, GETDATE())),
(2, 2, 8, DATEADD(day, -5, GETDATE())),
(3, 3, 3, DATEADD(day, -10, GETDATE())); 