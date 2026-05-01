update users
set role = 'DOCTOR',
    enabled = b'1',
    updated_at = current_timestamp(6)
where national_id = '12345678911';

insert into doctors (
    account_id,
    hospital_id,
    department_id,
    specialty,
    license_number,
    daily_capacity,
    appointment_duration_minutes,
    biography
)
select u.id,
       d.hospital_id,
       d.id,
       'General Medicine',
       concat('AUTO-', u.national_id),
       20,
       15,
       'Doctor profile created automatically for role conversion.'
from users u
join departments d on d.id = (
    select first_department.id
    from departments first_department
    order by first_department.id
    limit 1
)
left join doctors existing_doctor on existing_doctor.account_id = u.id
where u.national_id = '12345678911'
  and existing_doctor.id is null;

insert into doctor_working_schedules (doctor_id, day_of_week, start_time, end_time, active)
select d.id, 'MONDAY', '09:00:00', '13:00:00', b'1'
from doctors d
join users u on u.id = d.account_id
where u.national_id = '12345678911'
  and not exists (
      select 1
      from doctor_working_schedules s
      where s.doctor_id = d.id and s.day_of_week = 'MONDAY'
  );

insert into doctor_working_schedules (doctor_id, day_of_week, start_time, end_time, active)
select d.id, 'TUESDAY', '09:00:00', '13:00:00', b'1'
from doctors d
join users u on u.id = d.account_id
where u.national_id = '12345678911'
  and not exists (
      select 1
      from doctor_working_schedules s
      where s.doctor_id = d.id and s.day_of_week = 'TUESDAY'
  );

insert into doctor_working_schedules (doctor_id, day_of_week, start_time, end_time, active)
select d.id, 'WEDNESDAY', '09:00:00', '13:00:00', b'1'
from doctors d
join users u on u.id = d.account_id
where u.national_id = '12345678911'
  and not exists (
      select 1
      from doctor_working_schedules s
      where s.doctor_id = d.id and s.day_of_week = 'WEDNESDAY'
  );

insert into doctor_working_schedules (doctor_id, day_of_week, start_time, end_time, active)
select d.id, 'THURSDAY', '09:00:00', '13:00:00', b'1'
from doctors d
join users u on u.id = d.account_id
where u.national_id = '12345678911'
  and not exists (
      select 1
      from doctor_working_schedules s
      where s.doctor_id = d.id and s.day_of_week = 'THURSDAY'
  );

insert into doctor_working_schedules (doctor_id, day_of_week, start_time, end_time, active)
select d.id, 'FRIDAY', '09:00:00', '13:00:00', b'1'
from doctors d
join users u on u.id = d.account_id
where u.national_id = '12345678911'
  and not exists (
      select 1
      from doctor_working_schedules s
      where s.doctor_id = d.id and s.day_of_week = 'FRIDAY'
  );