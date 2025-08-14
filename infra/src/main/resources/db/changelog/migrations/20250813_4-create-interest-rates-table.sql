-- liquibase formatted sql logicalFilePath:db/changelog/migrations/20250813_4-create-interest-rates-table.sql
-- changeset mbeentjes:20250813_4-create-interest-rates-table

create table interest_rates
(
    id              bigint GENERATED ALWAYS AS IDENTITY,
    rate_percent    DECIMAL(5,2) not null,
    start_date      DATE not null,
    constraint pk_interest_rates primary key (id),
    constraint uk_interest_rates_start_date unique (start_date)
);

-- Insert initial data from testdata_interest.csv
insert into interest_rates (rate_percent, start_date) values (0.00, '2014-05-01');
insert into interest_rates (rate_percent, start_date) values (0.25, '2014-06-27');
insert into interest_rates (rate_percent, start_date) values (1.25, '2014-08-14');
insert into interest_rates (rate_percent, start_date) values (-0.75, '2015-02-05');
insert into interest_rates (rate_percent, start_date) values (1.00, '2015-02-19');
insert into interest_rates (rate_percent, start_date) values (2.75, '2015-06-04');
insert into interest_rates (rate_percent, start_date) values (2.00, '2015-08-28');
insert into interest_rates (rate_percent, start_date) values (2.50, '2016-01-06');
insert into interest_rates (rate_percent, start_date) values (2.75, '2016-03-17');
insert into interest_rates (rate_percent, start_date) values (3.00, '2016-06-02');
insert into interest_rates (rate_percent, start_date) values (4.00, '2016-09-29');
insert into interest_rates (rate_percent, start_date) values (4.75, '2017-01-13');
insert into interest_rates (rate_percent, start_date) values (3.00, '2017-09-07');
insert into interest_rates (rate_percent, start_date) values (2.75, '2017-10-13');
insert into interest_rates (rate_percent, start_date) values (3.00, '2017-12-07');
insert into interest_rates (rate_percent, start_date) values (3.50, '2018-01-12');
insert into interest_rates (rate_percent, start_date) values (4.00, '2018-03-29');
insert into interest_rates (rate_percent, start_date) values (3.75, '2018-08-17');
insert into interest_rates (rate_percent, start_date) values (3.50, '2018-11-09');
insert into interest_rates (rate_percent, start_date) values (4.35, '2019-08-15');
