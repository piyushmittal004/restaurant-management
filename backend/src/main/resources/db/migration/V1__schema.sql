create table users (
	id bigserial primary key,
	name varchar(120) not null,
	email varchar(180) not null unique,
	password_hash varchar(120) not null,
	role varchar(32) not null,
	active boolean not null default true,
	created_at timestamptz not null default now()
);

create table vendors (
	id bigserial primary key,
	name varchar(160) not null,
	phone varchar(32),
	destination varchar(16) not null,
	active boolean not null default true
);

create table form_sections (
	id bigserial primary key,
	code varchar(64) not null unique,
	name varchar(120) not null,
	sort_order integer not null
);

create table vendor_sections (
	id bigserial primary key,
	vendor_id bigint not null references vendors (id),
	section_id bigint not null unique references form_sections (id)
);

create table catalog_items (
	id bigserial primary key,
	section_id bigint not null references form_sections (id),
	name varchar(160) not null,
	unit varchar(32) not null,
	sort_order integer not null,
	active boolean not null default true,
	unique (section_id, name)
);

create table item_aliases (
	id bigserial primary key,
	catalog_item_id bigint not null references catalog_items (id),
	alias varchar(160) not null,
	source varchar(32) not null
);

create table item_rates (
	id bigserial primary key,
	catalog_item_id bigint not null references catalog_items (id),
	vendor_id bigint not null references vendors (id),
	rate numeric(14, 2) not null,
	unit varchar(32) not null,
	effective_on date not null,
	set_by bigint not null references users (id),
	created_at timestamptz not null default now(),
	unique (catalog_item_id, vendor_id, effective_on)
);

create table app_settings (
	id integer primary key,
	timezone varchar(64) not null,
	po_cutoff time,
	bill_cutoff time
);

insert into app_settings (id, timezone) values (1, 'Asia/Kolkata');

create table operating_days (
	business_date date primary key,
	po_reopened_until timestamp,
	po_reopened_by bigint references users (id),
	bill_reopened_until timestamp,
	bill_reopened_by bigint references users (id)
);

create table purchase_orders (
	id bigserial primary key,
	business_date date not null unique,
	status varchar(32) not null,
	uploaded_by bigint references users (id),
	confirmed_by bigint references users (id),
	confirmed_at timestamptz,
	created_at timestamptz not null default now()
);

create table bills (
	id bigserial primary key,
	vendor_id bigint not null references vendors (id),
	uploaded_on date not null,
	shape varchar(32) not null,
	bill_number varchar(64),
	bill_date date,
	period_start date,
	period_end date,
	written_total numeric(14, 2),
	confirmed_total numeric(14, 2),
	status varchar(32) not null,
	uploaded_by bigint references users (id),
	confirmed_by bigint references users (id),
	confirmed_at timestamptz,
	created_at timestamptz not null default now()
);

create table images (
	id bigserial primary key,
	purchase_order_id bigint references purchase_orders (id),
	bill_id bigint references bills (id),
	storage_key text not null,
	content_type varchar(128),
	uploaded_by bigint references users (id),
	uploaded_at timestamptz not null default now()
);

create table extraction_jobs (
	id bigserial primary key,
	image_id bigint not null references images (id),
	status varchar(32) not null,
	model varchar(120),
	result_json text,
	error text,
	created_at timestamptz not null default now(),
	finished_at timestamptz
);

create table po_lines (
	id bigserial primary key,
	purchase_order_id bigint not null references purchase_orders (id),
	section_id bigint references form_sections (id),
	catalog_item_id bigint references catalog_items (id),
	printed_name varchar(160),
	quantity numeric(12, 3),
	unit varchar(32),
	extra_quantity numeric(12, 3),
	extra_unit varchar(32),
	disposition varchar(16) not null,
	model_quantity numeric(12, 3),
	model_unit varchar(32),
	raw_text text,
	confidence numeric(5, 4),
	sort_order integer not null
);

create table vendor_messages (
	id bigserial primary key,
	purchase_order_id bigint not null references purchase_orders (id),
	vendor_id bigint not null references vendors (id),
	body text not null,
	copied_at timestamptz,
	whatsapp_opened_at timestamptz,
	unique (purchase_order_id, vendor_id)
);

create table bill_lines (
	id bigserial primary key,
	bill_id bigint not null references bills (id),
	catalog_item_id bigint references catalog_items (id),
	raw_name varchar(160),
	quantity numeric(12, 3),
	unit varchar(32),
	rate numeric(14, 2),
	amount numeric(14, 2),
	line_date date,
	model_quantity numeric(12, 3),
	model_rate numeric(14, 2),
	model_amount numeric(14, 2),
	confidence numeric(5, 4),
	sort_order integer not null
);

create table matches (
	id bigserial primary key,
	bill_id bigint not null unique references bills (id),
	status varchar(32) not null,
	created_at timestamptz not null default now()
);

create table match_findings (
	id bigserial primary key,
	match_id bigint not null references matches (id),
	bill_line_id bigint references bill_lines (id),
	po_line_id bigint references po_lines (id),
	kind varchar(32) not null,
	expected_value varchar(160),
	actual_value varchar(160),
	resolution varchar(32) not null,
	note text,
	resolved_by bigint references users (id),
	resolved_at timestamptz
);

create table audit_events (
	id bigserial primary key,
	actor_id bigint references users (id),
	action varchar(64) not null,
	entity_type varchar(64) not null,
	entity_id varchar(64),
	payload text,
	created_at timestamptz not null default now()
);
