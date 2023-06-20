update frequency_type set culture_value = 'HbA1c Check Frequency' , type = 'HbA1c Check'
where culture_value = 'Hba1c Check Frequency';

update frequency set type = 'HbA1c Check' where type = 'Hba1c Check';