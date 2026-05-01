create table hospitals (
    id bigint not null auto_increment,
    name varchar(120) not null,
    city varchar(80) not null,
    address varchar(255) not null,
    phone_number varchar(30) not null,
    email varchar(150) not null,
    primary key (id)
);

create table users (
    id bigint not null auto_increment,
    national_id varchar(20) not null,
    full_name varchar(120) not null,
    email varchar(150) not null,
    phone_number varchar(30) not null,
    password varchar(120) not null,
    role varchar(20) not null,
    enabled bit not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    constraint uk_users_national_id unique (national_id),
    constraint uk_users_email unique (email)
);

create table departments (
    id bigint not null auto_increment,
    hospital_id bigint not null,
    name varchar(100) not null,
    description varchar(255),
    primary key (id),
    constraint uk_department_hospital_name unique (hospital_id, name),
    constraint fk_department_hospital foreign key (hospital_id) references hospitals (id)
);

create table doctors (
    id bigint not null auto_increment,
    account_id bigint not null,
    hospital_id bigint not null,
    department_id bigint not null,
    specialty varchar(100) not null,
    license_number varchar(50) not null,
    daily_capacity integer not null,
    appointment_duration_minutes integer not null,
    biography varchar(1000),
    primary key (id),
    constraint uk_doctors_license_number unique (license_number),
    constraint uk_doctors_account unique (account_id),
    constraint fk_doctor_account foreign key (account_id) references users (id),
    constraint fk_doctor_hospital foreign key (hospital_id) references hospitals (id),
    constraint fk_doctor_department foreign key (department_id) references departments (id)
);

create table doctor_working_schedules (
    id bigint not null auto_increment,
    doctor_id bigint not null,
    day_of_week varchar(15) not null,
    start_time time not null,
    end_time time not null,
    active bit not null,
    primary key (id),
    constraint uk_doctor_schedule_day unique (doctor_id, day_of_week),
    constraint fk_schedule_doctor foreign key (doctor_id) references doctors (id)
);

create table appointments (
    id bigint not null auto_increment,
    patient_id bigint not null,
    doctor_id bigint not null,
    hospital_id bigint not null,
    department_id bigint not null,
    appointment_date date not null,
    appointment_time time not null,
    status varchar(20) not null,
    notes varchar(500),
    cancellation_reason varchar(255),
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    constraint fk_appointment_patient foreign key (patient_id) references users (id),
    constraint fk_appointment_doctor foreign key (doctor_id) references doctors (id),
    constraint fk_appointment_hospital foreign key (hospital_id) references hospitals (id),
    constraint fk_appointment_department foreign key (department_id) references departments (id)
);

create table notification_logs (
    id bigint not null auto_increment,
    appointment_id bigint not null,
    channel varchar(20) not null,
    type varchar(20) not null,
    recipient varchar(150) not null,
    status varchar(30) not null,
    message varchar(500) not null,
    sent_at datetime(6) not null,
    primary key (id),
    constraint fk_notification_appointment foreign key (appointment_id) references appointments (id)
);

create index idx_departments_hospital on departments (hospital_id);
create index idx_doctors_hospital on doctors (hospital_id);
create index idx_doctors_department on doctors (department_id);
create index idx_appointments_patient on appointments (patient_id);
create index idx_appointments_doctor_date on appointments (doctor_id, appointment_date, appointment_time);
create index idx_appointments_status on appointments (status);
create index idx_notifications_appointment on notification_logs (appointment_id);