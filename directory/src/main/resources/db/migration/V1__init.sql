create table doctors (
    id         bigserial primary key,
    first_name text not null,
    last_name  text not null,
    specialty  text not null
);

create table medical_services (
    id   bigserial primary key,
    name text not null
);

insert into doctors (first_name, last_name, specialty) values
    ('Анна', 'Иванова', 'терапевт'),
    ('Пётр', 'Смирнов', 'кардиолог'),
    ('Ольга', 'Кузнецова', 'невролог');

insert into medical_services (name) values
    ('Приём'),
    ('ЭКГ'),
    ('УЗИ');
