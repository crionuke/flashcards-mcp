create table if not exists flashcards_deck (
    id                bigint generated always as identity primary key,
    user_id           varchar(255) not null,
    name              varchar(255) not null,
    last_populated_at timestamp with time zone,
    last_reviewed_at  timestamp with time zone,
    created_at        timestamp with time zone not null default now(),
    updated_at        timestamp with time zone not null default now()
);

create table if not exists flashcards_card (
    id               bigint generated always as identity primary key,
    deck_id          bigint not null,
    front            text not null,
    back             text not null,
    state            int not null default 1,
    stability        double precision not null default 0.0,
    difficulty       double precision not null default 0.0,
    last_reviewed_at timestamp with time zone,
    due_date         timestamp with time zone not null default now(),
    step_index       int not null default 0,
    lapses           int not null default 0,
    created_at       timestamp with time zone not null default now(),
    updated_at       timestamp with time zone not null default now(),
    constraint fk_card_deck foreign key (deck_id) references flashcards_deck (id) on delete cascade on update restrict
);

create table if not exists flashcards_analytics_event (
    id         bigint generated always as identity primary key,
    user_id    varchar(255) not null,
    type       varchar(255) not null,
    created_at timestamp with time zone not null default now(),
    constraint uq_analytics_event_user_event unique (user_id, type)
);

create table if not exists flashcards_waitlist (
    id         bigint generated always as identity primary key,
    type       varchar(255) not null,
    email      varchar(255) not null,
    processed  boolean not null default false,
    created_at timestamp with time zone not null default now(),
    constraint uq_waitlist_type_email unique (type, email)
);
