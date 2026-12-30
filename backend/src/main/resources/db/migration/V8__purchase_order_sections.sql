-- Purchase orders are now one per vendor per day, read by AI and confirmed as plain text.
-- Earlier one-photo-per-day orders are dropped. Their photos stay on disk.
delete from extraction_jobs
where image_id in (select id from images where purchase_order_id is not null);

delete from images
where purchase_order_id is not null;

delete from vendor_messages;
delete from match_findings;
delete from matches;
delete from po_lines;
delete from purchase_orders;

alter table purchase_orders
	drop constraint if exists purchase_orders_business_date_key;

drop index if exists purchase_orders_business_date_key;

alter table purchase_orders
	add column if not exists status varchar(32) not null default 'UPLOADED',
	add column vendor_id bigint not null references vendors (id),
	add column section_id bigint not null references form_sections (id),
	add column ai_text text,
	add column order_text text,
	add column read_error varchar(200),
	add constraint purchase_orders_date_vendor_key unique (business_date, vendor_id);

-- Sections are managed by the owner. A vendor belongs to one section.
alter table form_sections
	alter column code drop not null;

delete from vendor_sections;

alter table vendors
	add column section_id bigint references form_sections (id);

-- The purchase order cutoff is midnight. The old cutoff time is no longer used.
update app_settings set po_cutoff = null;
