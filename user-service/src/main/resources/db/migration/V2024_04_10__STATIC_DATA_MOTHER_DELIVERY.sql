insert into meta(name, display_order, type, category) values('Assisted (vacuum)', 1, 'LabourDelivery', 'delivery_type');
insert into meta(name, display_order, type, category) values('Midwife', 1, 'LabourDelivery', 'delivery_by');
insert into meta(name, display_order, type, category) values('PHU', 1, 'LabourDelivery', 'delivery_at');
insert into meta(name, display_order, type, category) values('Mother survived delivery', 1, 'LabourDelivery', 'delivery_status');

insert into meta(name, display_order, type, category) values('Good', 1, 'LabourDelivery', 'condition_of_mother');
insert into meta(name, display_order, type, category) values('Fair', 2, 'LabourDelivery', 'condition_of_mother');
insert into meta(name, display_order, type, category) values('Poor', 3, 'LabourDelivery', 'condition_of_mother');
insert into meta(name, display_order, type, category) values('Very Poor', 4, 'LabourDelivery', 'condition_of_mother');

insert into meta(name, display_order, type, category) values('Placenta & membranes complete', 1, 'LabourDelivery', 'risk_factors');
insert into meta(name, display_order, type, category) values('Difficult expulsive of placenta', 2, 'LabourDelivery', 'risk_factors');
insert into meta(name, display_order, type, category) values('Excessive IPH (>=15mls)', 3, 'LabourDelivery', 'risk_factors');
insert into meta(name, display_order, type, category) values('Post-partum hemorrhage (bleeding>=500mls)', 4, 'LabourDelivery', 'risk_factors');

insert into meta(name, display_order, type, category) values('Lactation established', 1, 'LabourDelivery', 'mother_delivery_status');
insert into meta(name, display_order, type, category) values('Mother eating normally', 2, 'LabourDelivery', 'mother_delivery_status');
insert into meta(name, display_order, type, category) values('Educated about FP', 3, 'LabourDelivery', 'mother_delivery_status');

insert into meta(name, display_order, type, category) values('Live birth', 1, 'LabourDelivery', 'neonate_outcome');
insert into meta(name, display_order, type, category) values('Macerated still birth', 2, 'LabourDelivery', 'neonate_outcome');
insert into meta(name, display_order, type, category) values('Fresh still birth', 3, 'LabourDelivery', 'neonate_outcome');

INSERT INTO public.symptom ("name","type",display_order,category) VALUES
	 ('None','Mother',1,'LabourDelivery'),
	 ('Anemia','Mother',2,'LabourDelivery'),
	 ('Eclampsia','Mother',3,'LabourDelivery'),
	 ('Other','Mother',4,'LabourDelivery');

INSERT INTO public.symptom ("name","type",display_order,category) VALUES
	 ('Delayed crying','Neonate',1,'LabourDelivery'),
	 ('Difficulty breathing','Neonate',2,'LabourDelivery'),
	 ('Breast-fed within 1 hour','Neonate',3,'LabourDelivery'),
	 ('HIV Exposed','Neonate',4,'LabourDelivery'),
	 ('Still alive after 24 hours','Neonate',5,'LabourDelivery'),
	 ('If HIV exposed, nevirapine syrup administered','Neonate',6,'LabourDelivery'),
	 ('Rescussitated (only shown if delayed and/or difficult breathing present)','Neonate',7,'LabourDelivery'),
	 ('Kangaroo mother care initiated','Neonate',8,'LabourDelivery');