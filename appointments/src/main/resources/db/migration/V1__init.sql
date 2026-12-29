create table appointments (
    id            bigserial primary key,
    doctor_id     bigint not null,
    service_id    bigint not null,
    date          date   not null,
    time          time   not null,
    patient_name  text   not null,
    patient_phone text   not null,
    status        text   not null
);

-- одно время у одного врача может быть занято только одной действующей записью
create unique index appointments_slot on appointments (doctor_id, date, time) where status <> 'CANCELLED';
