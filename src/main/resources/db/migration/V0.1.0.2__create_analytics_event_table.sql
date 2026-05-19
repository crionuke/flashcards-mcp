create table if not exists flashcards_analytics_event (
    id         bigint generated always as identity primary key,
    created_at timestamp with time zone not null default now(),
    user_id    varchar(255) not null,
    type       varchar(255) not null,
    constraint uq_analytics_event_user_event unique (user_id, type)
);
