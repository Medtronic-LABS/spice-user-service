--V2025_03_11_000__INSERT_IMMUNISATION_META_DATA.sql

Truncate Table public.immunisation_meta;

ALTER TABLE public.immunisation_meta ADD category varchar(255) NULL;
ALTER TABLE public.immunisation_meta ADD vaccine_order int4 NULL;

INSERT INTO public.immunisation_meta
("name", display_order, "type", value, dose_closure_weeks, created_by, updated_by, category, vaccine_order)

--At Birth
VALUES('BCG', 1, 'WEEK', 0, 15, 1, 1, 'bcg', 1),
('Polio-(OPV 0)', 2, 'WEEK', 0, 15, 1, 1, 'polio', 1),
('HepB-BD', 3, 'WEEK', 0, 15, 1, 1, 'hepb', 1),

--6th Week
('Polio-(OPV 1)', 1, 'WEEK', 6, 15, 1, 1, 'polio', 2),
('Penta-1', 2, 'WEEK', 6, 15, 1, 1, 'penta', 1),
('PCV-1', 3, 'WEEK', 6, 15, 1, 1, 'pcv', 1),
('Rotavirus-1', 4, 'WEEK', 6, 15, 1, 1, 'rotaVirus', 1),

--10th Week
('Polio-(OPV 2)', 1, 'WEEK', 10, 15, 1, 1, 'polio', 3),
('Penta-2', 2, 'WEEK', 10, 15, 1, 1, 'penta', 2),
('PCV-2', 3, 'WEEK', 10, 15, 1, 1, 'pcv', 2),
('Rotavirus-2', 4, 'WEEK', 10, 15, 1, 1, 'rotaVirus', 2),
('IPTi-1', 5, 'WEEK', 10, 15, 1, 1, 'ipti', 1),

--14th Week
('Polio-(OPV 3)', 1, 'WEEK', 14, 15, 1, 1, 'polio', 4),
('IPV-1', 2, 'WEEK', 14, 15, 1, 1, 'ipv', 1),
('Penta-3', 3, 'WEEK', 14, 15, 1, 1, 'penta', 3),
('PCV-3', 4, 'WEEK', 14, 15, 1, 1, 'pcv', 3),
('IPTi-2', 5, 'WEEK', 14, 15, 1, 1, 'ipti', 2),

--6th Month
('Vitamin A', 1, 'MONTH', 6, 15, 1, 1, 'vitamin', 1),
('Malaria-1', 2, 'MONTH', 6, 15, 1, 1, 'malaria', 1),

--7th Month
('Malaria-2', 1, 'MONTH', 7, 15, 1, 1, 'malaria', 2),

--9th Month
('Malaria-3', 1, 'MONTH', 9, 15, 1, 1, 'malaria', 3),
('MR-1', 2, 'MONTH', 9, 15, 1, 1, 'mr', 1),
('Yellow Fever', 3, 'MONTH', 9, 15, 1, 1, 'yellowFever', 1),
('IPTi-3', 4, 'MONTH', 9, 15, 1, 1, 'ipti', 3),
('IPV-2', 5, 'MONTH', 9, 15, 1, 1, 'ipv', 2),

--12th Month
('Vitamin A', 1, 'MONTH', 12, 15, 1, 1, 'vitamin', 2),
('De-worming', 2, 'MONTH', 12, 15, 1, 1, 'deWorming', 1),

--18th Month
('Malaria-4', 1, 'MONTH', 18, 15, 1, 1, 'malaria', 4),
('MR-2', 2, 'MONTH', 18, 15, 1, 1, 'mr', 2);