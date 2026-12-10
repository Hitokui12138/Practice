drop table if exists order_tbl;
CREATE TABLE order_tbl (
       id INT PRIMARY KEY AUTO_INCREMENT,
       product_id INT NOT NULL,
       total_amount INT DEFAULT 0
);



