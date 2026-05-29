-- core schema — tables + views used by Spice downstream reporting.
--
-- Statements are ordered so the file loads cleanly in a single psql pass:
-- every CREATE TABLE / CREATE VIEW / ALTER TABLE references only objects
-- that have already been created above it.

CREATE SCHEMA IF NOT EXISTS core;

-- ─── tables ─────────────────────────────────────────────────────────────────

-- core.users (self-referential FKs — table created first, rest of core
-- schema hangs off it).

CREATE TABLE core.users (
	id int4 NOT NULL,
	chcp varchar(255) NULL,
	created_date timestamp NULL,
	email varchar(255) NOT NULL,
	enabled bool NULL,
	first_name varchar(255) NULL,
	gender varchar(255) NULL,
	idetifier varchar(255) NULL,
	last_name varchar(255) NULL,
	mobile varchar(255) NULL,
	"password" varchar(255) NOT NULL,
	person_uuid varchar(255) NULL,
	provider bool DEFAULT false NULL,
	modified_date timestamp NULL,
	username varchar(255) NOT NULL,
	"uuid" varchar(255) NULL,
	creator int4 NULL,
	parent_user_id int4 NULL,
	enable_sim_print bool NULL,
	ss_no varchar(255) NULL,
	active_status bool NULL,
	app_version varchar(255) NULL,
	is_resync varchar DEFAULT ''::character varying NULL,
	on_maternity_leave bool NULL,
	program_type varchar NULL,
	is_stock_enable bool DEFAULT false NULL,
	CONSTRAINT uk_r43af9ap4edm43mmtq01oddj6 UNIQUE (username),
	CONSTRAINT users_pkey PRIMARY KEY (id),
	-- Self-FKs are DEFERRABLE so a batch INSERT can load rows in any order:
	-- forward references and cycles resolve at COMMIT time, not per-row.
	CONSTRAINT fk_8yylg530ncoeoqof76not1km3 FOREIGN KEY (parent_user_id) REFERENCES core.users(id) DEFERRABLE INITIALLY DEFERRED,
	CONSTRAINT fk_ryd9oryrl6ax5slvr3qihderk FOREIGN KEY (creator) REFERENCES core.users(id) DEFERRABLE INITIALLY DEFERRED
);

-- core.location_tag (depends on core.users).

CREATE TABLE core.location_tag (
	id int4 NOT NULL,
	created_date timestamp NULL,
	description varchar(255) NULL,
	"name" varchar(255) NOT NULL,
	modified_date timestamp NULL,
	"uuid" varchar(255) NULL,
	creator int4 NULL,
	CONSTRAINT location_tag_pkey PRIMARY KEY (id)
);

ALTER TABLE core.location_tag ADD CONSTRAINT fk_2jhm9guodstx2qwit58fdu9ks FOREIGN KEY (creator) REFERENCES core.users(id);

-- core.location (depends on core.users, core.location_tag, and itself).

CREATE TABLE core."location" (
	id int4 NOT NULL,
	code varchar(255) NULL,
	created_date timestamp NULL,
	description varchar(255) NULL,
	is_login_location bool DEFAULT false NOT NULL,
	"name" varchar(255) NOT NULL,
	modified_date timestamp NULL,
	"uuid" varchar(255) NULL,
	is_visit_location bool DEFAULT false NOT NULL,
	creator int4 NULL,
	location_tag_id int4 NULL,
	parent_location_id int4 NULL,
	CONSTRAINT location_pkey PRIMARY KEY (id)
);
CREATE INDEX location_par_loc_id_idx ON core.location USING btree (parent_location_id);

ALTER TABLE core."location" ADD CONSTRAINT fk_2a9i357uje6hun7d04d75okgu FOREIGN KEY (parent_location_id) REFERENCES core."location"(id);
ALTER TABLE core."location" ADD CONSTRAINT fk_ap67ucxhf74ekwmeaj5nr6sgi FOREIGN KEY (creator) REFERENCES core.users(id);
ALTER TABLE core."location" ADD CONSTRAINT fk_mxcvuw8ekifhac15vpsevvi6y FOREIGN KEY (location_tag_id) REFERENCES core.location_tag(id);

-- core.branch

CREATE TABLE core.branch (
	id int4 NOT NULL,
	code varchar(255) NOT NULL,
	created_date timestamp NULL,
	"name" varchar(255) NOT NULL,
	modified_date timestamp NULL,
	division int4 DEFAULT 0 NULL,
	district int4 DEFAULT 0 NULL,
	upazila int4 DEFAULT 0 NULL,
	pa_position int4 DEFAULT 0 NULL,
	pk_position int4 DEFAULT 0 NULL,
	sk_position int4 DEFAULT 0 NULL,
	ss_position int4 DEFAULT 0 NULL,
	branch_id int4 NULL,
	"timestamp" int8 NULL,
	"type" varchar(255) NULL,
	creator int4 NULL,
	updated_by int4 NULL,
	account_code varchar(255) NULL,
	CONSTRAINT branch_pkey PRIMARY KEY (id)
);

-- core.user_branch

CREATE TABLE core.user_branch (
	user_id int4 NOT NULL,
	branch_id int4 NOT NULL,
	CONSTRAINT user_branch_pkey PRIMARY KEY (user_id, branch_id)
);

-- core.user_role

CREATE TABLE core.user_role (
	user_id int4 NOT NULL,
	role_id int4 NOT NULL,
	CONSTRAINT user_role_pkey PRIMARY KEY (user_id, role_id)
);

-- core.user_location

CREATE TABLE core.user_location (
	id bigserial NOT NULL,
	username varchar NULL,
	division varchar NULL,
	district varchar NULL,
	user_id int4 NULL,
	branch numeric NULL,
	CONSTRAINT user_location_pkey PRIMARY KEY (id)
);

-- ─── views ──────────────────────────────────────────────────────────────────
-- Ordered bottom-up through the geography hierarchy:
-- vw_country → vw_division → vw_district → vw_cc_upazila.

-- core.vw_country — tag.description = '0'.

CREATE OR REPLACE VIEW core.vw_country
AS SELECT l.id,
    l.code,
    l.name AS country,
    l.parent_location_id
   FROM core.location l,
    core.location_tag lt
  WHERE l.location_tag_id = lt.id AND lt.description::text = '0'::text;

-- core.vw_division — tag.description = '1'.

CREATE OR REPLACE VIEW core.vw_division
AS WITH t AS (
         SELECT l.id,
            l.code AS division_code,
            l.name AS division,
            l.parent_location_id AS country_id
           FROM core.location l,
            core.location_tag lt
          WHERE l.location_tag_id = lt.id AND lt.description::text = '1'::text
        )
 SELECT t.id,
    t.division_code,
    t.division,
    t.country_id,
    vc.code AS country_code,
    vc.country
   FROM t,
    core.vw_country vc
  WHERE t.country_id = vc.id;

-- core.vw_district — tag.description = '2'.

CREATE OR REPLACE VIEW core.vw_district
AS WITH t AS (
         SELECT l.id,
            l.code AS district_code,
            l.name AS district,
            l.parent_location_id AS division_id
           FROM core.location l,
            core.location_tag lt
          WHERE l.location_tag_id = lt.id AND lt.description::text = '2'::text
        )
 SELECT t.id,
    t.district_code,
    t.district,
    t.division_id,
    vd.division_code,
    vd.division,
    vd.country_id,
    vd.country_code,
    vd.country
   FROM t,
    core.vw_division vd
  WHERE t.division_id = vd.id;

-- core.vw_cc_upazila — tag.description = '3'.

CREATE OR REPLACE VIEW core.vw_cc_upazila
AS WITH t AS (
         SELECT l.id,
            l.code AS cc_upazila_code,
            l.name AS cc_upazila,
            l.parent_location_id AS district_id
           FROM core.location l,
            core.location_tag lt
          WHERE l.location_tag_id = lt.id AND lt.description::text = '3'::text
        )
 SELECT t.id,
    t.cc_upazila_code,
    t.cc_upazila,
    t.district_id,
    vd.district_code,
    vd.district,
    vd.division_id,
    vd.division_code,
    vd.division,
    vd.country_id,
    vd.country_code,
    vd.country
   FROM t,
    core.vw_district vd
  WHERE t.district_id = vd.id;

-- core.vw_user_branch

CREATE VIEW core.vw_user_branch
AS SELECT 
    b.id,
    b.code,
    b.created_date,
    b.name AS branch_name,
    b.modified_date,
    ub.user_id,
    u.username
FROM core.branch b
JOIN core.user_branch ub ON b.code = ub.branch_id::varchar
JOIN core.users u ON ub.user_id = u.id;
