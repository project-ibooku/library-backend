-- 엔티티(org.duckdns.ibooku.entity)를 기준으로 만든 스키마. 로컬 DB를 처음 만들 때만 실행된다.
create table book (
    checkout integer not null,
    code integer not null,
    count integer not null,
    id integer not null auto_increment,
    library_id integer not null,
    publish_year integer not null,
    created_at datetime(6),
    updated_at datetime(6),
    isbn varchar(50),
    subject_no varchar(50),
    author varchar(200),
    publisher varchar(200),
    content varchar(500),
    image varchar(500),
    name varchar(500),
    primary key (id)
) engine=InnoDB;

create table email (
    id integer not null auto_increment,
    created_at datetime(6),
    updated_at datetime(6),
    code varchar(50),
    email varchar(200),
    primary key (id)
) engine=InnoDB;

create table library (
    id integer not null auto_increment,
    lat float(53),
    lon float(53),
    lib_code varchar(50),
    name varchar(50),
    address varchar(200),
    telephone varchar(200),
    content varchar(500),
    website varchar(500),
    primary key (id)
) engine=InnoDB;

create table review (
    id integer not null auto_increment,
    lat float(53),
    lon float(53),
    point float(53) not null,
    spoiler bit not null,
    user_id integer not null,
    created_at datetime(6),
    updated_at datetime(6),
    isbn varchar(50),
    content varchar(2048),
    primary key (id)
) engine=InnoDB;

create table user (
    gender varchar(2),
    id integer not null auto_increment,
    created_at datetime(6),
    updated_at datetime(6),
    birth varchar(10),
    email varchar(200),
    nickname varchar(200),
    password varchar(200),
    primary key (id)
) engine=InnoDB;

alter table book 
   add constraint FKaojxagnfmppd09k35kye5eph5 
   foreign key (library_id) 
   references library (id);

alter table review 
   add constraint FKiyf57dy48lyiftdrf7y87rnxi 
   foreign key (user_id) 
   references user (id);
