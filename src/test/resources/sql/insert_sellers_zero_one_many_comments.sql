insert into users ( id, first_name, last_name, email, password,
    role, created_at, approved, enabled ) values
('1c67a8f3-798a-4b0b-ade9-38f58ff933dd', 'first', 'zero', 'mail1@mail.com', '1',
'SELLER', CURRENT_TIMESTAMP, true, true),
('1a6fbbd1-9e43-4336-b45b-28ae30d9105f', 'second', 'one', 'mail2@mail.com', '2',
'SELLER', CURRENT_TIMESTAMP, true, true),
('253ab38d-4148-488f-ac01-bd28c22529bb', 'unapproved', 'one', 'mail3@mail.com', '3',
'SELLER', CURRENT_TIMESTAMP, false, true),
('deaff113-20bf-4d4d-ba57-a743f232181e', 'third', 'many', 'mail4@mail.com', '4',
'SELLER', CURRENT_TIMESTAMP, true, true),
('de222bf3-8d12-4d44-8600-f5bc5a18a084', 'unconfirmed', 'zero', 'mail5@mail.com', '3',
'SELLER', CURRENT_TIMESTAMP, false, false);
insert into comment (id, seller_id, message, rating, author_id, created_at, updated_at, approved)
values (
'6535d083-6b83-4fe6-bdda-e9fd8eab5049', '1a6fbbd1-9e43-4336-b45b-28ae30d9105f', 'for_second', 4,
null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true), (
'0680aceb-65df-4f96-acb2-2557c2142d6e', '253ab38d-4148-488f-ac01-bd28c22529bb', 'for_unapproved', 5,
null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, false), (
'1805e3b0-c7d5-4890-88cf-5e40eec20491', 'deaff113-20bf-4d4d-ba57-a743f232181e', 'for_third', 2,
null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true), (
'a4dc7bea-64d7-4cce-999d-b8e115262089', 'deaff113-20bf-4d4d-ba57-a743f232181e', 'for_third', 4,
null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true), (
'2786597b-498e-45d1-8f74-18e6d6bfdacd', 'deaff113-20bf-4d4d-ba57-a743f232181e', 'for_third', 3,
null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);
