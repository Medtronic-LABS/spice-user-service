DELETE FROM public.culture_values 
where form_name = 'Frequency' and form_data_id in (SELECT id FROM public.frequency where type = 'Hba1c Check' and name != 'Every 3 months');

DELETE FROM public.frequency where type = 'Hba1c Check' and name != 'Every 3 months';
