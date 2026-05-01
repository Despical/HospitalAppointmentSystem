update users
set role = 'ADMIN',
    enabled = b'1',
    updated_at = current_timestamp(6)
where national_id = '11111111111';