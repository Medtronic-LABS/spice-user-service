CREATE TABLE wgs_data (
	id numeric NOT NULL,
	"indicator" varchar NOT NULL,
	sex numeric NOT NULL,
	given numeric NOT NULL,
	l numeric NOT NULL,
	m numeric NOT NULL,
	s numeric NOT NULL,
	CONSTRAINT wgs_data_pk PRIMARY KEY (id)
);