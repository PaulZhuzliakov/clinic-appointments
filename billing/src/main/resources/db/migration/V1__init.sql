create table prices (
    service_id bigint primary key,
    price      numeric not null
);

create table payments (
    id             bigserial primary key,
    appointment_id bigint not null unique,
    service_id     bigint not null,
    amount         numeric not null
);

insert into prices (service_id, price) values
    (1, 1500.00),
    (2, 800.00),
    (3, 1200.00);
