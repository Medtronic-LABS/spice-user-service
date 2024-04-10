insert into meta(name, display_order, type, category) value('Assisted (vacuum)', 1, 'LabourDelivery', 'delivery_type');
insert into meta(name, display_order, type, category) value('Midwife', 1, 'LabourDelivery', 'delivery_by');
insert into meta(name, display_order, type, category) value('PHU', 1, 'LabourDelivery', 'delivery_at');
insert into meta(name, display_order, type, category) value('Mother survived delivery', 1, 'LabourDelivery', 'delivery_status');

insert into meta(name, display_order, type, category) value('Good', 1, 'LabourDelivery', 'condition_of_mother');
insert into meta(name, display_order, type, category) value('Fair', 2, 'LabourDelivery', 'condition_of_mother');
insert into meta(name, display_order, type, category) value('Poor', 3, 'LabourDelivery', 'condition_of_mother');
insert into meta(name, display_order, type, category) value('Very Poor', 4, 'LabourDelivery', 'condition_of_mother');

insert into meta(name, display_order, type, category) value('Placenta & membranes complete', 1, 'LabourDelivery', 'risk_factors');
insert into meta(name, display_order, type, category) value('Difficult expulsive of placenta', 2, 'LabourDelivery', 'risk_factors');
insert into meta(name, display_order, type, category) value('Excessive IPH (>=15mls)', 3, 'LabourDelivery', 'risk_factors');
insert into meta(name, display_order, type, category) value('Post-partum hemorrhage (bleeding>=500mls)', 4, 'LabourDelivery', 'risk_factors');

insert into meta(name, display_order, type, category) value('Lactation established', 1, 'LabourDelivery', 'mother_delivery_status');
insert into meta(name, display_order, type, category) value('Mother eating normally', 2, 'LabourDelivery', 'mother_delivery_status');
insert into meta(name, display_order, type, category) value('Educated about FP', 3, 'LabourDelivery', 'mother_delivery_status');

insert into meta(name, display_order, type, category) value('Live birth', 1, 'LabourDelivery', 'neonate_outcome');
insert into meta(name, display_order, type, category) value('Macerated still birth', 2, 'LabourDelivery', 'neonate_outcome');
insert into meta(name, display_order, type, category) value('Fresh still birth', 3, 'LabourDelivery', 'neonate_outcome');

INSERT INTO public.symptom ("name","type",display_order,category,value) VALUES
	 ('None','Mother',1,'LabourDelivery',NULL),
	 ('Anemia','Mother',2,'LabourDelivery',NULL),
	 ('Eclampsia','Mother',3,'LabourDelivery',NULL),
	 ('Other','Mother',4,'LabourDelivery',NULL);

INSERT INTO public.symptom ("name","type",display_order,category,value) VALUES
	 ('Delayed crying','Neonate',1,'LabourDelivery',NULL),
	 ('Difficulty breathing','Neonate',2,'LabourDelivery',NULL),
	 ('Breast-fed within 1 hour','Neonate',3,'LabourDelivery',NULL),
	 ('HIV Exposed','Neonate',4,'LabourDelivery',NULL),
	 ('Still alive after 24 hours','Neonate',5,'LabourDelivery',NULL),
	 ('If HIV exposed, nevirapine syrup administered','Neonate',6,'LabourDelivery',NULL),
	 ('Rescussitated (only shown if delayed and/or difficult breathing present)','Neonate',7,'LabourDelivery',NULL),
	 ('Kangaroo mother care initiated','Neonate',8,'LabourDelivery',NULL);