USE `mydb`;

INSERT INTO `airport` (`airport_code`, `name`, `city`, `country`, `timezone`) VALUES
('RUH', 'King Khalid International Airport', 'Riyadh', 'Saudi Arabia', 'Asia/Riyadh'),
('JED', 'King Abdulaziz International Airport', 'Jeddah', 'Saudi Arabia', 'Asia/Riyadh'),
('DMM', 'King Fahd International Airport', 'Dammam', 'Saudi Arabia', 'Asia/Riyadh'),
('DXB', 'Dubai International Airport', 'Dubai', 'UAE', 'Asia/Dubai'),
('LHR', 'London Heathrow Airport', 'London', 'United Kingdom', 'Europe/London');

INSERT INTO `terminal` (`terminal_id`, `airport_code`, `terminal_name`) VALUES
(1, 'RUH', 'Terminal 1 (International)'),
(2, 'RUH', 'Terminal 5 (Domestic)'),
(3, 'JED', 'Terminal 1'),
(4, 'DMM', 'Main Terminal'),
(5, 'DXB', 'Terminal 3'),
(6, 'LHR', 'Terminal 4');

INSERT INTO `gate` (`gate_id`, `terminal_id`, `gate_number`, `gate_status`) VALUES
(1, 1, 'A1', 'Available'),
(2, 1, 'A2', 'Occupied'),
(3, 2, 'B1', 'Available'),
(4, 2, 'B2', 'Maintenance'),
(5, 3, 'C1', 'Available'),
(6, 4, 'D1', 'Occupied'),
(7, 5, 'E1', 'Available');

INSERT INTO `airline` (`airline_code`, `airline_name`, `country_origin`) VALUES
('SV', 'Saudia', 'Saudi Arabia'),
('XY', 'Flynas', 'Saudi Arabia'),
('F3', 'Flyadeal', 'Saudi Arabia'),
('EK', 'Emirates', 'UAE'),
('BA', 'British Airways', 'United Kingdom');

INSERT INTO `aircraft` (`tail_number`, `airline_code`, `model`, `total_capacity`, `manufacture_year`) VALUES
('HZ-AK35', 'SV', 'Boeing 777-300ER', 305, 2019),
('HZ-AR24', 'SV', 'Boeing 787-9 Dreamliner', 298, 2021),
('HZ-NS42', 'XY', 'Airbus A320neo', 174, 2022),
('HZ-FAB',  'F3', 'Airbus A320neo', 186, 2023),
('A6-EEU',  'EK', 'Airbus A380-800', 517, 2018);

INSERT INTO `flight` (`flight_number`, `airline_code`, `departure_airport`, `arrival_airport`, `assigned_gate_id`, `aircraft_tail_number`, `scheduled_departure`, `scheduled_arrival`, `flight_status`) VALUES
('SV1020', 'SV', 'RUH', 'JED', 3, 'HZ-AR24', '2026-12-10 08:00:00', '2026-12-10 09:50:00', 'Scheduled'),
('SV119',  'SV', 'RUH', 'LHR', 1, 'HZ-AK35', '2026-12-10 13:30:00', '2026-12-10 20:15:00', 'Boarding'),
('XY205',  'XY', 'RUH', 'DXB', 2, 'HZ-NS42', '2026-12-10 15:00:00', '2026-12-10 17:45:00', 'Scheduled'),
('F3108',  'F3', 'JED', 'DMM', 5, 'HZ-FAB',  '2026-12-10 18:15:00', '2026-12-10 20:25:00', 'Delayed'),
('EK816',  'EK', 'RUH', 'DXB', 1, 'A6-EEU',  '2026-12-11 09:30:00', '2026-12-11 12:15:00', 'Scheduled');

INSERT INTO `passenger` (`passenger_id`, `first_name`, `last_name`, `passport_number`, `email`, `phone_number`) VALUES
(1, 'Abdulrahman', 'Alamer',    'P10023451', 'abdulrahman@example.com', '+966501112233'),
(2, 'Abdulelah',   'Alhusaini', 'P10023452', 'abdulelah@example.com',   '+966502223344'),
(3, 'Mansour',     'Alrifdan',  'P10023453', 'mansour@example.com',     '+966503334455'),
(4, 'Sara',        'Alotaibi',  'P10023454', 'sara@example.com',        '+966504445566'),
(5, 'Omar',        'Alqahtani', 'P10023455', 'omar@example.com',        '+966505556677');

INSERT INTO `booking` (`booking_reference`, `booking_date`, `total_amount`, `booking_status`) VALUES
('BK1001', '2026-12-01 10:15:00',  900.00, 'Confirmed'),
('BK1002', '2026-12-02 14:30:00', 3200.00, 'Confirmed'),
('BK1003', '2026-12-03 09:45:00',  650.00, 'Confirmed'),
('BK1004', '2026-12-04 18:20:00',  480.00, 'Pending'),
('BK1005', '2026-12-05 11:00:00', 1850.00, 'Cancelled');

INSERT INTO `paymentreceipt` (`receipt_id`, `booking_reference`, `transaction_code`, `payment_method`, `payment_date`, `amount_paid`) VALUES
(1, 'BK1001', 'TXN-2026-9001', 'Mada',        '2026-12-01 10:16:00',  900.00),
(2, 'BK1002', 'TXN-2026-9002', 'Apple Pay',   '2026-12-02 14:31:00', 3200.00),
(3, 'BK1003', 'TXN-2026-9003', 'Credit Card', '2026-12-03 09:47:00',  650.00);

INSERT INTO `ticket` (`ticket_id`, `booking_reference`, `passenger_id`, `flight_number`, `seat_number`, `cabin_class`, `fare_price`) VALUES
(1, 'BK1001', 1, 'SV1020', '12A', 'Economy',   450.00),
(2, 'BK1001', 2, 'SV1020', '12B', 'Economy',   450.00),
(3, 'BK1002', 3, 'SV119',  '2A',  'Business', 3200.00),
(4, 'BK1003', 4, 'XY205',  '15C', 'Economy',   650.00),
(5, 'BK1004', 5, 'F3108',  '8F',  'Economy',   480.00);

INSERT INTO `boardingpass` (`boarding_pass_id`, `ticket_id`, `boarding_gate_id`, `boarding_time`, `sequence_number`, `barcode_data`) VALUES
(1, 1, 3, '2026-12-10 07:15:00', 101, 'BP-SV1020-12A-001'),
(2, 2, 3, '2026-12-10 07:15:00', 102, 'BP-SV1020-12B-002'),
(3, 3, 1, '2026-12-10 12:45:00', 103, 'BP-SV119-2A-003'),
(4, 4, 2, '2026-12-10 14:15:00', 104, 'BP-XY205-15C-004');