insert into users (
    id,
    first_name, last_name, email, password, role,
    created_at, approved, enabled
) values
(
    '3277e8f2-79e8-4ce6-b1a3-22cc15d976fc',
    'fn', 'ln', 'unconfirmed@example.com', '1', 'SELLER',
    CURRENT_TIMESTAMP, false, false
);
