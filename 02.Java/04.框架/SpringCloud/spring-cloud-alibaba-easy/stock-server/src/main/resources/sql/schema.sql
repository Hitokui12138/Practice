drop table if exists stock_tbl;
CREATE TABLE stock_tbl (
   id INT PRIMARY KEY AUTO_INCREMENT,
   product_id INT NOT NULL ,
   count INT DEFAULT 0
);

