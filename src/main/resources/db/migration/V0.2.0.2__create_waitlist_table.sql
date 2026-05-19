CREATE TABLE flashcards_waitlist
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    type       VARCHAR(255)             NOT NULL,
    email      VARCHAR(255)             NOT NULL,
    processed  BOOLEAN                  NOT NULL DEFAULT FALSE,
    UNIQUE (type, email)
);