-- Source-to-target reconciliation
select (select count(*) from staging) as staging_count,
       (select count(*) from fact_inventory) as target_count;

-- Duplicate ISBNs: expect no rows for clean input
select isbn, count(*) as occurrences
from staging
group by isbn
having count(*) > 1;

-- Invalid values: expect zero rows for clean input
select * from staging
where isbn is null or trim(isbn) = ''
or title is null or trim(title) = ''
or price is null or price <= 0
or stock_qty is null or stock_qty < 0;

-- Left join: find source records rejected by the transformation
select s.*
from staging s
left join fact_inventory f on s.isbn = f.isbn
where f.isbn is null;

-- Aggregations: count, inventory value and average price
select count(*) as book_count,
       sum(stock_qty) as total_stock,
       round(avg(price), 2) as average_price,
       round(sum(price * stock_qty), 2) as inventory_value
from fact_inventory;

-- Reusable view
create view if not exists inventory_summary as
select isbn, title, price, stock_qty,
       price * stock_qty as stock_value
from fact_inventory;

select * from inventory_summary order by stock_value desc;
