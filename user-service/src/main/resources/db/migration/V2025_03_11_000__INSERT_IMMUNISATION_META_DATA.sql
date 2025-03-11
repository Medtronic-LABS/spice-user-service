--V2025_03_11_000__INSERT_IMMUNISATION_META_DATA.sql

Truncate Table public.immunisation_meta;

INSERT INTO public.immunisation_meta
("name", display_order, "type", value, dose_closure_weeks, created_by, updated_by)

--At Birth
VALUES('BCG', 1, 'WEEK', 0, 15, 1, 1),
('Polio-(OPV 0)', 2, 'WEEK', 0, 15, 1, 1),
('HepB-BD', 3, 'WEEK', 0, 15, 1, 1),

--6th Week
('Polio-(OPV 1)', 1, 'WEEK', 6, 15, 1, 1),
('Penta-1', 2, 'WEEK', 6, 15, 1, 1),
('PCV-1', 3, 'WEEK', 6, 15, 1, 1),
('Rotavirus-1', 4, 'WEEK', 6, 15, 1, 1),

--10th Week
('Polio-(OPV 2)', 1, 'WEEK', 10, 15, 1, 1),
('Penta-2', 2, 'WEEK', 10, 15, 1, 1),
('PCV-2', 3, 'WEEK', 10, 15, 1, 1),
('Rotavirus-2', 4, 'WEEK', 10, 15, 1, 1),
('IPTi-1', 5, 'WEEK', 10, 15, 1, 1),

--14th Week
('Polio-(OPV 3)', 1, 'WEEK', 14, 15, 1, 1),
('IPV-1', 2, 'WEEK', 14, 15, 1, 1),
('Penta-3', 3, 'WEEK', 14, 15, 1, 1),
('PCV-3', 4, 'WEEK', 14, 15, 1, 1),
('IPTi-2', 5, 'WEEK', 14, 15, 1, 1),

--6th Month
('Vitamin A', 1, 'MONTH', 6, 15, 1, 1),
('Malaria-1', 2, 'MONTH', 6, 15, 1, 1),

--7th Month
('Malaria-2', 1, 'MONTH', 7, 15, 1, 1),

--9th Month
('Malaria-3', 1, 'MONTH', 9, 15, 1, 1),
('MR-1', 2, 'MONTH', 9, 15, 1, 1),
('Yellow Fever', 3, 'MONTH', 9, 15, 1, 1),
('IPTi-3', 4, 'MONTH', 9, 15, 1, 1),
('IPV-2', 5, 'MONTH', 9, 15, 1, 1),

--12th Month
('Vitamin A', 1, 'MONTH', 12, 15, 1, 1),
('De-worming', 2, 'MONTH', 12, 15, 1, 1),

--18th Month
('Malaria-4', 1, 'MONTH', 18, 15, 1, 1),
('MR-2', 2, 'MONTH', 18, 15, 1, 1);