-- Insert sample apartments with different statuses (show: 0=rejected, 1=pending, 2=approved)
-- Make sure to replace the users_id with actual user IDs from your Users table

-- Pending Apartments (show = 1)
INSERT INTO Apartment (users_id, description, location, price, show, date_of_insert, capacity) 
VALUES 
(1, 'Modern Studio Apartment in Downtown', 'Downtown Cairo', 2500.00, 1, GETDATE(), 4),
(2, 'Spacious 2-Bedroom Apartment with Balcony', 'Maadi', 3500.00, 1, GETDATE(), 4),
(3, 'Luxury 3-Bedroom Apartment with Pool', 'New Cairo', 5000.00, 1, GETDATE(), 4),
(4, 'Cozy 1-Bedroom Apartment near University', 'Giza', 2000.00, 1, GETDATE(), 4),
(5, 'Furnished Studio Apartment in Heliopolis', 'Heliopolis', 2800.00, 1, GETDATE(), 4);

-- Approved Apartments (show = 2)
INSERT INTO Apartment (users_id, description, location, price, show, date_of_insert, capacity) 
VALUES 
(6, 'Student-Friendly Apartment near Campus', 'Nasr City', 2200.00, 2, GETDATE(), 4),
(7, 'Modern Apartment with Security', '6th of October', 3000.00, 2, GETDATE(), 4),
(8, 'Furnished Apartment with Internet', 'Sheikh Zayed', 4000.00, 2, GETDATE(), 4),
(9, 'Quiet Apartment in Residential Area', 'Agouza', 2700.00, 2, GETDATE(), 4),
(10, 'New Apartment with Parking', 'Dokki', 3200.00, 2, GETDATE(), 4);

-- Rejected Apartments (show = 0)
INSERT INTO Apartment (users_id, description, location, price, show, date_of_insert, capacity) 
VALUES 
(11, 'Small Studio Apartment', 'Imbaba', 1500.00, 0, GETDATE(), 4),
(12, 'Old Building Apartment', 'Shubra', 1800.00, 0, GETDATE(), 4),
(13, 'Unfurnished Apartment', 'Ain Shams', 2000.00, 0, GETDATE(), 4),
(14, 'Apartment Needs Renovation', 'El Marg', 1600.00, 0, GETDATE(), 4),
(15, 'Basic Studio Apartment', 'El Matareya', 1700.00, 0, GETDATE(), 4);

-- Update apartment availability
UPDATE Apartment 
SET availability = 1 
WHERE apartment_id IN (1, 2, 3, 4, 5);

-- First, let's check which users exist in the Users table
-- Then we'll insert bookings only for existing users
DECLARE @existing_user_id INT;

-- Get the first existing user ID
SELECT TOP 1 @existing_user_id = user_id FROM Users;

-- Insert sample apartment bookings using existing user IDs
INSERT INTO Booked_Appart (apartment_id, user_id, NumOfbookedSlots, price)
VALUES 
(1, @existing_user_id, 1, 2500.00);  -- Single booking with existing user

-- Update user done status to 0 for the booked user
UPDATE Users 
SET done = 0 
WHERE user_id = @existing_user_id; 