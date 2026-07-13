create table if not exists image_submission
(
    id uuid
    constraint image_submission_pk primary key,
    namefolder varchar not null,
    email varchar not null,
    created_at timestamp not null default now()
    );