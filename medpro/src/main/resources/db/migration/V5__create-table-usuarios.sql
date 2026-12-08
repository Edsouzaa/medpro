create table usuarios(

    id bigserial not null,
    login varchar(100) not null unique,
    senha varchar(255) not null,

    primary key(id)
);

-- usuario de teste: admin@medpro.com / 123456
insert into usuarios(login, senha) values('admin@medpro.com', '$2a$10$fT0saobZdv9RPUh.hXnJIu5uwxpQucZBcKctc7BZ92GKVnqLmvMoe');
