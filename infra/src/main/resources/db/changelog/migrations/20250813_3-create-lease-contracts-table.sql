-- liquibase formatted sql logicalFilePath:db/changelog/migrations/20250813_3-create-lease-contracts-table.sql
-- changeset mbeentjes:20250813_3-create-lease-contracts-table

create table lease_contracts
(
    id                      bigint GENERATED ALWAYS AS IDENTITY primary key,
    customer_id             bigint not null,
    car_id                  bigint not null,
    annual_mileage_km       bigint not null,
    duration_months         bigint not null,
    interest_rate_percent   DECIMAL(5,2) not null,
    monthly_lease_rate      DECIMAL(10,2) not null,
    start_date              DATE not null,
    end_date                DATE not null,
    status                  VARCHAR(20) not null,
    constraint fk_lease_contracts_customer foreign key (customer_id) references customers(id),
    constraint fk_lease_contracts_car foreign key (car_id) references cars(id)
);
