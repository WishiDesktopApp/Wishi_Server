-- 1. USERS (IDs 1, 2, 3)
INSERT INTO USERS (name, password, birth_date) VALUES
    ('Alice', 'hashed_pass_1', '2000-03-15'),
    ('Bob', 'hashed_pass_2', '1999-08-22'),
    ('Charlie', 'hashed_pass_3', '2001-11-05');

-- 2. CATEGORY (IDs 1, 2)
INSERT INTO CATEGORY (name) VALUES
    ('Electronics'),
    ('Books');

-- 3. FRIENDSHIP
INSERT INTO FRIENDSHIP (requester_id, receiver_id, status) VALUES
    (1, 2, 'ACCEPTED'),
    (1, 3, 'PENDING');

-- 4. ITEM (IDs 1, 2, 3)
INSERT INTO ITEM (name, price, description, image_url, category_id) VALUES
    ('Wireless Headphones', 149.99, 'Noise-cancelling over-ear headphones', 'https://example.com/headphones.jpg', 1),
    ('Mechanical Keyboard', 89.50, 'Compact 75% mechanical keyboard', 'https://example.com/keyboard.jpg', 1),
    ('Clean Code', 35.00, 'A Handbook of Agile Software Craftsmanship', 'https://example.com/cleancode.jpg', 2);

-- 5. WISH_LIST (IDs 1, 2)
INSERT INTO WISH_LIST (name, description, user_id) VALUES
    ('Alice Birthday List', 'Things I would love for my birthday', 1),
    ('Bob Tech Wishlist', 'Desk setup upgrades', 2);

-- 6. WISH (IDs 1, 2, 3)
INSERT INTO WISH (status, wish_list_id, item_id) VALUES
    ('OPEN', 1, 1),
    ('FULFILLED', 1, 3),
    ('OPEN', 2, 2);

-- 7. CONTRIBUTION (IDs 1, 2)
INSERT INTO CONTRIBUTION (amount, contributor_id, wish_id) VALUES
    (50.00, 2, 1),
    (35.00, 2, 2);

-- 8. PURCHASE
INSERT INTO PURCHASE (wish_id, video_url) VALUES
    (2, 'https://example.com/unboxing.mp4');

-- 9. NOTIFICATION (IDs 1, 2)
INSERT INTO NOTIFICATION (type, message, video_url, is_read, user_id, wish_id) VALUES
    ('CONTRIBUTION', 'Bob contributed $50.00 to your Wireless Headphones wish!', NULL, 0, 1, 1),
    ('FRIEND_REQUEST', 'Alice sent you a friend request.', NULL, 0, 3, NULL);

-- 10. CHAT_ROOM (IDs 1, 2)
INSERT INTO CHAT_ROOM (room_type, log_file_path, wish_id) VALUES
    ('WISH_GROUP', 'logs/room_1.txt', 1),
    ('DIRECT', 'logs/room_2.txt', NULL);

-- 11. CHAT_PARTICIPANT
INSERT INTO CHAT_PARTICIPANT (room_id, user_id) VALUES
    (1, 2),
    (1, 3),
    (2, 1),
    (2, 2);

-- 12. MESSAGE
INSERT INTO MESSAGE (room_id, message_id, content, sender_id) VALUES
    (1, 1, 'Hey, want to split the headphones for Alice?', 2),
    (1, 2, 'Sure! I am in for $50 too.', 3),
    (2, 1, 'Happy early birthday!', 2);
