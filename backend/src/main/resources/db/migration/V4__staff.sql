create table staff (
	id bigserial primary key,
	name varchar(160) not null,
	designation varchar(120) not null,
	phone varchar(32) not null,
	weekly_off varchar(16) not null,
	daily_hours numeric(4, 1) not null,
	salary numeric(14, 2) not null,
	joined_on date not null,
	stays_on_premises boolean not null,
	aadhaar_submitted boolean not null,
	left_on date,
	created_at timestamptz not null default now()
);

create table attendance (
	id bigserial primary key,
	staff_id bigint not null references staff (id) on delete cascade,
	business_date date not null,
	status varchar(16) not null,
	overtime_hours numeric(4, 1),
	recorded_by bigint references users (id),
	updated_at timestamptz not null default now(),
	unique (staff_id, business_date)
);

alter table operating_days
	add column attendance_reopened_until timestamp,
	add column attendance_reopened_by bigint references users (id);
